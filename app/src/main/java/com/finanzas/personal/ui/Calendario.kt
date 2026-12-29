package com.finanzas.personal.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.finanzas.personal.domain.Pago
import java.time.YearMonth

@Composable
fun Calendario(pagos: List<Pago>) {
    var mes by remember { mutableStateOf(YearMonth.from(hoy())) }
    Tarjeta("Calendario de pagos") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton({ mes = mes.minusMonths(1) }) { Text("‹") }
            Text("$mes", Modifier.weight(1f))
            TextButton({ mes = mes.plusMonths(1) }) { Text("›") }
        }
        val vacios = mes.atDay(1).dayOfWeek.value - 1
        val celdas = listOf("L", "M", "X", "J", "V", "S", "D") + List(vacios) { "" } +
            (1..mes.lengthOfMonth()).map { "$it" }
        celdas.chunked(7).forEach { semana ->
            Row {
                (0..6).forEach { i ->
                    val t = semana.getOrElse(i) { "" }
                    val marcado = t.toIntOrNull()?.let { d -> pagos.any { it.fecha == mes.atDay(d).toString() } } == true
                    Box(Modifier.weight(1f).height(32.dp), contentAlignment = Alignment.Center) {
                        if (marcado) Box(Modifier.size(28.dp).background(Rojo, CircleShape))
                        Text(t, color = if (marcado) Color.White else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }
    }
}
