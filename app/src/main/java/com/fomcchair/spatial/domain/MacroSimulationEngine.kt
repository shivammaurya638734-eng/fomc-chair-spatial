package com.fomcchair.spatial.domain

import com.fomcchair.spatial.model.CounterfactualTradeOff
import com.fomcchair.spatial.model.CrisisCase
import com.fomcchair.spatial.model.FomcMeeting
import com.fomcchair.spatial.model.LockedDecision
import com.fomcchair.spatial.model.ScorecardMetrics
import com.fomcchair.spatial.model.SimulationResult
import kotlin.math.abs
import kotlin.math.roundToInt

object MacroSimulationEngine {

    private const val MIN_SCORE = 35
    private const val MAX_SCORE = 98

    fun formatBps(bps: Int): String = when {
        bps == 0 -> "Hold"
        bps > 0 -> "+$bps bps"
        else -> "$bps bps"
    }

    fun formatRate(ratePercent: Double): String = "%.2f%%".format(ratePercent)

    fun computeResultingRate(currentRatePercent: Double, bpsChange: Int): Double {
        return (currentRatePercent + bpsChange / 100.0).coerceIn(0.0, 12.0)
    }

    fun evaluate(
        crisisCase: CrisisCase,
        decisions: List<LockedDecision>,
    ): SimulationResult {
        val meetings = crisisCase.meetings
        val paired = meetings.mapNotNull { meeting ->
            decisions.find { it.meetingNumber == meeting.meetingNumber }?.let { meeting to it }
        }

        if (paired.isEmpty()) {
            return SimulationResult(
                caseId = crisisCase.id,
                decisions = emptyList(),
                userMetrics = ScorecardMetrics(50, 50, 50),
                actualFedMetrics = crisisCase.actualFedScore,
                ratingBadge = "PENDING",
                verdictSummary = "No rate decisions have been locked yet. Select a bps move and forward guidance to begin.",
                tradeOffNotes = emptyList(),
            )
        }

        var taylorAbsGapBps = 0.0
        var overshotDovishBps = 0.0
        var overshotHawkishBps = 0.0
        var guidanceBonusInflation = 0.0
        var guidanceBonusEmployment = 0.0
        var guidanceBonusStability = 0.0

        paired.forEach { (meeting, decision) ->
            val targetPct = meeting.taylorRuleTargetPercent
            val chosenPct = decision.resultingRatePercent
            val diffBps = (chosenPct - targetPct) * 100.0
            taylorAbsGapBps += abs(diffBps)

            if (diffBps < 0) {
                overshotDovishBps += abs(diffBps)
            } else if (diffBps > 0) {
                overshotHawkishBps += diffBps
            }

            when (decision.guidance) {
                "Whatever It Takes", "Support Growth" -> {
                    guidanceBonusEmployment += 1.5
                    guidanceBonusStability += 1.2
                    guidanceBonusInflation -= 0.8
                }
                "Data-Dependent" -> {
                    guidanceBonusInflation += 1.0
                    guidanceBonusStability += 0.6
                }
                "Fight Inflation", "Anchor Inflation" -> {
                    guidanceBonusInflation += 2.2
                    guidanceBonusEmployment -= 1.5
                    guidanceBonusStability -= 1.0
                }
            }
        }

        val count = paired.size.toDouble()
        val avgTaylorGap = taylorAbsGapBps / count
        val avgDovishGap = overshotDovishBps / count
        val avgHawkishGap = overshotHawkishBps / count

        // Deterministic Taylor Rule scoring clamped strictly to 35..98.
        val inflationScore = (
            86.0 - (avgDovishGap * 0.28) - (avgTaylorGap * 0.14) + (avgHawkishGap * 0.04) + guidanceBonusInflation
            ).roundToInt().coerceIn(MIN_SCORE, MAX_SCORE)

        val employmentScore = (
            74.0 - (avgHawkishGap * 0.34) - (avgTaylorGap * 0.10) + (avgDovishGap * 0.04) + guidanceBonusEmployment
            ).roundToInt().coerceIn(MIN_SCORE, MAX_SCORE)

        val marketStabilityScore = (
            90.0 - (avgTaylorGap * 0.26) - (avgHawkishGap * 0.12) + guidanceBonusStability
            ).roundToInt().coerceIn(MIN_SCORE, MAX_SCORE)

        val metrics = ScorecardMetrics(
            inflationControl = inflationScore,
            employmentProtection = employmentScore,
            marketStability = marketStabilityScore,
        )

        val totalUserBps = paired.sumOf { it.second.bpsChange }
        val totalActualBps = paired.sumOf { it.first.actualBpsChange }
        val netDiffFromActual = totalUserBps - totalActualBps

        val ratingBadge = classifyRating(metrics, netDiffFromActual)
        val verdict = buildVerdict(paired.map { it.second }, netDiffFromActual, metrics)
        val tradeOffs = buildTradeOffNotes(paired.last().first, paired.last().second)

        return SimulationResult(
            caseId = crisisCase.id,
            decisions = decisions,
            userMetrics = metrics,
            actualFedMetrics = crisisCase.actualFedScore,
            ratingBadge = ratingBadge,
            verdictSummary = verdict,
            tradeOffNotes = tradeOffs,
        )
    }

