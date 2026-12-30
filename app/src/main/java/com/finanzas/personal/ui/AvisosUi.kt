package com.finanzas.personal.ui

import android.Manifest
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.finanzas.personal.programarAvisos

@Composable
fun Avisos() {
    val c = LocalContext.current
    val prefs = remember { c.getSharedPreferences("ajustes", Context.MODE_PRIVATE) }
    var activos by remember { mutableStateOf(prefs.getBoolean("avisos", false)) }
    fun poner(v: Boolean) { activos = v; prefs.edit().putBoolean("avisos", v).apply(); programarAvisos(c, v) }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { poner(it) }
    Tarjeta("Avisos de pagos") {
        Switch(activos, {
            if (it && Build.VERSION.SDK_INT >= 33) permiso.launch(Manifest.permission.POST_NOTIFICATIONS) else poner(it)
        })
        Text("Revisión diaria de lo vencido o que vence en 2 días. La hora puede variar.")
    }
}
