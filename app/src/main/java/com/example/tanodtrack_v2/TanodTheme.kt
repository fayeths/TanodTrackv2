package com.example.tanodtrack_v2

import com.example.tanodtrack_v2.ui.theme.Typography
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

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
    MaterialTheme(colorScheme = TanodColorScheme, typography = Typography) {        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}