package com.finanzas.personal.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Verde = Color(0xFF12A87B)
val Rojo = Color(0xFFF0625D)

private val Claro = lightColorScheme(
    primary = Color(0xFF6C45E0), primaryContainer = Color(0xFFE9E2FF),
    secondaryContainer = Color(0xFFE9E2FF), background = Color(0xFFF8F6FC),
    surface = Color.White, surfaceContainer = Color.White,
    onBackground = Color(0xFF202A36), onSurface = Color(0xFF202A36),
    onSurfaceVariant = Color(0xFF788493), outlineVariant = Color(0xFFECE7F6)
)
private val Oscuro = darkColorScheme(
    primary = Color(0xFFA78BFA), primaryContainer = Color(0xFF2C2447),
    secondaryContainer = Color(0xFF2C2447), background = Color(0xFF13101F),
    surface = Color(0xFF1E1930), surfaceContainer = Color(0xFF1E1930),
    onBackground = Color(0xFFF4F6FA), onSurface = Color(0xFFF4F6FA),
    onSurfaceVariant = Color(0xFF9AA9BA), outlineVariant = Color(0xFF2C2447)
)

@Composable
fun TemaFinanzas(oscuro: Boolean, contenido: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (oscuro) Oscuro else Claro, content = contenido)
