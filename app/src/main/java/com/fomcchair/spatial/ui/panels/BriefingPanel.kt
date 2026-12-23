package com.fomcchair.spatial.ui.panels

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.model.FomcMeeting
import com.fomcchair.spatial.ui.components.AnimatedLineChart
import com.fomcchair.spatial.ui.components.GlassPanel
import com.fomcchair.spatial.ui.components.InnerGlassCard
import com.fomcchair.spatial.ui.components.KpiMetricCard
import com.fomcchair.spatial.ui.components.PillBadge
import com.fomcchair.spatial.ui.components.SpatialWindowHandleBar
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.pico.spatial.ui.design.Text

@Composable
fun BriefingPanel(
    meeting: FomcMeeting,
    isDark: Boolean,
    isMilestonePopupOpen: Boolean,
    onMilestoneToggle: () -> Unit,
    onMilestoneDismiss: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors

    Column(modifier = modifier) {
        GlassPanel(
            isDark = isDark,
            modifier = Modifier.fillMaxWidth(),
            contentPadding = 24.dp,
        ) {
            // Header row + Dark/Light Frost toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "THE BRIEFING · ${meeting.dateLabel}",
                        color = palette.textPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    PillBadge(
                        text = meeting.caseBadge,
                        isDark = isDark,
                    )
                }

                // Theme toggle pill (Dark Frost / Light Frost)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.innerCardBg, RoundedCornerShape(50))
                        .border(1.dp, palette.innerCardBorder, RoundedCornerShape(50))
                        .clickable(onClick = onToggleTheme)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isDark) palette.accentBlue else palette.textPrimary),
                    )
                    Text(
                        text = if (isDark) "Dark" else "Light",
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3 KPI cards matching Mockup 3/4 layout
            val kpis = meeting.kpis
            if (kpis.size >= 2) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    KpiMetricCard(
                        metric = kpis[0],
                        isDark = isDark,
                        modifier = Modifier.weight(1f),
                    )
                    KpiMetricCard(
                        metric = kpis[1],
                        isDark = isDark,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            if (kpis.size >= 3) {
                Spacer(modifier = Modifier.height(10.dp))
                KpiMetricCard(
                    metric = kpis[2],
                    isDark = isDark,
                    inlineLayout = true,
                    modifier = Modifier.fillMaxWidth(0.68f),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chart card with animated path and clickable milestone dot
            InnerGlassCard(
                isDark = isDark,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = 14.dp,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = meeting.chartTitle,
                        color = palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.4.sp,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                    )
                    meeting.milestone?.let { ms ->
                        PillBadge(
                            text = if (isMilestonePopupOpen) "Close note" else "Tap ${ms.dateLabel}",
                            isDark = isDark,
                            accentStyle = true,
                            modifier = Modifier.clickable(onClick = onMilestoneToggle),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                AnimatedLineChart(
                    points = meeting.chartPoints,
                    xAxisLabels = meeting.chartXAxisLabels,
                    milestone = meeting.milestone,
                    isDark = isDark,
                    isPopupVisible = isMilestonePopupOpen,
                    onMilestoneToggle = onMilestoneToggle,
                    onMilestoneDismiss = onMilestoneDismiss,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Key Headlines
            Text(
                text = "KEY HEADLINES THIS WEEK",
                color = palette.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.7.sp,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                meeting.headlines.forEach { headline ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = "•  ",
                            color = palette.textSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = headline,
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        )
                    }
                }
            }
        }

        SpatialWindowHandleBar(isDark = isDark)
    }
}
