package com.fomcchair.spatial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fomcchair.spatial.state.FomcViewModel
import com.fomcchair.spatial.ui.panels.BriefingPanel
import com.fomcchair.spatial.ui.panels.RateCallPanel
import com.fomcchair.spatial.ui.theme.SpatialGlassTheme

/**
 * Multi-window spatial workspace hosting the Briefing panel (left) and
 * Rate Call decision panel (center) for the 2008 Global Financial Crisis.
 *
 * Launched natively via PICO OS 6 Spatial SDK's [mainApp] / [DefaultWindowContainer].
 */
@Composable
fun FomcSpatialWorkspace(
    viewModel: FomcViewModel = remember { FomcViewModel() },
) {
    val state by viewModel.uiState.collectAsState()

    SpatialGlassTheme(isDark = state.isDarkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BriefingPanel(
                    meeting = state.currentMeeting,
                    isDark = state.isDarkTheme,
                    isMilestonePopupOpen = state.isMilestonePopupOpen,
                    onMilestoneToggle = viewModel::toggleMilestonePopup,
                    onMilestoneDismiss = viewModel::dismissMilestonePopup,
                    onToggleTheme = viewModel::toggleTheme,
                    modifier = Modifier.weight(0.46f),
                )

                RateCallPanel(
                    meeting = state.currentMeeting,
                    displayedCurrentRate = state.displayedCurrentRatePercent,
                    projectedRate = state.projectedRatePercent,
                    selectedBps = state.selectedBps,
                    selectedGuidance = state.selectedGuidance,
                    lockedDecisions = state.lockedDecisions,
                    latestTradeOffNotes = state.latestTradeOffNotes,
                    simulationResult = state.simulationResult,
                    isComplete = state.isComplete,
                    isDark = state.isDarkTheme,
                    onSelectBps = viewModel::selectBps,
                    onSelectGuidance = viewModel::selectGuidance,
                    onLockDecision = viewModel::lockDecision,
                    onReplay = viewModel::replayCase,
                    modifier = Modifier.weight(0.54f),
                )
            }
        }
    }
}
