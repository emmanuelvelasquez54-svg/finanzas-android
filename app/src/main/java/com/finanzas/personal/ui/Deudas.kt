package com.finanzas.personal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.*
import java.time.LocalDate

@Composable
fun Obligaciones(vm: FinanzasViewModel, ocultar: Boolean) {
    val deudas by vm.deudas.collectAsState()
    val pagos by vm.pagos.collectAsState()
    val cuentas by vm.cuentas.collectAsState()
    var deuda by remember { mutableStateOf<Deuda?>(null) }
    var pago by remember { mutableStateOf<Pago?>(null) }

    Text("Deudas", style = MaterialTheme.typography.titleMedium)
    deudas.forEach { d ->
        Avance("${d.acreedor} · pagado", d.monto - d.pendiente, d.monto, ocultar, false) { deuda = d }
    }
    Button({ deuda = Deuda(0, "", 0, 0) }) { Text("Agregar deuda") }
    Text("Pagos y suscripciones", style = MaterialTheme.typography.titleMedium)
    Calendario(pagos)
    pagos.forEach { p ->
        Box(Modifier.clickable { pago = p }) {
            Tarjeta(p.nombre) {
                Text("${dinero(p.valor, ocultar)} · vence ${p.fecha}" + if (p.mensual) " · mensual" else "")
                if (p.fecha < hoy().toString()) Text("Vencido", color = Rojo)
            }
        }
    }
    Button({ pago = Pago(0, "", 0, hoy().toString(), true) }) { Text("Programar pago") }

    deuda?.let { d ->
        val nueva = d.id == 0L
        var nombre by remember { mutableStateOf("") }
        var valor by remember { mutableStateOf("") }
        var cuenta by remember { mutableStateOf(cuentas.firstOrNull()) }
        val n = valor.toLongOrNull() ?: 0
        val valido = n > 0 && if (nueva) nombre.isNotBlank() else n <= d.pendiente && cuenta != null
        Dialogo(if (nueva) "Nueva deuda" else "Abonar a ${d.acreedor}", valido, { deuda = null }, {
            if (nueva) vm.guardar(Deuda(0, nombre.trim(), n, n)) else vm.abonar(d, n, cuenta!!.id)
        }) {
            if (nueva) Campo("Acreedor", nombre) { nombre = it }
            else {
                Text("Pendiente: ${dinero(d.pendiente, ocultar)}")
                Selector("Cuenta", cuentas.map { it.nombre }, cuenta?.nombre ?: "Crea una") { x ->
                    cuenta = cuentas.first { it.nombre == x }
                }
            }
            Campo(if (nueva) "Monto pendiente (COP)" else "Valor del abono", valor, true) { valor = it }
        }
    }
    pago?.let { p ->
        if (p.id == 0L) {
            var nombre by remember { mutableStateOf("") }
            var valor by remember { mutableStateOf("") }
            var fecha by remember { mutableStateOf(p.fecha) }
            var mensual by remember { mutableStateOf(true) }
            val n = valor.toLongOrNull() ?: 0
            val valido = nombre.isNotBlank() && n > 0 && runCatching { LocalDate.parse(fecha) }.isSuccess
            Dialogo("Programar pago", valido, { pago = null },
                { vm.guardar(Pago(0, nombre.trim(), n, fecha, mensual)) }) {
                Campo("Nombre", nombre) { nombre = it }
                Campo("Valor (COP)", valor, true) { valor = it }
                Campo("Vence (AAAA-MM-DD)", fecha) { fecha = it }
                FilterChip(mensual, { mensual = !mensual }, { Text("Se repite cada mes") })
            }
        } else {
            var cuenta by remember { mutableStateOf(cuentas.firstOrNull()) }
            Dialogo("¿Ya pagaste ${p.nombre}?", cuenta != null, { pago = null }, { vm.pagar(p, cuenta!!.id) }) {
                Text("Guardar registra un gasto de ${dinero(p.valor, ocultar)}.")
                Selector("Cuenta", cuentas.map { it.nombre }, cuenta?.nombre ?: "Crea una") { x ->
                    cuenta = cuentas.first { it.nombre == x }
                }
                TextButton({ vm.borrar(p); pago = null }) { Text("Eliminar pago programado", color = Rojo) }
            }
        }
    }
}
