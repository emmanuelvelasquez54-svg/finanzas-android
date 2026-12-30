package com.finanzas.personal.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.R
import com.finanzas.personal.domain.*

val categorias = mapOf(
    "Comida" to Icons.Filled.Restaurant, "Transporte" to Icons.Filled.DirectionsBus,
    "Hogar" to Icons.Filled.Home, "Servicios" to Icons.Filled.Bolt,
    "Salud" to Icons.Filled.Favorite, "Educación" to Icons.Filled.School,
    "Ocio" to Icons.Filled.SportsEsports, "Salario" to Icons.Filled.Payments,
    "Otros" to Icons.Filled.Category
)

@Composable
fun Fila(m: Movimiento, cuenta: String, ocultar: Boolean, onClick: () -> Unit) {
    val color = when (m.tipo) { "Ingreso" -> Verde; "Gasto" -> Rojo; else -> MaterialTheme.colorScheme.primary }
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp)) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center) {
                Icon(categorias[m.categoria] ?: if (m.tipo == "Transferencia") Icons.Filled.SwapHoriz else Icons.Filled.Label, null, tint = color)
            }
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(m.descripcion.ifBlank { m.categoria }, maxLines = 1, fontWeight = FontWeight.Medium)
                Text("$cuenta · ${m.fecha}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            val signo = when (m.tipo) { "Ingreso" -> "+"; "Gasto" -> "-"; else -> "" }
            Text(signo + dinero(m.valor, ocultar), color = color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun Inicio(vm: FinanzasViewModel, ocultar: Boolean, onOcultar: () -> Unit) {
    val cuentas by vm.cuentas.collectAsState()
    val movs by vm.movimientos.collectAsState()
    val metas by vm.metas.collectAsState()
    val presupuestos by vm.presupuestos.collectAsState()
    var editar by remember { mutableStateOf<Movimiento?>(null) }
    val mes = movs.filter { it.fecha.startsWith(hoy().toString().take(7)) }
    val gastos = total("Gasto", mes)
    Pantalla("Finanzas") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_launcher), null, Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)))
            Text("  Tu dinero, bajo control", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(
            Brush.linearGradient(listOf(Color(0xFF6C45E0), Color(0xFF0B8585)))),
            color = Color.Transparent, contentColor = Color.White) {
            Column(Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Saldo neto", Modifier.weight(1f))
                    IconButton(onOcultar) {
                        Icon(if (ocultar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Ocultar saldos")
                    }
                }
                Text(dinero(cuentas.sumOf { saldo(it, movs) }, ocultar),
                    style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
                val reservado = metas.sumOf { it.ahorrado }
                Text("Reservado: ${dinero(reservado, ocultar)} · Disponible: ${dinero(cuentas.filter { it.tipo != TARJETA }.sumOf { saldo(it, movs) } - reservado, ocultar)}")
                Text("Deuda en tarjetas: ${dinero(-cuentas.filter { it.tipo == TARJETA }.sumOf { saldo(it, movs) }, ocultar)}")
                Text("Balance del mes: ${dinero(total("Ingreso", mes) - gastos, ocultar)}")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) {
                Tarjeta("Ingresos") { Text(dinero(total("Ingreso", mes), ocultar), color = Verde, fontWeight = FontWeight.Bold) }
            }
            Box(Modifier.weight(1f)) {
                Tarjeta("Gastos") { Text(dinero(gastos, ocultar), color = Rojo, fontWeight = FontWeight.Bold) }
            }
        }
        if (gastos > 0) Tarjeta("En qué gastas este mes") {
            mes.filter { it.tipo == "Gasto" }.groupBy { it.categoria }
                .mapValues { e -> e.value.sumOf { it.valor } }
                .entries.sortedByDescending { it.value }.take(4).forEach { (nombre, v) ->
                    Text("$nombre · ${v * 100 / gastos}%")
                    LinearProgressIndicator({ v.toFloat() / gastos }, Modifier.fillMaxWidth())
                }
        }
        presupuestos.forEach { p ->
            Avance(p.categoria, mes.filter { it.tipo == "Gasto" && it.categoria == p.categoria }.sumOf { it.valor },
                p.limite, ocultar, true)
        }
        Text("Últimos movimientos", style = MaterialTheme.typography.titleMedium)
        if (movs.isEmpty()) Tarjeta("Todo listo para empezar") { Text("Crea una cuenta y toca + para registrar.") }
        movs.take(5).forEach { m ->
            Fila(m, cuentas.find { it.id == m.cuentaId }?.nombre ?: "", ocultar) { editar = m }
        }
    }
    editar?.let { FormMovimiento(vm, it) { editar = null } }
}
