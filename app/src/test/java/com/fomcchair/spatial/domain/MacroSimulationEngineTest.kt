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
}
