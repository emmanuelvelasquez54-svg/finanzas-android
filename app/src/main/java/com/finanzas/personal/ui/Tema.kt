package com.finanzas.personal.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Verde = Color(0xFF25A875)
val Rojo = Color(0xFFE05260)

private val Claro = lightColorScheme(
    primary = Color(0xFF2878D0), primaryContainer = Color(0xFFDCEBFA),
    secondaryContainer = Color(0xFFDCEBFA), background = Color(0xFFF5F7FA),
    surface = Color.White, surfaceContainer = Color.White,
    onBackground = Color(0xFF202A36), onSurface = Color(0xFF202A36),
    onSurfaceVariant = Color(0xFF788493), outlineVariant = Color(0xFFE6EAF0)
)
private val Oscuro = darkColorScheme(
    primary = Color(0xFF438FE5), primaryContainer = Color(0xFF202F42),
    secondaryContainer = Color(0xFF202F42), background = Color(0xFF101722),
    surface = Color(0xFF192434), surfaceContainer = Color(0xFF192434),
    onBackground = Color(0xFFF4F6FA), onSurface = Color(0xFFF4F6FA),
    onSurfaceVariant = Color(0xFF9AA9BA), outlineVariant = Color(0xFF202F42)
)

@Composable
fun TemaFinanzas(oscuro: Boolean, contenido: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (oscuro) Oscuro else Claro, content = contenido)
