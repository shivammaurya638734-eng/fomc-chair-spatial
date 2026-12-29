package com.fomcchair.spatial.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.pico.spatial.ui.design.Text

@Composable
fun DualPathChart(
    actualPath: List<Float>,
    userPath: List<Float>,
    xAxisLabels: List<String>,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val progress = remember(actualPath, userPath) { Animatable(0f) }

    LaunchedEffect(actualPath, userPath) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        )
    }

    val allValues = remember(actualPath, userPath) { actualPath + userPath }
    val minVal = ((allValues.minOrNull() ?: 0f) - 0.35f).coerceAtLeast(0f)
    val maxVal = (allValues.maxOrNull() ?: 5f) + 0.35f
    val range = (maxVal - minVal).coerceAtLeast(0.5f)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(
                modifier = Modifier
                    .height(142.dp)
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "%.1f%%".format(maxVal),
                    color = palette.textSecondary.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
                Text(
                    text = "%.1f%%".format(minVal),
                    color = palette.textSecondary.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                )
            }

            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(142.dp),
            ) {
                val topPad = 14f
                val bottomPad = 12f
                val usableHeight = (size.height - topPad - bottomPad).coerceAtLeast(1f)

                // 4 horizontal gridlines
                for (i in 0 until 4) {
                    val y = topPad + (usableHeight / 3f) * i
                    drawLine(
                        color = palette.chartGridColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f,
                    )
                }

                fun buildPath(points: List<Float>): Path {
                    val path = Path()
                    if (points.size < 2) return path
                    val stepX = size.width / (points.size - 1)
                    points.forEachIndexed { idx, value ->
                        val x = idx * stepX
                        val norm = ((value - minVal) / range).coerceIn(0f, 1f)
                        val y = topPad + (1f - norm) * usableHeight
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    return path
                }

                clipRect(right = size.width * progress.value) {
                    if (actualPath.size >= 2) {
                        drawPath(
                            path = buildPath(actualPath),
                            color = palette.actualFedGrey,
                            style = Stroke(
                                width = 2.4.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                            ),
                        )
                    }
                    if (userPath.size >= 2) {
                        drawPath(
                            path = buildPath(userPath),
                            color = palette.accentBlue,
                            style = Stroke(
                                width = 2.8.dp.toPx(),
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round,
                            ),
                        )
                    }
                }
            }
        }

        if (xAxisLabels.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 34.dp, top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                xAxisLabels.forEach { label ->
                    Text(
                        text = label,
                        color = palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
