package com.finanzas.personal.ui

import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.Categoria

@Composable
fun Categorias(vm: FinanzasViewModel) {
    val propias by vm.categoriasPropias.collectAsState()
    var nombre by remember { mutableStateOf("") }
    val limpio = nombre.trim()
    val reservadas = categorias.keys + listOf("Transferencia", "Ajuste")
    Tarjeta("Mis categorías") {
        propias.forEach { c ->
            TextButton({ vm.borrar(c) }) { Text("${c.nombre}  ✕") }
        }
        Campo("Nueva categoría", nombre) { nombre = it.take(24) }
        Button({ vm.guardar(Categoria(limpio)); nombre = "" },
            enabled = limpio.isNotEmpty() && reservadas.none { it.equals(limpio, true) } &&
                propias.none { it.nombre.equals(limpio, true) }) { Text("Agregar") }
        Text("Quitar una categoría no cambia los movimientos ya registrados.")
    }
}
