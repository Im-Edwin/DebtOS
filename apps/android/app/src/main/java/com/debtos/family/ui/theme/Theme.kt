package com.debtos.family.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val scheme =
    darkColorScheme(
        primary = Color(0xFF22D3EE),
        onPrimary = Color(0xFF0B1220),
        surface = Color(0xFF0F172A),
        onSurface = Color(0xFFE2E8F0),
        background = Color(0xFF020617),
        onBackground = Color(0xFFE2E8F0),
        surfaceVariant = Color(0xFF1E293B),
        onSurfaceVariant = Color(0xFFCBD5E1)
    )

@Composable
fun DebtOsTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = AppTypography, content = content)
}
