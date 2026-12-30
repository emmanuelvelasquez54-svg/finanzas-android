package com.finanzas.personal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.*

@Composable
fun Cuentas(vm: FinanzasViewModel, ocultar: Boolean) {
    val cuentas by vm.cuentas.collectAsState()
    val movs by vm.movimientos.collectAsState()
    var abierta by remember { mutableStateOf<Cuenta?>(null) }
    Pantalla("Cuentas") {
        Button({ abierta = Cuenta(0, "", "Efectivo", 0) }) { Text("Crear cuenta o tarjeta") }
        cuentas.forEach { c ->
            val s = saldo(c, movs)
            Box(Modifier.clickable { abierta = c }) {
                Tarjeta("${c.nombre} · ${c.tipo}") {
                    if (c.tipo == TARJETA) {
                        Text("Deuda ${dinero(-s, ocultar)}", style = MaterialTheme.typography.headlineSmall)
                        Text("Disponible ${dinero(c.cupo + s, ocultar)} de ${dinero(c.cupo, ocultar)}")
                        Text("Cuotas de este mes, sin intereses: ${dinero(movs.filter { it.cuentaId == c.id && it.tipo == "Gasto" }.sumOf { cuotaDelMes(it, java.time.YearMonth.from(hoy())) }, ocultar)}")
                        Text("Corte ${proxima(c.corte, hoy())} · Pago ${proxima(c.pago, hoy())}")
                    } else Text(dinero(s, ocultar), style = MaterialTheme.typography.headlineSmall)
                }
            }
        }
    }
    abierta?.let { c ->
        val nueva = c.id == 0L
        val actual = saldo(c, movs)
        var nombre by remember { mutableStateOf(c.nombre) }
        var tipo by remember { mutableStateOf(c.tipo) }
        val esTarjeta = tipo == TARJETA
        var monto by remember {
            mutableStateOf(if (nueva) "" else (if (c.tipo == TARJETA) -actual else actual).coerceAtLeast(0).toString())
        }
        val montoInicial = remember { monto }
        var cupo by remember { mutableStateOf(if (nueva) "" else c.cupo.toString()) }
        var corte by remember { mutableStateOf(if (nueva) "" else c.corte.toString()) }
        var pago by remember { mutableStateOf(if (nueva) "" else c.pago.toString()) }
        val valido = nombre.isNotBlank() &&
            cuentas.none { it.id != c.id && it.nombre.equals(nombre.trim(), true) } &&
            (!esTarjeta || ((cupo.toLongOrNull() ?: 0) > 0 && corte.toIntOrNull() in 1..31 && pago.toIntOrNull() in 1..31))
        Dialogo(if (nueva) "Nueva cuenta" else "Editar cuenta", valido, { abierta = null }, {
            val objetivo = (monto.toLongOrNull() ?: 0) * if (esTarjeta) -1 else 1
            val cuenta = c.copy(nombre = nombre.trim(), tipo = tipo,
                saldoInicial = if (nueva) objetivo else c.saldoInicial,
                cupo = cupo.toLongOrNull() ?: 0, corte = corte.toIntOrNull() ?: 0, pago = pago.toIntOrNull() ?: 0)
            vm.guardar(cuenta)
            // El ajuste queda como movimiento para conservar el rastro.
            if (!nueva && monto != montoInicial && objetivo != actual)
                vm.guardar(Movimiento(0, "Ajuste", objetivo - actual, c.id, null, "Ajuste", "Ajuste de saldo", hoy().toString()))
        }) {
            Campo("Nombre", nombre) { nombre = it }
            if (nueva) Selector("Tipo", listOf("Efectivo", "Ahorros", "Corriente", "Nequi", "Daviplata",
                "Billetera digital", TARJETA, "Otra"), tipo) { tipo = it }
            Campo(if (esTarjeta) "Deuda actual" else "Saldo actual", monto, true) { monto = it }
            if (esTarjeta) {
                Campo("Cupo total", cupo, true) { cupo = it }
                Campo("Día de corte (1-31)", corte, true) { corte = it }
                Campo("Día límite de pago (1-31)", pago, true) { pago = it }
            }
        }
    }
}
