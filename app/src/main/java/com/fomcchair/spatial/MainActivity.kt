package com.fomcchair.spatial

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fomcchair.spatial.data.LocalMcpBridgeServer
import com.fomcchair.spatial.state.FomcViewModel
import com.fomcchair.spatial.ui.components.PillBadge
import com.fomcchair.spatial.ui.components.YearNavRail
import com.fomcchair.spatial.ui.panels.BriefingPanel
import com.fomcchair.spatial.ui.panels.ChairScorecardView
import com.fomcchair.spatial.ui.panels.RateCallPanel
import com.fomcchair.spatial.ui.panels.RealityVsCallPanel
import com.fomcchair.spatial.ui.theme.SpatialGlassTheme

/**
 * Multi-window spatial workspace hosting the YearNavRail, Briefing panel,
 * Rate Call decision panel, Reality vs. Your Call panel, and post-crisis Chair Scorecard.
 *
 * Launched natively via PICO OS 6 Spatial SDK's [mainApp] / [DefaultWindowContainer].
 */
@Composable
fun FomcSpatialWorkspace(
    viewModel: FomcViewModel = remember { FomcViewModel() },
) {
    val state by viewModel.uiState.collectAsState()

    DisposableEffect(viewModel) {
        val bridge = LocalMcpBridgeServer { updatedCase, message ->
            viewModel.applyLiveScenario(updatedCase, message)
        }
        bridge.start()
        onDispose { bridge.stop() }
    }

    SpatialGlassTheme(isDark = state.isDarkTheme) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (state.isComplete && state.simulationResult != null) {
                ChairScorecardView(
                    crisisCase = state.crisisCase,
                    result = state.simulationResult!!,
                    isDark = state.isDarkTheme,
                    onReplay = viewModel::replayCase,
                    onTryNextCase = viewModel::selectCase,
                    onOpenLiveCall = { viewModel.selectCase("live_today") },
                    onToggleTheme = viewModel::toggleTheme,
                    modifier = Modifier.padding(horizontal = 120.dp),
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    YearNavRail(
                        cases = state.availableCases,
                        selectedCaseId = state.crisisCase.id,
                        isDark = state.isDarkTheme,
                        onSelectCase = viewModel::selectCase,
                    )

                    BriefingPanel(
                        meeting = state.currentMeeting,
                        isDark = state.isDarkTheme,
                        isMilestonePopupOpen = state.isMilestonePopupOpen,
                        onMilestoneToggle = viewModel::toggleMilestonePopup,
                        onMilestoneDismiss = viewModel::dismissMilestonePopup,
                        onToggleTheme = viewModel::toggleTheme,
                        modifier = Modifier.weight(0.33f),
                    )

                    RateCallPanel(
                        meeting = state.currentMeeting,
                        crisisYearLabel = state.crisisCase.yearLabel,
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
                        modifier = Modifier.weight(0.39f),
                    )

                    RealityVsCallPanel(
                        crisisCase = state.crisisCase,
                        meeting = state.currentMeeting,
                        displayedCurrentRate = state.displayedCurrentRatePercent,
                        lockedDecisions = state.lockedDecisions,
                        pendingBps = state.selectedBps,
                        pendingGuidance = state.selectedGuidance,
                        isDark = state.isDarkTheme,
                        modifier = Modifier.weight(0.28f),
                    )
                }
            }

            state.lastMcpUpdateMessage?.let { message ->
                PillBadge(
                    text = "$message  ·  Tap to dismiss",
                    isDark = state.isDarkTheme,
                    accentStyle = true,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 2.dp)
                        .clickable(onClick = viewModel::dismissMcpBanner),
                )
            }
        }
    }
}
