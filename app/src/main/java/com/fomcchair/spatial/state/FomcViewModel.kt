package com.fomcchair.spatial.state

import com.fomcchair.spatial.data.CrisisRepository
import com.fomcchair.spatial.domain.MacroSimulationEngine
import com.fomcchair.spatial.model.CrisisCase
import com.fomcchair.spatial.model.FomcMeeting
import com.fomcchair.spatial.model.LockedDecision
import com.fomcchair.spatial.model.SimulationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FomcUiState(
    val isDarkTheme: Boolean = true,
    val crisisCase: CrisisCase = CrisisRepository.crisis2008,
    val currentMeetingIndex: Int = 0,
    val selectedBps: Int = -50,
    val selectedGuidance: String = "Whatever It Takes",
    val isMilestonePopupOpen: Boolean = false,
    val lockedDecisions: List<LockedDecision> = emptyList(),
    val latestTradeOffNotes: List<String> = emptyList(),
    val simulationResult: SimulationResult? = null,
    val isComplete: Boolean = false,
) {
    val currentMeeting: FomcMeeting
        get() = crisisCase.meetings[currentMeetingIndex.coerceIn(0, crisisCase.meetings.lastIndex)]

    val displayedCurrentRatePercent: Double
        get() = lockedDecisions.lastOrNull()?.resultingRatePercent ?: currentMeeting.currentRatePercent

    val projectedRatePercent: Double
        get() = MacroSimulationEngine.computeResultingRate(displayedCurrentRatePercent, selectedBps)
}

class FomcViewModel(
    initialCase: CrisisCase = CrisisRepository.crisis2008,
) {
    private val _uiState = MutableStateFlow(
        FomcUiState(
            crisisCase = initialCase,
            selectedBps = -50,
            selectedGuidance = initialCase.meetings.first().guidanceOptions.first(),
        ),
    )
    val uiState: StateFlow<FomcUiState> = _uiState.asStateFlow()

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun selectBps(bps: Int) {
        _uiState.update { it.copy(selectedBps = bps) }
    }

    fun selectGuidance(guidance: String) {
        _uiState.update { it.copy(selectedGuidance = guidance) }
    }

    fun toggleMilestonePopup() {
        _uiState.update { it.copy(isMilestonePopupOpen = !it.isMilestonePopupOpen) }
    }

    fun dismissMilestonePopup() {
        _uiState.update { it.copy(isMilestonePopupOpen = false) }
    }

    fun lockDecision() {
        _uiState.update { state ->
            if (state.isComplete) return@update state

            val meeting = state.currentMeeting
            val resultingRate = MacroSimulationEngine.computeResultingRate(
                currentRatePercent = state.displayedCurrentRatePercent,
                bpsChange = state.selectedBps,
            )
            val decision = LockedDecision(
                meetingNumber = meeting.meetingNumber,
                shortDate = meeting.shortDate,
                bpsChange = state.selectedBps,
                guidance = state.selectedGuidance,
                resultingRatePercent = resultingRate,
            )
            val updatedDecisions = state.lockedDecisions + decision
            val tradeOffs = MacroSimulationEngine.buildTradeOffNotes(meeting, decision)
            val result = MacroSimulationEngine.evaluate(state.crisisCase, updatedDecisions)
            val nextIndex = state.currentMeetingIndex + 1

            if (nextIndex >= state.crisisCase.meetings.size) {
                state.copy(
                    lockedDecisions = updatedDecisions,
                    latestTradeOffNotes = tradeOffs,
                    simulationResult = result,
                    isMilestonePopupOpen = false,
                    isComplete = true,
                )
            } else {
                val nextMeeting = state.crisisCase.meetings[nextIndex]
                state.copy(
                    currentMeetingIndex = nextIndex,
                    selectedBps = nextMeeting.actualBpsChange,
                    selectedGuidance = state.selectedGuidance,
                    lockedDecisions = updatedDecisions,
                    latestTradeOffNotes = tradeOffs,
                    simulationResult = result,
                    isMilestonePopupOpen = false,
                )
            }
        }
    }

    fun replayCase() {
        _uiState.update { state ->
            val firstMeeting = state.crisisCase.meetings.first()
            state.copy(
                currentMeetingIndex = 0,
                selectedBps = -50,
                selectedGuidance = firstMeeting.guidanceOptions.first(),
                isMilestonePopupOpen = false,
                lockedDecisions = emptyList(),
                latestTradeOffNotes = emptyList(),
                simulationResult = null,
                isComplete = false,
            )
        }
    }
}
