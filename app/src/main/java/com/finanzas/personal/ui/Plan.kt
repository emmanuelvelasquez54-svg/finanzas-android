package com.finanzas.personal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.*

@Composable
fun Avance(titulo: String, parte: Long, total: Long, ocultar: Boolean, esGasto: Boolean, onClick: () -> Unit = {}) {
    val p = porcentaje(parte, total)
    val color = when {
        !esGasto -> Verde
        p >= 90 -> Rojo
        p >= 75 -> Color(0xFFE6B94F)
        else -> MaterialTheme.colorScheme.primary
    }
    Box(Modifier.clickable(onClick = onClick)) {
        Tarjeta(titulo) {
            Text("${dinero(parte, ocultar)} de ${dinero(total, ocultar)} · $p%")
            LinearProgressIndicator({ (p / 100f).coerceIn(0f, 1f) }, Modifier.fillMaxWidth(), color = color)
            if (esGasto && p >= 100) Text("Presupuesto alcanzado o excedido", color = Rojo)
        }
    }
}

@Composable
fun Planificacion(vm: FinanzasViewModel, ocultar: Boolean) {
    val presupuestos by vm.presupuestos.collectAsState()
    val metas by vm.metas.collectAsState()
    val movs by vm.movimientos.collectAsState()
    val propias by vm.categoriasPropias.collectAsState()
    var categoria by remember { mutableStateOf<String?>(null) }
    var meta by remember { mutableStateOf<Meta?>(null) }
    val mes = movs.filter { it.tipo == "Gasto" && it.fecha.startsWith(hoy().toString().take(7)) }

    Text("Presupuestos del mes", style = MaterialTheme.typography.titleMedium)
    presupuestos.forEach { p ->
        Avance(p.categoria, mes.filter { it.categoria == p.categoria }.sumOf { it.valor }, p.limite,
            ocultar, true) { categoria = p.categoria }
    }
    Button({ categoria = "Comida" }) { Text("Definir presupuesto") }
    Text("Metas de ahorro", style = MaterialTheme.typography.titleMedium)
    metas.forEach { m -> Avance(m.nombre, m.ahorrado, m.objetivo, ocultar, false) { meta = m } }
    Button({ meta = Meta(0, "", 0, 0) }) { Text("Crear meta") }

    categoria?.let { inicial ->
        var elegida by remember { mutableStateOf(inicial) }
        var limite by remember { mutableStateOf("") }
        val previo = presupuestos.find { it.categoria == elegida }
        Dialogo("Presupuesto mensual", (limite.toLongOrNull() ?: 0) > 0, { categoria = null },
            { vm.guardar(Presupuesto(elegida, limite.toLong())) }) {
            Selector("Categoría", categorias.keys.filter { it != "Salario" } + propias.map { it.nombre }, elegida) { elegida = it }
            Campo("Límite (COP)", limite, true) { limite = it }
            if (previo != null) TextButton({ vm.borrar(previo); categoria = null }) {
                Text("Eliminar presupuesto", color = Rojo)
            }
        }
    }
    meta?.let { m ->
        val nueva = m.id == 0L
        var nombre by remember { mutableStateOf(m.nombre) }
        var valor by remember { mutableStateOf("") }
        var retiro by remember { mutableStateOf(false) }
        val n = valor.toLongOrNull() ?: 0
        val valido = if (nueva) nombre.isNotBlank() && n > 0 else n > 0 && (!retiro || n <= m.ahorrado)
        Dialogo(if (nueva) "Nueva meta" else m.nombre, valido, { meta = null }, {
            vm.guardar(if (nueva) Meta(0, nombre.trim(), n, 0)
                else m.copy(ahorrado = m.ahorrado + if (retiro) -n else n))
        }) {
            if (nueva) Campo("Nombre", nombre) { nombre = it }
            else Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!retiro, { retiro = false }, { Text("Aportar") })
                FilterChip(retiro, { retiro = true }, { Text("Retirar") })
            }
            Campo(if (nueva) "Valor objetivo" else "Valor", valor, true) { valor = it }
        }
    }
}
