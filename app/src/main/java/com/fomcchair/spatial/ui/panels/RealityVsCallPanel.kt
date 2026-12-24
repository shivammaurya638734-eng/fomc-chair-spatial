package com.fomcchair.spatial.ui.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.domain.MacroSimulationEngine
import com.fomcchair.spatial.model.CrisisCase
import com.fomcchair.spatial.model.FomcMeeting
import com.fomcchair.spatial.model.LockedDecision
import com.fomcchair.spatial.ui.components.DualPathChart
import com.fomcchair.spatial.ui.components.GlassPanel
import com.fomcchair.spatial.ui.components.InnerGlassCard
import com.fomcchair.spatial.ui.components.SpatialWindowHandleBar
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.pico.spatial.ui.design.Text

@Composable
fun RealityVsCallPanel(
    crisisCase: CrisisCase,
    meeting: FomcMeeting,
    displayedCurrentRate: Double = meeting.currentRatePercent,
    lockedDecisions: List<LockedDecision>,
    pendingBps: Int,
    pendingGuidance: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val userPath = MacroSimulationEngine.buildProjectedUserRatePath(
        crisisCase = crisisCase,
        lockedDecisions = lockedDecisions,
        pendingBps = pendingBps,
    )
    val tradeOffs = MacroSimulationEngine.buildCounterfactualTradeOffs(
        meeting = meeting,
        bpsChange = pendingBps,
        guidance = pendingGuidance,
        currentRatePercent = displayedCurrentRate,
    )

    Column(modifier = modifier) {
        GlassPanel(
            isDark = isDark,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 20.dp,
        ) {
            Text(
                text = "REALITY VS. YOUR CALL",
                color = palette.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "12-MONTH OUTCOME ANALYSIS",
                color = palette.textSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
                maxLines = 1,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Title + Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "FED FUNDS RATE PATH (%)",
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.4.sp,
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "---",
                            color = palette.actualFedGrey,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Actual Path",
                            color = palette.textSecondary,
                            fontSize = 10.sp,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(
                            modifier = Modifier
                                .width(14.dp)
                                .height(2.5.dp)
                                .background(palette.accentBlue, RoundedCornerShape(50)),
                        )
                        Text(
                            text = "Your Call",
                            color = palette.textPrimary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            DualPathChart(
                actualPath = crisisCase.actualRatePath,
                userPath = userPath,
                xAxisLabels = crisisCase.ratePathLabels,
                isDark = isDark,
            )

            Spacer(modifier = Modifier.height(14.dp))

            // FOMC Minutes Quote Card
            InnerGlassCard(
                isDark = isDark,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 12.dp,
            ) {
                Text(
                    text = meeting.minutesQuote,
                    color = palette.textPrimary,
                    fontSize = 12.sp,
                    fontStyle = FontStyle.Italic,
                    lineHeight = 17.sp,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = meeting.minutesAttribution,
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "COUNTERFACTUAL TRADE-OFFS",
                color = palette.textSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.6.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                tradeOffs.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "•  ",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${item.label}: ${item.description}",
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
            }
        }

        SpatialWindowHandleBar(isDark = isDark)
    }
}
