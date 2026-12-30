package com.finanzas.personal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import com.finanzas.personal.ui.App
import com.finanzas.personal.ui.TemaFinanzas

class MainActivity : ComponentActivity() {
    override fun onStart() {
        super.onStart()
        com.finanzas.personal.ui.alVolver()
    }

    override fun onStop() {
        super.onStop()
        com.finanzas.personal.ui.alSalir()
        refrescarWidget(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("ajustes", MODE_PRIVATE)
        setContent {
            var modo by remember { mutableStateOf(prefs.getString("tema", "Sistema")!!) }
            var ocultar by remember { mutableStateOf(prefs.getBoolean("ocultar", false)) }
            val oscuro = when (modo) { "Claro" -> false; "Oscuro" -> true; else -> isSystemInDarkTheme() }
            TemaFinanzas(oscuro) {
                com.finanzas.personal.ui.Candado {
                App(
                    modo = modo,
                    onModo = { modo = it; prefs.edit().putString("tema", it).apply() },
                    ocultar = ocultar,
                    onOcultar = { ocultar = !ocultar; prefs.edit().putBoolean("ocultar", ocultar).apply() }
                )
                }
            }
        }
    }
}
