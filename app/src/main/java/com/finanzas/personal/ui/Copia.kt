package com.finanzas.personal.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.finanzas.personal.FinanzasViewModel

@Composable
fun Copia(vm: FinanzasViewModel) {
    var elegido by remember { mutableStateOf<Uri?>(null) }
    val guardar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) {
        if (it != null) vm.exportar(it)
    }
    val abrir = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { elegido = it }
    Tarjeta("Copia de seguridad") {
        Button({ guardar.launch("finanzas-${hoy()}.json") }) { Text("Guardar copia") }
        OutlinedButton({ abrir.launch(arrayOf("*/*")) }) { Text("Restaurar copia") }
        Text("El archivo no va cifrado: guárdalo en un lugar privado.")
        if (vm.aviso.isNotEmpty()) Text(vm.aviso)
    }
    elegido?.let { uri ->
        AlertDialog({ elegido = null },
            { TextButton({ vm.importar(uri); elegido = null }) { Text("Reemplazar", color = Rojo) } },
            dismissButton = { TextButton({ elegido = null }) { Text("Cancelar") } },
            title = { Text("¿Restaurar?") }, text = { Text("Se reemplazarán todos los datos actuales.") })
    }
}
