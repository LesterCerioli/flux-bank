package com.fluxbank.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val FluxColorScheme = darkColorScheme(
    primary = PrimaryAccent,
    secondary = SecondaryAccent,
    background = PrimaryBackground,
    surface = SecondaryBackground,
    onPrimary = PrimaryText,
    onSecondary = PrimaryText,
    onBackground = PrimaryText,
    onSurface = PrimaryText,
    outline = OutlineBlue
)

@Composable
fun FluxBankTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FluxColorScheme,
        typography = FluxTypography,
        content = content
    )
}
