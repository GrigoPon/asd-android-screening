package com.example.asdscreening.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val Scheme = lightColorScheme(
    primary = Palette.Green,
    onPrimary = Palette.Ivory,
    background = Palette.Ivory,
    onBackground = Palette.DarkGreen,
    surface = Palette.Card,
    onSurface = Palette.DarkGreen,
    outline = Palette.Pale,
)

@Composable
fun AsdTheme(content: @Composable () -> Unit) {
    // Шрифт по умолчанию на Android — Roboto (sans-serif), как требует ТЗ.
    MaterialTheme(colorScheme = Scheme, content = content)
}
