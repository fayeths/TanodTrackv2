package com.example.tanodtrack_v2

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp



/** Inter everywhere, without Material's default 0.5sp letter spacing and fixed line heights. */
private fun TextStyle.inter() = copy(
    fontFamily = Inter,
    letterSpacing = 0.sp,
    lineHeight = TextUnit.Unspecified
)

private val base = Typography()

private val TanodTypography = Typography(
    displayLarge = base.displayLarge.inter(),
    displayMedium = base.displayMedium.inter(),
    displaySmall = base.displaySmall.inter(),
    headlineLarge = base.headlineLarge.inter(),
    headlineMedium = base.headlineMedium.inter(),
    headlineSmall = base.headlineSmall.inter(),
    titleLarge = base.titleLarge.inter(),
    titleMedium = base.titleMedium.inter(),
    titleSmall = base.titleSmall.inter(),
    bodyLarge = base.bodyLarge.inter(),
    bodyMedium = base.bodyMedium.inter(),
    bodySmall = base.bodySmall.inter(),
    labelLarge = base.labelLarge.inter(),
    labelMedium = base.labelMedium.inter(),
    labelSmall = base.labelSmall.inter()
)

private val TanodColorScheme = lightColorScheme(
    primary = SpaceCadet,
    onPrimary = White,
    secondary = GargoyleGas,
    onSecondary = SpaceCadet,
    background = CanvasBg,
    onBackground = TextPrimary,
    surface = CardBg,
    onSurface = TextPrimary,
    surfaceVariant = AliceBlue,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    error = ChipRedText,
    onError = White
)

@Composable
fun TanodTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TanodColorScheme, typography = TanodTypography) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}