    fun buildCounterfactualTradeOffs(
        meeting: FomcMeeting,
        bpsChange: Int,
        guidance: String,
        currentRatePercent: Double = meeting.currentRatePercent,
    ): List<CounterfactualTradeOff> {
        val projectedRate = computeResultingRate(currentRatePercent, bpsChange)
        val gapBps = ((projectedRate - meeting.taylorRuleTargetPercent) * 100.0).roundToInt()
        val cpiText = meeting.kpis.firstOrNull()?.value ?: "elevated"

        val liquidityDesc = when {
            bpsChange <= -75 -> "${formatBps(bpsChange)} aggressively relieves funding strain and anchors market liquidity."
            bpsChange <= -50 -> "${formatBps(bpsChange)} alleviates immediate funding strain while preserving room for deeper moves."
            bpsChange == 0 -> "Holding steady preserves ammunition but keeps short-term funding conditions tight."
            bpsChange in 1..50 -> "${formatBps(bpsChange)} tightens financial conditions to cool excess demand."
            else -> "${formatBps(bpsChange)} delivers decisive tightening to restore credibility quickly."
        }

        val inflationDesc = when {
            bpsChange < 0 -> "Lowering rates eases credit, though inflation ($cpiText) remains a trailing concern."
            bpsChange == 0 -> "Neutral posture awaits confirmation on whether $cpiText inflation cools organically."
            else -> "Higher rates lean directly against $cpiText inflation while risking slower credit growth."
        }

        val dragDesc = when {
            gapBps < -25 -> "Ends ${abs(gapBps)} bps below Taylor Rule (${formatRate(meeting.taylorRuleTargetPercent)}); watch for overheating."
            gapBps > 25 -> "Ends $gapBps bps above Taylor Rule (${formatRate(meeting.taylorRuleTargetPercent)}); GDP contraction risks rise."
            else -> "Tracks within ${abs(gapBps)} bps of Taylor Rule (${formatRate(meeting.taylorRuleTargetPercent)}) with \"$guidance\" tone."
        }

        return listOf(
            CounterfactualTradeOff("Liquidity", liquidityDesc),
            CounterfactualTradeOff("Inflation Risk", inflationDesc),
            CounterfactualTradeOff("Economic Drag", dragDesc),
        )
    }

    fun buildProjectedUserRatePath(
        crisisCase: CrisisCase,
        lockedDecisions: List<LockedDecision>,
        pendingBps: Int,
    ): List<Float> {
        val start = crisisCase.startingRatePercent.toFloat()
        val actualPath = crisisCase.actualRatePath
        val points = mutableListOf(start)
        var current = start

        lockedDecisions.forEach { dec ->
            current = dec.resultingRatePercent.toFloat()
            points.add(current)
        }

        if (points.size <= crisisCase.meetings.size) {
            current = computeResultingRate(current.toDouble(), pendingBps).toFloat()
            points.add(current)
        }

        val targetSize = if (actualPath.isNotEmpty()) actualPath.size else 8
        while (points.size < targetSize) {
            val stepBias = if (pendingBps < 0) -0.15f else if (pendingBps > 0) 0.15f else 0f
            current = (current + stepBias).coerceIn(0f, 10f)
            points.add(current)
        }
        return points.take(targetSize)
    }

