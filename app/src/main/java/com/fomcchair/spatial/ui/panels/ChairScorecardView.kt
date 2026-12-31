package com.fomcchair.spatial.ui.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.domain.MacroSimulationEngine
import com.fomcchair.spatial.model.CrisisCase
import com.fomcchair.spatial.model.SimulationResult
import com.fomcchair.spatial.ui.components.GlassPanel
import com.fomcchair.spatial.ui.components.InnerGlassCard
import com.fomcchair.spatial.ui.components.PillBadge
import com.fomcchair.spatial.ui.components.ScoreProgressBar
import com.fomcchair.spatial.ui.components.SpatialWindowHandleBar
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.fomcchair.spatial.ui.theme.spatialGlass
import com.pico.spatial.ui.design.Text

@Composable
fun ChairScorecardView(
    crisisCase: CrisisCase,
    result: SimulationResult,
    isDark: Boolean,
    onReplay: () -> Unit,
    onTryNextCase: (String) -> Unit,
    onOpenLiveCall: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val nextCaseId = when (crisisCase.id) {
        "gfc_2008" -> "covid_2020"
        "covid_2020" -> "inflation_2022"
        else -> "gfc_2008"
    }
    val nextCaseLabel = when (nextCaseId) {
        "covid_2020" -> "Try 2020 Crisis"
        "inflation_2022" -> "Try 2022 Crisis"
        else -> "Try 2008 Crisis"
    }
    val caseLabel = crisisCase.subtitle.substringBefore(":").ifBlank { "CASE" }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GlassPanel(
            isDark = isDark,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 26.dp,
        ) {
            // Header row
            val scorecardTitle = if (crisisCase.id == "live_today") {
                "CHAIR SCORECARD · LIVE CALL"
            } else {
                "CHAIR SCORECARD · ${crisisCase.yearLabel.uppercase()} CRISIS"
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillBadge(text = "$caseLabel · COMPLETED", isDark = isDark)
                Text(
                    text = scorecardTitle,
                    color = palette.textPrimary,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.innerCardBg, RoundedCornerShape(50))
                        .border(1.dp, palette.innerCardBorder, RoundedCornerShape(50))
                        .clickable(onClick = onToggleTheme)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                ) {
                    Text(
                        text = if (isDark) "Dark" else "Light",
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3-Meeting Timeline Card
            InnerGlassCard(
                isDark = isDark,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 16.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    result.decisions.forEachIndexed { idx, dec ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = "${dec.shortDate}: ${MacroSimulationEngine.formatBps(dec.bpsChange)}",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(palette.accentBlue),
                            )
                            Text(
                                text = "Meeting ${dec.meetingNumber}",
                                color = palette.textSecondary,
                                fontSize = 11.sp,
                            )
                        }
                        if (idx < result.decisions.lastIndex) {
                            Text(
                                text = "→",
                                color = palette.textSecondary,
                                fontSize = 16.sp,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(palette.dividerColor),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Side-by-side YOUR RECORD vs ACTUAL FED comparison card
            InnerGlassCard(
                isDark = isDark,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 20.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    // Left column: YOUR RECORD
                    val scoreDelta = result.userMetrics.overallScore - result.actualFedMetrics.overallScore
                    val deltaLabel = when {
                        scoreDelta > 0 -> "+$scoreDelta vs Fed"
                        scoreDelta < 0 -> "$scoreDelta vs Fed"
                        else -> "Even vs Fed"
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(bottom = 14.dp)) {
                            Text(
                                text = "YOUR RECORD",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                            )
                            Text(
                                text = "Score: ${result.userMetrics.overallScore}/100 · $deltaLabel",
                                color = if (scoreDelta >= 0) palette.accentBlue else palette.textSecondary,
                                fontSize = 12.sp,
                                fontWeight = if (scoreDelta >= 0) FontWeight.SemiBold else FontWeight.Normal,
                            )
                        }
                        ScoreProgressBar(
                            label = "Inflation Control",
                            score = result.userMetrics.inflationControl,
                            isAccent = true,
                            isDark = isDark,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreProgressBar(
                            label = "Employment Protection",
                            score = result.userMetrics.employmentProtection,
                            isAccent = true,
                            isDark = isDark,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreProgressBar(
                            label = "Market Stability",
                            score = result.userMetrics.marketStability,
                            isAccent = true,
                            isDark = isDark,
                        )
                    }

                    // Hairline center divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(palette.dividerColor),
                    )

                    // Right column: ACTUAL FED
                    Column(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(bottom = 14.dp)) {
                            Text(
                                text = "ACTUAL FED",
                                color = palette.textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp,
                            )
                            Text(
                                text = "Score: ${result.actualFedMetrics.overallScore}/100",
                                color = palette.textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        ScoreProgressBar(
                            label = " ",
                            score = result.actualFedMetrics.inflationControl,
                            isAccent = false,
                            isDark = isDark,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreProgressBar(
                            label = " ",
                            score = result.actualFedMetrics.employmentProtection,
                            isAccent = false,
                            isDark = isDark,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        ScoreProgressBar(
                            label = " ",
                            score = result.actualFedMetrics.marketStability,
                            isAccent = false,
                            isDark = isDark,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Verdict Card
            InnerGlassCard(
                isDark = isDark,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 18.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "AI VERDICT & 12-MONTH OUTCOME",
                        color = palette.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                    PillBadge(
                        text = "RATING: ${result.ratingBadge}",
                        isDark = isDark,
                        accentStyle = true,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${result.verdictSummary}\"",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom floating ornament dock
        Row(
            modifier = Modifier
                .spatialGlass(cornerRadius = 50.dp, isDark = isDark, useNativeMaterial = true)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OrnamentDockButton(
                text = if (crisisCase.id == "live_today") "↻  Replay Live" else "↻  Replay ${crisisCase.yearLabel}",
                isDark = isDark,
                onClick = onReplay,
            )
            OrnamentDockButton(
                text = "✦  $nextCaseLabel",
                isDark = isDark,
                isPrimary = true,
                onClick = { onTryNextCase(nextCaseId) },
            )
            OrnamentDockButton(
                text = "◎  Today's Live Call",
                isDark = isDark,
                onClick = onOpenLiveCall,
            )
        }

        SpatialWindowHandleBar(isDark = isDark)
    }
}

@Composable
private fun OrnamentDockButton(
    text: String,
    isDark: Boolean,
    isPrimary: Boolean = false,
    onClick: () -> Unit,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val shape = RoundedCornerShape(50)
    val bgColor = if (isPrimary) palette.accentBlueSoft else palette.innerCardBg
    val borderColor = if (isPrimary) palette.accentBlueBorder else palette.innerCardBorder

    Box(
        modifier = Modifier
            .clip(shape)
            .background(bgColor, shape)
            .border(width = 1.dp, color = borderColor, shape = shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
