package com.fomcchair.spatial.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.model.CrisisCase
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.fomcchair.spatial.ui.theme.spatialGlass
import com.pico.spatial.ui.design.Text

@Composable
fun YearNavRail(
    cases: List<CrisisCase>,
    selectedCaseId: String,
    isDark: Boolean,
    onSelectCase: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors

    Column(
        modifier = modifier
            .width(68.dp)
            .spatialGlass(cornerRadius = 28.dp, isDark = isDark, useNativeMaterial = true)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        cases.forEach { caseItem ->
            val isSelected = caseItem.id == selectedCaseId
            val shape = RoundedCornerShape(18.dp)
            val bgColor = if (isSelected) palette.accentBlueSoft else Color.Transparent
            val borderColor = if (isSelected) palette.accentBlueBorder else Color.Transparent
            val contentColor = if (isSelected) palette.textPrimary else palette.textSecondary

            Column(
                modifier = Modifier
                    .width(52.dp)
                    .clip(shape)
                    .background(bgColor, shape)
                    .border(width = if (isSelected) 1.5.dp else 0.dp, color = borderColor, shape = shape)
                    .clickable { onSelectCase(caseItem.id) }
                    .padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MiniCalendarIcon(
                    color = if (isSelected) palette.accentBlue else contentColor,
                    isLive = caseItem.id == "live_today",
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = caseItem.yearLabel,
                    color = contentColor,
                    fontSize = 11.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun MiniCalendarIcon(
    color: Color,
    isLive: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val stroke = 1.4.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = Offset(1f, 3f),
            size = Size(size.width - 2f, size.height - 4f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = stroke),
        )
        drawLine(
            color = color,
            start = Offset(2f, 7f),
            end = Offset(size.width - 2f, 7f),
            strokeWidth = stroke,
        )
        if (isLive) {
            drawCircle(
                color = color,
                radius = 2.4.dp.toPx(),
                center = Offset(size.width / 2f, size.height * 0.65f),
            )
        } else {
            val dotR = 1.1.dp.toPx()
            val y1 = size.height * 0.57f
            val y2 = size.height * 0.76f
            listOf(0.32f, 0.5f, 0.68f).forEach { xf ->
                drawCircle(color = color, radius = dotR, center = Offset(size.width * xf, y1))
                drawCircle(color = color, radius = dotR, center = Offset(size.width * xf, y2))
            }
        }
    }
}
