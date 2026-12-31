package com.fomcchair.spatial.domain

import com.fomcchair.spatial.data.CrisisRepository
import com.fomcchair.spatial.model.LockedDecision
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MacroSimulationEngineTest {

    @Test
    fun historical2008PathScoresWithinBoundsAndMentionsCalls() {
        val gfc = CrisisRepository.crisis2008
        val decisions = listOf(
            LockedDecision(1, "Sept 08", -50, "Whatever It Takes", 1.50),
            LockedDecision(2, "Oct 08", -50, "Whatever It Takes", 1.00),
            LockedDecision(3, "Dec 08", -75, "Whatever It Takes", 0.25),
        )

        val result = MacroSimulationEngine.evaluate(gfc, decisions)

        assertTrue(result.userMetrics.inflationControl in 35..98)
        assertTrue(result.userMetrics.employmentProtection in 35..98)
        assertTrue(result.userMetrics.marketStability in 35..98)
        assertTrue(result.verdictSummary.contains("-50 bps"))
        assertTrue(result.verdictSummary.contains("-75 bps"))
        assertEquals("BALANCED STABILIZER", result.ratingBadge)
    }

    @Test
    fun extremeHawkishPathIsClampedToMinimum35() {
        val gfc = CrisisRepository.crisis2008
        val decisions = listOf(
            LockedDecision(1, "Sept 08", 75, "Fight Inflation", 2.75),
            LockedDecision(2, "Oct 08", 75, "Fight Inflation", 3.50),
            LockedDecision(3, "Dec 08", 75, "Fight Inflation", 4.25),
        )

        val result = MacroSimulationEngine.evaluate(gfc, decisions)

        assertTrue(result.userMetrics.inflationControl in 35..98)
        assertTrue(result.userMetrics.employmentProtection in 35..98)
        assertTrue(result.userMetrics.marketStability in 35..98)
        assertEquals("HAWKISH DEFENDER", result.ratingBadge)
    }

    @Test
    fun repositoryContainsAllFourCrisesAndCounterfactuals() {
        assertEquals(4, CrisisRepository.allCases.size)
        val inflationCase = CrisisRepository.getCaseById("inflation_2022")
        val tradeOffs = MacroSimulationEngine.buildCounterfactualTradeOffs(
            meeting = inflationCase.meetings.first(),
            bpsChange = 75,
            guidance = "Anchor Inflation",
        )
        assertEquals(3, tradeOffs.size)
        assertEquals("Liquidity", tradeOffs[0].label)
        assertEquals("Inflation Risk", tradeOffs[1].label)
        assertEquals("Economic Drag", tradeOffs[2].label)
    }

    @Test
    fun inflation2022ActualTighteningBeatsDovishPathAndMatchesChartLength() {
        val inflation2022 = CrisisRepository.crisis2022
        val actualPath = listOf(
            LockedDecision(1, "Jun 22", 75, "Anchor Inflation", 1.75),
            LockedDecision(2, "Jul 22", 75, "Anchor Inflation", 2.50),
            LockedDecision(3, "Sep 22", 75, "Anchor Inflation", 3.25),
        )
        val dovishMistake = listOf(
            LockedDecision(1, "Jun 22", -50, "Support Growth", 0.50),
            LockedDecision(2, "Jul 22", -50, "Support Growth", 0.00),
            LockedDecision(3, "Sep 22", -50, "Support Growth", 0.00),
        )

        val actualResult = MacroSimulationEngine.evaluate(inflation2022, actualPath)
        val dovishResult = MacroSimulationEngine.evaluate(inflation2022, dovishMistake)

        assertTrue(actualResult.userMetrics.inflationControl > dovishResult.userMetrics.inflationControl)
        assertTrue(actualResult.userMetrics.overallScore > dovishResult.userMetrics.overallScore)
        assertEquals("AGGRESSIVE DOVE", dovishResult.ratingBadge)

        val projected = MacroSimulationEngine.buildProjectedUserRatePath(
            crisisCase = inflation2022,
            lockedDecisions = actualPath.take(1),
            pendingBps = 75,
        )
        assertEquals(inflation2022.actualRatePath.size, projected.size)
    }

    @Test
    fun counterfactualTradeOffsUseCarriedForwardRate() {
        val meeting2 = CrisisRepository.crisis2008.meetings[1] // historical 1.50%, Taylor benchmark 1.00%
        val tradeOffs = MacroSimulationEngine.buildCounterfactualTradeOffs(
            meeting = meeting2,
            bpsChange = 0,
            guidance = "Data-Dependent",
            currentRatePercent = 0.50,
        )
        val drag = tradeOffs.first { it.label == "Economic Drag" }
        assertTrue("Expected carried-forward gap of 50 bps below 1.00%, got: ${drag.description}", drag.description.contains("50 bps below"))
    }

    @Test
    fun computeResultingRateClampsBoundsAndFormatsCleanly() {
        assertEquals(0.0, MacroSimulationEngine.computeResultingRate(0.25, -100), 0.0001)
        assertEquals(12.0, MacroSimulationEngine.computeResultingRate(11.50, 75), 0.0001)
        assertEquals("0.00%", MacroSimulationEngine.formatRate(0.0))
        assertEquals("Hold", MacroSimulationEngine.formatBps(0))
        assertEquals("+75 bps", MacroSimulationEngine.formatBps(75))
        assertEquals("-50 bps", MacroSimulationEngine.formatBps(-50))
    }
}
