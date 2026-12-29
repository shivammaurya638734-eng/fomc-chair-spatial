package com.fomcchair.spatial.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.pico.spatial.ui.design.Text

@Composable
fun ScoreProgressBar(
    label: String,
    score: Int,
    isAccent: Boolean,
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val barColor = if (isAccent) palette.accentBlue else palette.actualFedGrey
    val pctTextColor = if (isAccent) palette.accentBlue else palette.textSecondary
    val trackColor = palette.dividerColor

    val animatedFraction by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = label,
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                color = palette.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Canvas(
                modifier = Modifier
                    .weight(1f)
                    .height(18.dp),
            ) {
                val trackHeight = 8.dp.toPx()
                val top = (size.height - trackHeight) / 2f
                val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(0f, top),
                    size = Size(size.width, trackHeight),
                    cornerRadius = corner,
                )

                val fillWidth = (size.width * animatedFraction).coerceAtLeast(trackHeight)
                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(0f, top),
                    size = Size(fillWidth, trackHeight),
                    cornerRadius = corner,
                )

                if (isAccent) {
                    val outerRadius = 7.dp.toPx()
                    val knobX = fillWidth.coerceIn(outerRadius, (size.width - outerRadius).coerceAtLeast(outerRadius))
                    val center = Offset(knobX, size.height / 2f)
                    drawCircle(
                        color = Color.White,
                        radius = outerRadius,
                        center = center,
                    )
                    drawCircle(
                        color = barColor,
                        radius = 4.6.dp.toPx(),
                        center = center,
                    )
                }
            }

            Text(
                text = "$score%",
                color = pctTextColor,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}
