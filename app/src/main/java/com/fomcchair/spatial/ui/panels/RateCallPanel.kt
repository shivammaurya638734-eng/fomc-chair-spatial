package com.fomcchair.spatial.ui.panels

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.domain.MacroSimulationEngine
import com.fomcchair.spatial.model.FomcMeeting
import com.fomcchair.spatial.model.LockedDecision
import com.fomcchair.spatial.model.SimulationResult
import com.fomcchair.spatial.ui.components.GlassPanel
import com.fomcchair.spatial.ui.components.InnerGlassCard
import com.fomcchair.spatial.ui.components.PillBadge
import com.fomcchair.spatial.ui.components.SpatialWindowHandleBar
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.fomcchair.spatial.ui.theme.SpatialRadii
import com.pico.spatial.ui.design.Text

@Composable
fun RateCallPanel(
    meeting: FomcMeeting,
    crisisYearLabel: String = "2008",
    displayedCurrentRate: Double,
    projectedRate: Double,
    selectedBps: Int,
    selectedGuidance: String,
    lockedDecisions: List<LockedDecision>,
    latestTradeOffNotes: List<String>,
    simulationResult: SimulationResult?,
    isComplete: Boolean,
    isDark: Boolean,
    onSelectBps: (Int) -> Unit,
    onSelectGuidance: (String) -> Unit,
    onLockDecision: () -> Unit,
    onReplay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors

    Column(modifier = modifier) {
        GlassPanel(
            isDark = isDark,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 26.dp,
        ) {
            if (isComplete && simulationResult != null) {
                CompletedPolicyContent(
                    yearLabel = crisisYearLabel,
                    result = simulationResult,
                    isDark = isDark,
                    onReplay = onReplay,
                )
            } else {
                // Header + Reset Scenario pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "RATE CALL · MEETING ${meeting.meetingNumber} OF ${meeting.totalMeetings}",
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp),
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.innerCardBg, RoundedCornerShape(50))
                            .border(1.dp, palette.innerCardBorder, RoundedCornerShape(50))
                            .clickable(onClick = onReplay)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "↻ Reset Scenario",
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "DECISION: TARGET FED FUNDS RATE (CURRENT: ${MacroSimulationEngine.formatRate(displayedCurrentRate)})",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                )

                Spacer(modifier = Modifier.height(22.dp))

                // 5 selectable bps tiles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    meeting.rateOptionsBps.forEach { bps ->
                        RateTile(
                            bps = bps,
                            isSelected = bps == selectedBps,
                            isDark = isDark,
                            onClick = { onSelectBps(bps) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Projected resulting rate pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "PROJECTED TARGET",
                        color = palette.textSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.5.sp,
                    )
                    PillBadge(
                        text = "${MacroSimulationEngine.formatRate(displayedCurrentRate)}  →  ${MacroSimulationEngine.formatRate(projectedRate)}",
                        isDark = isDark,
                        accentStyle = true,
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.dividerColor),
                )
                Spacer(modifier = Modifier.height(20.dp))

                // Forward guidance chips
                Text(
                    text = "PRESS STATEMENT (FORWARD GUIDANCE)",
                    color = palette.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.6.sp,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    meeting.guidanceOptions.forEach { option ->
                        GuidanceChip(
                            label = option,
                            isSelected = option == selectedGuidance,
                            isDark = isDark,
                            onClick = { onSelectGuidance(option) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Instant deterministic feedback from previous meeting lock
                if (lockedDecisions.isNotEmpty() && latestTradeOffNotes.isNotEmpty()) {
                    val last = lockedDecisions.last()
                    InnerGlassCard(
                        isDark = isDark,
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 12.dp,
                    ) {
                        Text(
                            text = "LAST CALL: ${last.shortDate} (${MacroSimulationEngine.formatBps(last.bpsChange)}) · ${last.guidance}",
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = latestTradeOffNotes.first(),
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        )
                    }
                    Spacer(modifier = Modifier.height(18.dp))
                } else {
                    Spacer(modifier = Modifier.height(34.dp))
                }

                // Lock Decision primary action button
                val buttonShape = RoundedCornerShape(SpatialRadii.rateTile)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(buttonShape)
                        .background(palette.primaryActionBg, buttonShape)
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color.Transparent else palette.innerCardBorder,
                            shape = buttonShape,
                        )
                        .clickable(onClick = onLockDecision),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Lock Decision",
                        color = palette.primaryActionText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.2.sp,
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Commit to Meeting ${meeting.meetingNumber} of ${meeting.totalMeetings}",
                    color = palette.textSecondary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        SpatialWindowHandleBar(isDark = isDark)
    }
}

@Composable
private fun RateTile(
    bps: Int,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val shape = RoundedCornerShape(SpatialRadii.rateTile)
    val bgColor = if (isSelected) palette.accentBlueSoft else palette.tileBg
    val borderColor = if (isSelected) palette.accentBlueBorder else palette.tileBorder
    val borderWidth = if (isSelected) 2.dp else 1.dp
    val mainLabel = when {
        bps == 0 -> "Hold"
        bps > 0 -> "+$bps"
        else -> "$bps"
    }
    val unitLabel = if (bps == 0) "" else "bps"

    Column(
        modifier = modifier
            .height(92.dp)
            .clip(shape)
            .background(bgColor, shape)
            .border(width = borderWidth, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = mainLabel,
            color = palette.textPrimary,
            fontSize = if (bps == 0) 17.sp else 19.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        if (unitLabel.isNotEmpty()) {
            Text(
                text = unitLabel,
                color = palette.textSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(top = 2.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun GuidanceChip(
    label: String,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val shape = RoundedCornerShape(50)
    val bgColor = if (isSelected) palette.accentBlueSoft else palette.tileBg
    val borderColor = if (isSelected) palette.accentBlueBorder else palette.tileBorder

    Box(
        modifier = modifier
            .height(40.dp)
            .clip(shape)
            .background(bgColor, shape)
            .border(width = if (isSelected) 1.5.dp else 1.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = if (isSelected) "✓ $label" else label,
            color = if (isSelected) palette.textPrimary else palette.textSecondary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}

@Composable
private fun CompletedPolicyContent(
    yearLabel: String,
    result: SimulationResult,
    isDark: Boolean,
    onReplay: () -> Unit,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "CHAIR SCORECARD · ${yearLabel.uppercase()}",
            color = palette.textPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
        )
        PillBadge(
            text = result.ratingBadge,
            isDark = isDark,
            accentStyle = true,
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    // 3-meeting timeline summary
    InnerGlassCard(
        isDark = isDark,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 12.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            result.decisions.forEachIndexed { idx, dec ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${dec.shortDate}: ${MacroSimulationEngine.formatBps(dec.bpsChange)}",
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "Meeting ${dec.meetingNumber}",
                        color = palette.textSecondary,
                        fontSize = 10.sp,
                    )
                }
                if (idx < result.decisions.lastIndex) {
                    Text(
                        text = "→",
                        color = palette.textSecondary,
                        fontSize = 13.sp,
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Metric bars: Your Record vs Actual Fed
    InnerGlassCard(
        isDark = isDark,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 14.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "YOUR RECORD: ${result.userMetrics.overallScore}/100",
                color = palette.accentBlue,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "ACTUAL FED: ${result.actualFedMetrics.overallScore}/100",
                color = palette.actualFedGrey,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        CompactComparisonRow("Inflation Control", result.userMetrics.inflationControl, result.actualFedMetrics.inflationControl, isDark)
        Spacer(modifier = Modifier.height(8.dp))
        CompactComparisonRow("Employment Protection", result.userMetrics.employmentProtection, result.actualFedMetrics.employmentProtection, isDark)
        Spacer(modifier = Modifier.height(8.dp))
        CompactComparisonRow("Market Stability", result.userMetrics.marketStability, result.actualFedMetrics.marketStability, isDark)
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Dynamic 2-sentence verdict
    InnerGlassCard(
        isDark = isDark,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = 14.dp,
    ) {
        Text(
            text = "VERDICT & 12-MONTH OUTCOME",
            color = palette.textSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.6.sp,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = result.verdictSummary,
            color = palette.textPrimary,
            fontSize = 12.sp,
            lineHeight = 17.sp,
        )
    }

    Spacer(modifier = Modifier.height(18.dp))

    val buttonShape = RoundedCornerShape(SpatialRadii.rateTile)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(buttonShape)
            .background(palette.primaryActionBg, buttonShape)
            .clickable(onClick = onReplay),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Replay $yearLabel Crisis",
            color = palette.primaryActionText,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CompactComparisonRow(
    label: String,
    userValue: Int,
    actualValue: Int,
    isDark: Boolean,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val animatedUser by animateFloatAsState(
        targetValue = userValue / 100f,
        animationSpec = tween(durationMillis = 650),
        label = label,
    )
    val animatedActual by animateFloatAsState(
        targetValue = actualValue / 100f,
        animationSpec = tween(durationMillis = 650),
        label = "${label}_actual",
    )

    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                color = palette.textPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
            Text(
                text = "$userValue% vs $actualValue%",
                color = palette.textSecondary,
                fontSize = 11.sp,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.dividerColor),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedActual.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(palette.actualFedGrey.copy(alpha = 0.55f)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedUser.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(palette.accentBlue),
            )
        }
    }
}
