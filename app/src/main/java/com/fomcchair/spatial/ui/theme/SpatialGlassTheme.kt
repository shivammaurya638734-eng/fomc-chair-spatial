package com.fomcchair.spatial.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pico.spatial.ui.foundation.material.backgroundMaterial
import com.pico.spatial.ui.platform.Material
import com.pico.spatial.ui.platform.MaterialHighlight

@Immutable
data class SpatialGlassColors(
    val isDark: Boolean,
    val panelBg: Color,
    val panelSheenTop: Color,
    val panelSheenBottom: Color,
    val innerCardBg: Color,
    val innerCardBorder: Color,
    val panelBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accentBlue: Color,
    val accentBlueSoft: Color,
    val accentBlueBorder: Color,
    val actualFedGrey: Color,
    val negativeRed: Color,
    val pillBg: Color,
    val tileBg: Color,
    val tileBorder: Color,
    val primaryActionBg: Color,
    val primaryActionText: Color,
    val dividerColor: Color,
    val chartGridColor: Color,
    val popupBg: Color,
    val popupBorder: Color,
)

val DarkFrostColors = SpatialGlassColors(
    isDark = true,
    panelBg = Color(0xCC1E2024),
    panelSheenTop = Color(0x18FFFFFF),
    panelSheenBottom = Color(0x05000000),
    innerCardBg = Color(0x33FFFFFF),
    innerCardBorder = Color(0x28FFFFFF),
    panelBorder = Color(0x38FFFFFF),
    textPrimary = Color(0xFFF5F7FA),
    textSecondary = Color(0xFFB0B8C4),
    accentBlue = Color(0xFF4A8CFF),
    accentBlueSoft = Color(0x2B4A8CFF),
    accentBlueBorder = Color(0xCC4A8CFF),
    actualFedGrey = Color(0xFF7E8B99),
    negativeRed = Color(0xFFE05A5A),
    pillBg = Color(0x29FFFFFF),
    tileBg = Color(0x22FFFFFF),
    tileBorder = Color(0x30FFFFFF),
    primaryActionBg = Color(0xFFF2F4F8),
    primaryActionText = Color(0xFF16191E),
    dividerColor = Color(0x24FFFFFF),
    chartGridColor = Color(0x26FFFFFF),
    popupBg = Color(0xE8242830),
    popupBorder = Color(0x4DFFFFFF),
)

val LightFrostColors = SpatialGlassColors(
    isDark = false,
    panelBg = Color(0xD9EAE7E1),
    panelSheenTop = Color(0x48FFFFFF),
    panelSheenBottom = Color(0x0AFFFFFF),
    innerCardBg = Color(0x99FFFFFF),
    innerCardBorder = Color(0x80FFFFFF),
    panelBorder = Color(0x66FFFFFF),
    textPrimary = Color(0xFF1C1E21),
    textSecondary = Color(0xFF5A606A),
    accentBlue = Color(0xFF4A8CFF),
    accentBlueSoft = Color(0x244A8CFF),
    accentBlueBorder = Color(0xCC4A8CFF),
    actualFedGrey = Color(0xFF828E9C),
    negativeRed = Color(0xFFD94848),
    pillBg = Color(0x66D5D2CB),
    tileBg = Color(0x85FFFFFF),
    tileBorder = Color(0x73FFFFFF),
    primaryActionBg = Color(0xEBFFFFFF),
    primaryActionText = Color(0xFF1C1E21),
    dividerColor = Color(0x2E1C1E21),
    chartGridColor = Color(0x261C1E21),
    popupBg = Color(0xF2F2F0EC),
    popupBorder = Color(0xA6FFFFFF),
)

val LocalSpatialGlassColors = staticCompositionLocalOf { DarkFrostColors }

object SpatialGlassTheme {
    val colors: SpatialGlassColors
        @Composable get() = LocalSpatialGlassColors.current
}

object SpatialRadii {
    val mainPanel: Dp = 28.dp
    val popup: Dp = 22.dp
    val innerCard: Dp = 18.dp
    val rateTile: Dp = 16.dp
}

@Composable
fun SpatialGlassTheme(
    isDark: Boolean = true,
    content: @Composable () -> Unit,
) {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    CompositionLocalProvider(LocalSpatialGlassColors provides palette) {
        content()
    }
}

fun Modifier.spatialGlass(
    cornerRadius: Dp = SpatialRadii.mainPanel,
    isDark: Boolean = true,
    useNativeMaterial: Boolean = false,
): Modifier {
    val palette = if (isDark) DarkFrostColors else LightFrostColors
    val shape = RoundedCornerShape(cornerRadius)
    val base = if (useNativeMaterial) {
        this.clip(shape).backgroundMaterial(
            enable = true,
            style = if (isDark) Material.Thick else Material.Regular,
            highlight = MaterialHighlight.Automatic,
        )
    } else {
        this.clip(shape)
    }
    return base
        .background(palette.panelBg, shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(palette.panelSheenTop, palette.panelSheenBottom),
            ),
            shape = shape,
        )
        .border(width = 1.dp, color = palette.panelBorder, shape = shape)
}
