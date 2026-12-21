package com.fomcchair.spatial.model

data class KpiMetric(
    val label: String,
    val value: String,
    val subtitle: String,
    val isNegative: Boolean = false,
)

data class MilestonePopupData(
    val pointIndex: Int,
    val dateLabel: String,
    val title: String,
    val benchmarkBadge: String,
    val body: String,
)

data class FomcMeeting(
    val meetingNumber: Int,
    val totalMeetings: Int,
    val dateLabel: String,
    val shortDate: String,
    val caseBadge: String,
    val currentRatePercent: Double,
    val actualBpsChange: Int,
    val taylorRuleTargetPercent: Double,
    val kpis: List<KpiMetric>,
    val chartTitle: String,
    val chartPoints: List<Float>,
    val chartXAxisLabels: List<String>,
    val milestone: MilestonePopupData?,
    val headlines: List<String>,
    val rateOptionsBps: List<Int>,
    val guidanceOptions: List<String>,
    val minutesQuote: String,
    val minutesAttribution: String,
)

data class ScorecardMetrics(
    val inflationControl: Int,
    val employmentProtection: Int,
    val marketStability: Int,
) {
    val overallScore: Int
        get() = (inflationControl + employmentProtection + marketStability) / 3
}

data class CrisisCase(
    val id: String,
    val yearLabel: String,
    val title: String,
    val subtitle: String,
    val startingRatePercent: Double,
    val meetings: List<FomcMeeting>,
    val actualFedScore: ScorecardMetrics,
    val ratePathLabels: List<String> = listOf("M1", "M2", "M3", "+3M", "+6M", "+9M"),
    val actualRatePath: List<Float> = emptyList(),
)

data class CounterfactualTradeOff(
    val label: String,
    val description: String,
)

data class LockedDecision(
    val meetingNumber: Int,
    val shortDate: String,
    val bpsChange: Int,
    val guidance: String,
    val resultingRatePercent: Double,
)

data class SimulationResult(
    val caseId: String,
    val decisions: List<LockedDecision>,
    val userMetrics: ScorecardMetrics,
    val actualFedMetrics: ScorecardMetrics,
    val ratingBadge: String,
    val verdictSummary: String,
    val tradeOffNotes: List<String>,
)
