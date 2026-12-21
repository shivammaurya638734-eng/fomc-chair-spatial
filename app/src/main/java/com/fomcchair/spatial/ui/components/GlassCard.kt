package com.fomcchair.spatial.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fomcchair.spatial.model.KpiMetric
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.fomcchair.spatial.ui.theme.SpatialRadii
import com.fomcchair.spatial.ui.theme.spatialGlass
import com.pico.spatial.ui.design.Text

@Composable
fun GlassPanel(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SpatialRadii.mainPanel,
    contentPadding: Dp = 24.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .spatialGlass(
                cornerRadius = cornerRadius,
                isDark = isDark,
                useNativeMaterial = true,
            )
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun InnerGlassCard(
    isDark: Boolean,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = SpatialRadii.innerCard,
    contentPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val shape = RoundedCornerShape(cornerRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(palette.innerCardBg, shape)
            .border(width = 1.dp, color = palette.innerCardBorder, shape = shape)
            .padding(contentPadding),
        content = content,
    )
}

@Composable
fun PillBadge(
    text: String,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    accentStyle: Boolean = false,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val bgColor = if (accentStyle) palette.accentBlueSoft else palette.pillBg
    val textColor = if (accentStyle) palette.accentBlue else palette.textSecondary
    val borderColor = if (accentStyle) palette.accentBlue.copy(alpha = 0.35f) else Color.Transparent

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(bgColor, RoundedCornerShape(50))
            .then(
                if (accentStyle) {
                    Modifier.border(1.dp, borderColor, RoundedCornerShape(50))
                } else {
                    Modifier
                },
            )
            .padding(horizontal = 12.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun KpiMetricCard(
    metric: KpiMetric,
    isDark: Boolean,
    modifier: Modifier = Modifier,
    inlineLayout: Boolean = false,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val valueColor = if (metric.isNegative) palette.negativeRed else palette.textPrimary

    InnerGlassCard(
        isDark = isDark,
        modifier = modifier,
        contentPadding = 12.dp,
    ) {
        if (inlineLayout) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = metric.label,
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = if (metric.isNegative) "${metric.value} ↘" else metric.value,
                    color = valueColor,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                )
            }
            Text(
                text = metric.subtitle,
                color = palette.textSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 3.dp),
                maxLines = 1,
            )
        } else {
            Text(
                text = metric.label,
                color = palette.textPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
            Text(
                text = if (metric.isNegative) "${metric.value} ↘" else metric.value,
                color = valueColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 2.dp),
                maxLines = 1,
            )
            Text(
                text = metric.subtitle,
                color = palette.textSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(top = 2.dp),
                maxLines = 1,
            )
        }
    }
}

@Composable
fun SpatialWindowHandleBar(
    isDark: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.textSecondary.copy(alpha = 0.55f)),
        )
        Box(
            modifier = Modifier
                .padding(start = 10.dp)
                .width(84.dp)
                .height(5.dp)
                .clip(RoundedCornerShape(50))
                .background(palette.textSecondary.copy(alpha = 0.45f)),
        )
    }
}
