
package com.patunganku.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val PatunganKuColorScheme = lightColorScheme(
    primary = Burgundy,
    onPrimary = AppBackground,

    secondary = PinkLight,
    onSecondary = TextPrimary,

    tertiary = SuccessBackground,

    background = AppBackground,
    onBackground = TextPrimary,

    surface = CardSurface,
    onSurface = TextPrimary,

    outline = BorderColor
)

@Suppress("UNUSED_PARAMETER")
@Composable
fun PatunganKuTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PatunganKuColorScheme,
        typography = Typography,
        content = content
    )
}
