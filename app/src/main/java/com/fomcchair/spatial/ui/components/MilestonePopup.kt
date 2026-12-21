package com.fomcchair.spatial.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.fomcchair.spatial.model.MilestonePopupData
import com.fomcchair.spatial.ui.theme.DarkFrostColors
import com.fomcchair.spatial.ui.theme.LightFrostColors
import com.fomcchair.spatial.ui.theme.SpatialRadii
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.design.windows.SpatialPopup
import com.pico.spatial.ui.design.windows.popup.HorizontalPlacement
import com.pico.spatial.ui.design.windows.popup.VerticalPlacement
import com.pico.spatial.ui.design.windows.rememberSpatialPopupPositionProvider

@Composable
fun MilestonePopup(
    milestone: MilestonePopupData,
    isDark: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val shape = RoundedCornerShape(SpatialRadii.popup)
    val positionProvider = rememberSpatialPopupPositionProvider(
        horizontalPlacement = HorizontalPlacement.alignEnd(12.dp),
        verticalPlacement = VerticalPlacement.above(14.dp),
    )

    SpatialPopup(
        onDismissRequest = onDismiss,
        modifier = modifier,
        popupPositionProvider = positionProvider,
        cornerRadius = SpatialRadii.popup,
        defaultMinWidth = 310.dp,
        defaultMinHeight = 136.dp,
    ) {
        Column(
            modifier = Modifier
                .width(330.dp)
                .clip(shape)
                .background(palette.popupBg, shape)
                .border(width = 1.dp, color = palette.popupBorder, shape = shape)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = milestone.title,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    modifier = Modifier.weight(1f).padding(end = 10.dp),
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(palette.pillBg, CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "×",
                        color = palette.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            PillBadge(
                text = milestone.benchmarkBadge,
                isDark = isDark,
                accentStyle = true,
            )

            Text(
                text = milestone.body,
                color = palette.textSecondary,
                fontSize = 13.sp,
                lineHeight = 18.sp,
            )
        }
    }
}
