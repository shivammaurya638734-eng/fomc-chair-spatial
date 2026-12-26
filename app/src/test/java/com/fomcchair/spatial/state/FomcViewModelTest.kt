package com.fomcchair.spatial.state

import com.fomcchair.spatial.data.CrisisRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FomcViewModelTest {

    @Test
    fun lockingThreeDecisionsCompletesScenarioAndReplayResets() {
        val vm = FomcViewModel(CrisisRepository.crisis2008)

        vm.selectBps(-100)
        vm.selectGuidance("Whatever It Takes")
        vm.lockDecision()

        val afterM1 = vm.uiState.value
        assertEquals(1, afterM1.currentMeetingIndex)
        assertEquals(1, afterM1.lockedDecisions.size)
        assertEquals(1.00, afterM1.displayedCurrentRatePercent, 0.001)
        assertFalse(afterM1.isComplete)

        vm.selectBps(0)
        vm.lockDecision()
        assertTrue(vm.uiState.value.latestTradeOffNotes.first().contains("1.00%"))

        vm.selectBps(-50)
        vm.lockDecision()

        val completed = vm.uiState.value
        assertTrue(completed.isComplete)
        assertEquals(3, completed.lockedDecisions.size)
        assertNotNull(completed.simulationResult)

        vm.replayCase()
        val reset = vm.uiState.value
        assertFalse(reset.isComplete)
        assertEquals(0, reset.currentMeetingIndex)
        assertTrue(reset.lockedDecisions.isEmpty())
        assertNull(reset.simulationResult)
        assertEquals(2.00, reset.displayedCurrentRatePercent, 0.001)
    }

    @Test
    fun selectCaseSwitchesDatasetAndResetsState() {
        val vm = FomcViewModel(CrisisRepository.crisis2008)
        vm.lockDecision()
        vm.selectCase("inflation_2022")

        val state = vm.uiState.value
        assertEquals("inflation_2022", state.crisisCase.id)
        assertEquals(0, state.currentMeetingIndex)
        assertTrue(state.lockedDecisions.isEmpty())
        assertEquals(75, state.selectedBps)
        assertEquals("Anchor Inflation", state.selectedGuidance)
    }

    @Test
    fun applyLiveScenarioUpdatesTodayCaseAndBannerDismisses() {
        val vm = FomcViewModel(CrisisRepository.crisis2008)
        val live = CrisisRepository.withLiveScenarioOverride(
            title = "2026 Tariff Shock",
            subtitle = "LIVE CASE · TEST",
            inflationValue = "3.8%",
            unemploymentValue = "4.4%",
            currentRatePercent = 4.25,
            headline = "Import Prices Surge",
            taylorRulePercent = 4.00,
            milestoneTitle = "TARIFF SHOCK",
            milestoneBody = "Test body",
        )

        vm.applyLiveScenario(live, "Live scenario updated: 2026 Tariff Shock")
        val updated = vm.uiState.value
        assertEquals("live_today", updated.crisisCase.id)
        assertEquals("2026 Tariff Shock", updated.crisisCase.title)
        assertEquals("Live scenario updated: 2026 Tariff Shock", updated.lastMcpUpdateMessage)
        assertEquals("3.8%", updated.currentMeeting.kpis.first().value)

        vm.dismissMcpBanner()
        assertNull(vm.uiState.value.lastMcpUpdateMessage)
    }
}