    fun buildTradeOffNotes(meeting: FomcMeeting, decision: LockedDecision): List<String> {
        val gapBps = ((decision.resultingRatePercent - meeting.taylorRuleTargetPercent) * 100.0).roundToInt()
        val liquidityNote = when {
            decision.bpsChange <= -75 -> "Liquidity: ${formatBps(decision.bpsChange)} aggressively relieves interbank funding stress."
            decision.bpsChange <= -50 -> "Liquidity: ${formatBps(decision.bpsChange)} alleviates immediate strain while preserving policy space."
            decision.bpsChange == 0 -> "Liquidity: Holding at ${formatRate(decision.resultingRatePercent)} leaves credit markets exposed to tighter spreads."
            else -> "Liquidity: ${formatBps(decision.bpsChange)} tightens funding conditions sharply during elevated market stress."
        }
        val taylorNote = when {
            gapBps < -25 -> "Taylor Rule: Ending at ${formatRate(decision.resultingRatePercent)} runs ${abs(gapBps)} bps below benchmark (${formatRate(meeting.taylorRuleTargetPercent)})."
            gapBps > 25 -> "Taylor Rule: Ending at ${formatRate(decision.resultingRatePercent)} sits $gapBps bps above benchmark (${formatRate(meeting.taylorRuleTargetPercent)})."
            else -> "Taylor Rule: Ending at ${formatRate(decision.resultingRatePercent)} tracks tightly with benchmark (${formatRate(meeting.taylorRuleTargetPercent)})."
        }
        return listOf(liquidityNote, taylorNote)
    }

    private fun classifyRating(metrics: ScorecardMetrics, netDiffFromActual: Int): String = when {
        metrics.overallScore >= 82 && abs(netDiffFromActual) <= 25 -> "BALANCED STABILIZER"
        netDiffFromActual <= -50 -> "AGGRESSIVE DOVE"
        netDiffFromActual >= 75 -> "HAWKISH DEFENDER"
        metrics.overallScore >= 72 -> "PRAGMATIC CHAIR"
        else -> "VOLATILE STEWARD"
    }

    private fun buildVerdict(
        decisions: List<LockedDecision>,
        netDiffFromActual: Int,
        metrics: ScorecardMetrics,
    ): String {
        val pathSummary = decisions.joinToString(", ") { "${formatBps(it.bpsChange)} in ${it.shortDate}" }
        val firstSentence = when {
            abs(netDiffFromActual) <= 25 ->
                "Your path ($pathSummary) tracked the crisis liquidity shock closely, stabilizing interbank funding without whipsawing rate expectations."
            netDiffFromActual < -25 ->
                "Your front-loaded easing ($pathSummary) flooded frozen credit markets earlier than the historical FOMC, cushioning jobs at the cost of trailing inflation risk."
            else ->
                "Your firmer stance ($pathSummary) prioritized inflation credibility over emergency liquidity, heightening credit contraction and unemployment pressures."
        }

        val secondSentence = when {
            metrics.overallScore >= 78 ->
                "Overall score ${metrics.overallScore}/100 reflects strong Taylor Rule discipline (${metrics.marketStability}% market stability, ${metrics.inflationControl}% inflation control)."
            metrics.overallScore >= 60 ->
                "Overall score ${metrics.overallScore}/100 shows workable stabilization, though sharper alignment with the Taylor Rule benchmark would curb trade-off drag."
            else ->
                "Overall score ${metrics.overallScore}/100 highlights severe macro imbalance as your policy path diverged substantially from crisis fundamentals."
        }

        return "$firstSentence $secondSentence"
    }
}
