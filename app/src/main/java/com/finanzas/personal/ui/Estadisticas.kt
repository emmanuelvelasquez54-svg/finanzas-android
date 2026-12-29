package com.finanzas.personal.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.*
import java.time.YearMonth

private val tonos = listOf(Color(0xFF6C45E0), Color(0xFF0FA3A3), Color(0xFFFFC857), Color(0xFFF0625D),
    Color(0xFFE667AF), Color(0xFF788493))

@Composable
fun Estadisticas(vm: FinanzasViewModel, ocultar: Boolean) {
    val movs by vm.movimientos.collectAsState()
    var mes by remember { mutableStateOf(YearMonth.from(hoy())) }
    fun de(m: YearMonth) = movs.filter { it.fecha.startsWith(m.toString()) }
    val actual = de(mes)
    val ingresos = total("Ingreso", actual)
    val gastos = total("Gasto", actual)
    val antes = total("Gasto", de(mes.minusMonths(1)))
    val exportar = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) {
        if (it != null) vm.exportarCsv(it)
    }
    val pdf = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) {
        if (it != null) vm.exportarPdf(it, mes.toString())
    }
    Pantalla("Estadísticas") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton({ mes = mes.minusMonths(1) }) { Text("Anterior") }
            Text("$mes", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            TextButton({ mes = mes.plusMonths(1) }) { Text("Siguiente") }
        }
        Tarjeta("Resumen") {
            Text("Ingresos ${dinero(ingresos, ocultar)}", color = Verde)
            Text("Gastos ${dinero(gastos, ocultar)}", color = Rojo)
            Text("Balance ${dinero(ingresos - gastos, ocultar)}")
            if (antes > 0) Text("Gastos frente al mes anterior: ${(gastos - antes) * 100 / antes}%")
        }
        val meses = (5 downTo 0).map { mes.minusMonths(it.toLong()) }
        val datos = meses.map { total("Ingreso", de(it)) to total("Gasto", de(it)) }
        val maximo = datos.maxOf { maxOf(it.first, it.second) }.coerceAtLeast(1)
        Tarjeta("Ingresos y gastos · toca un mes") {
            Row(Modifier.fillMaxWidth().height(140.dp), verticalAlignment = Alignment.Bottom) {
                meses.zip(datos).forEach { (m, d) ->
                    Column(Modifier.weight(1f).clickable { mes = m }, horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.height(110.dp), Arrangement.spacedBy(3.dp), Alignment.Bottom) {
                            listOf(d.first to Verde, d.second to Rojo).forEach { (v, color) ->
                                Box(Modifier.width(10.dp).height((110 * v.toFloat() / maximo).dp).background(color))
                            }
                        }
                        Text("%02d".format(m.monthValue), style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        val grupos = actual.filter { it.tipo == "Gasto" }.groupBy { it.categoria }
            .map { (k, v) -> k to v.sumOf { it.valor } }.sortedByDescending { it.second }
        Tarjeta("Gastos por categoría") {
            if (gastos == 0L) Text("Sin gastos en este mes.")
            else {
                Canvas(Modifier.size(160.dp).align(Alignment.CenterHorizontally).padding(16.dp)) {
                    var inicio = -90f
                    grupos.forEachIndexed { i, g ->
                        val angulo = 360f * g.second / gastos
                        drawArc(tonos[i % tonos.size], inicio, angulo, false, style = Stroke(28.dp.toPx()))
                        inicio += angulo
                    }
                }
                grupos.forEachIndexed { i, (nombre, v) ->
                    Text("● $nombre: ${dinero(v, ocultar)} (${porcentaje(v, gastos)}%)", color = tonos[i % tonos.size])
                }
            }
        }
        Button({ pdf.launch("informe-$mes.pdf") }) { Text("Informe del mes (PDF)") }
        OutlinedButton({ exportar.launch("finanzas-movimientos.csv") }) { Text("Exportar movimientos (CSV)") }
    }
}
