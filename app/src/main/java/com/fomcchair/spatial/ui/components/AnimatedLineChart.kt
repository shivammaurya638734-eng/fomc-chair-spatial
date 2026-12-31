package com.fomcchair.spatial.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.model.MilestonePopupData
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.pico.spatial.ui.design.Text
import kotlin.math.roundToInt

@Composable
fun AnimatedLineChart(
    points: List<Float>,
    xAxisLabels: List<String>,
    milestone: MilestonePopupData?,
    isDark: Boolean,
    isPopupVisible: Boolean,
    onMilestoneToggle: () -> Unit,
    onMilestoneDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val progress = remember(points) { Animatable(0f) }

    LaunchedEffect(points) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        )
    }

    val rawMin = remember(points) { points.minOrNull() ?: 0f }
    val rawMax = remember(points) { points.maxOrNull() ?: 1f }
    val rawRange = (rawMax - rawMin).coerceAtLeast(0.5f)
    val verticalPad = rawRange * 0.14f
    val minVal = rawMin - verticalPad
    val maxVal = rawMax + verticalPad
    val range = (maxVal - minVal).coerceAtLeast(0.1f)
    val lineColor = if (isDark) palette.accentBlue.copy(alpha = 0.92f) else palette.actualFedGrey

    Column(modifier = modifier.fillMaxWidth()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp),
        ) {
            val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val topPad = 24f
            val bottomPad = 14f
            val usableHeight = (heightPx - topPad - bottomPad).coerceAtLeast(1f)
            val stepX = if (points.size > 1) widthPx / (points.size - 1) else widthPx

            fun pointOffset(index: Int): Offset {
                val safeIndex = index.coerceIn(0, (points.size - 1).coerceAtLeast(0))
                val x = safeIndex * stepX
                val normalized = (points[safeIndex] - minVal) / range
                val y = topPad + (1f - normalized) * usableHeight
                return Offset(x, y)
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                // 4 horizontal gridlines
                val gridCount = 4
                for (i in 0 until gridCount) {
                    val y = topPad + (usableHeight / (gridCount - 1)) * i
                    drawLine(
                        color = palette.chartGridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                if (points.size >= 2) {
                    val linePath = Path().apply {
                        val first = pointOffset(0)
                        moveTo(first.x, first.y)
                        for (i in 1 until points.size) {
                            val pt = pointOffset(i)
                            lineTo(pt.x, pt.y)
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        val last = pointOffset(points.size - 1)
                        val first = pointOffset(0)
                        lineTo(last.x, size.height)
                        lineTo(first.x, size.height)
                        close()
                    }

                    clipRect(right = size.width * progress.value) {
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    palette.accentBlue.copy(alpha = if (isDark) 0.24f else 0.14f),
                                    Color.Transparent,
                                ),
                                startY = topPad,
                                endY = size.height,
                            ),
                        )
                        drawPath(
                            path = linePath,
                            color = lineColor,
                            style = Stroke(
                                width = 2.6.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                }

                // Dashed vertical guide + glowing milestone dot
                if (milestone != null && points.isNotEmpty()) {
                    val revealThreshold = milestone.pointIndex.toFloat() / (points.size - 1).coerceAtLeast(1)
                    if (progress.value >= revealThreshold * 0.85f) {
                        val dotPos = pointOffset(milestone.pointIndex)
                        val dotAlpha = ((progress.value - revealThreshold * 0.85f) / 0.15f).coerceIn(0f, 1f)

                        drawLine(
                            color = palette.accentBlue.copy(alpha = 0.55f * dotAlpha),
                            start = Offset(dotPos.x, dotPos.y + 8f),
                            end = Offset(dotPos.x, size.height),
                            strokeWidth = 1.6.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
                        )
                        // Outer soft blue glow
                        drawCircle(
                            color = palette.accentBlue.copy(alpha = 0.30f * dotAlpha),
                            radius = 15.dp.toPx(),
                            center = dotPos,
                        )
                        // White halo ring
                        drawCircle(
                            color = Color.White.copy(alpha = 0.95f * dotAlpha),
                            radius = 7.5.dp.toPx(),
                            center = dotPos,
                        )
                        // Core accent dot
                        drawCircle(
                            color = palette.accentBlue.copy(alpha = dotAlpha),
                            radius = 5.2.dp.toPx(),
                            center = dotPos,
                        )
                    }
                }
            }

            // Clickable 36.dp target over the milestone dot + date label + SpatialPopup anchor
            if (milestone != null && points.isNotEmpty()) {
                val dotPos = pointOffset(milestone.pointIndex)
                val density = androidx.compose.ui.platform.LocalDensity.current
                val targetSizePx = with(density) { 36.dp.toPx() }
                val labelHalfWidthPx = with(density) { 26.dp.toPx() }
                val labelMinRightMarginPx = with(density) { 72.dp.toPx() }
                val labelOffsetY = (dotPos.y - with(density) { 30.dp.toPx() }).coerceAtLeast(0f).roundToInt()

                Text(
                    text = milestone.dateLabel,
                    color = palette.textPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    modifier = Modifier.offset {
                        IntOffset(
                            x = (dotPos.x - labelHalfWidthPx)
                                .coerceIn(0f, (widthPx - labelMinRightMarginPx).coerceAtLeast(0f))
                                .roundToInt(),
                            y = labelOffsetY,
                        )
                    },
                )

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (dotPos.x - targetSizePx / 2f).roundToInt(),
                                y = (dotPos.y - targetSizePx / 2f).roundToInt(),
                            )
                        }
                        .size(36.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onMilestoneToggle,
                        ),
                ) {
                    if (isPopupVisible) {
                        MilestonePopup(
                            milestone = milestone,
                            isDark = isDark,
                            onDismiss = onMilestoneDismiss,
                        )
                    }
                }
            }
        }

        if (xAxisLabels.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                xAxisLabels.forEach { label ->
                    Text(
                        text = label,
                        color = palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.4.sp,
                    )
                }
            }
        }
    }
}
