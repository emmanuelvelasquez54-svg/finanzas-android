package com.finanzas.personal.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.*
import java.time.LocalDate
import java.time.ZoneId

fun hoy(): LocalDate = LocalDate.now(ZoneId.of("America/Bogota"))
fun dinero(v: Long, ocultar: Boolean) = if (ocultar) "••••••" else formatoCop(v)

@Composable
private fun Selector(titulo: String, opciones: List<String>, valor: String, onValor: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        OutlinedButton({ abierto = true }, Modifier.fillMaxWidth()) { Text("$titulo: $valor") }
        DropdownMenu(abierto, { abierto = false }) {
            opciones.forEach { DropdownMenuItem({ Text(it) }, { onValor(it); abierto = false }) }
        }
    }
}

@Composable
private fun Campo(titulo: String, valor: String, numero: Boolean = false, onValor: (String) -> Unit) =
    OutlinedTextField(
        valor, { onValor(if (numero) it.filter(Char::isDigit).take(13) else it) },
        Modifier.fillMaxWidth(), label = { Text(titulo) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = if (numero) KeyboardType.Number else KeyboardType.Text)
    )

@Composable
private fun Dialogo(titulo: String, valido: Boolean, cerrar: () -> Unit, guardar: () -> Unit,
                    contenido: @Composable ColumnScope.() -> Unit) = AlertDialog(
    onDismissRequest = cerrar,
    title = { Text(titulo) },
    text = {
        Column(Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp), content = contenido)
    },
    confirmButton = { Button({ guardar(); cerrar() }, enabled = valido) { Text("Guardar") } },
    dismissButton = { TextButton(cerrar) { Text("Cancelar") } }
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormMovimiento(vm: FinanzasViewModel, previo: Movimiento?, cerrar: () -> Unit) {
    val cuentas by vm.cuentas.collectAsState()
    if (cuentas.isEmpty()) {
        AlertDialog(cerrar, { TextButton(cerrar) { Text("Entendido") } },
            title = { Text("Primero crea una cuenta") }, text = { Text("Hazlo en la sección Cuentas.") })
        return
    }
    fun nombre(id: Long?) = cuentas.find { it.id == id }?.nombre
    var tipo by remember { mutableStateOf(previo?.tipo ?: "Gasto") }
    var valor by remember { mutableStateOf(previo?.valor?.toString() ?: "") }
    var origen by remember { mutableStateOf(previo?.cuentaId ?: cuentas.first().id) }
    var destino by remember { mutableStateOf(previo?.destinoId) }
    var categoria by remember { mutableStateOf(previo?.categoria ?: "Otros") }
    var nota by remember { mutableStateOf(previo?.descripcion ?: "") }
    var fecha by remember { mutableStateOf(previo?.fecha ?: hoy().toString()) }
    var confirmar by remember { mutableStateOf(false) }
    val transferencia = tipo == "Transferencia"
    val valido = (valor.toLongOrNull() ?: 0) > 0 && runCatching { LocalDate.parse(fecha) }.isSuccess &&
        (!transferencia || (destino != null && destino != origen))
    Dialogo(if (previo == null) "Nuevo movimiento" else "Editar movimiento", valido, cerrar, {
        vm.guardar(Movimiento(previo?.id ?: 0, tipo, valor.toLong(), origen,
            if (transferencia) destino else null,
            if (transferencia) "Transferencia" else categoria, nota.trim(), fecha))
    }) {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Gasto", "Ingreso", "Transferencia").forEach {
                FilterChip(tipo == it, { tipo = it; if (categoria == "Transferencia") categoria = "Otros" }, { Text(it) })
            }
        }
        OutlinedTextField(valor, { valor = it.filter(Char::isDigit).take(13) }, Modifier.fillMaxWidth(),
            prefix = { Text("$ ") }, placeholder = { Text("0") }, singleLine = true,
            textStyle = MaterialTheme.typography.displaySmall,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
        Selector("Cuenta", cuentas.map { it.nombre }, nombre(origen) ?: "") { n ->
            origen = cuentas.first { it.nombre == n }.id
        }
        if (transferencia) Selector("Hacia", cuentas.filter { it.id != origen }.map { it.nombre },
            nombre(destino) ?: "Elegir") { n -> destino = cuentas.first { it.nombre == n }.id }
        else Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            categorias.forEach { (n, icono) ->
                FilterChip(categoria == n, { categoria = n }, { Text(n) }, leadingIcon = { Icon(icono, null) })
            }
        }
        var calendario by remember { mutableStateOf(false) }
        OutlinedButton({ calendario = true }, Modifier.fillMaxWidth()) { Text("Fecha: $fecha") }
        if (calendario) {
            val estado = rememberDatePickerState(LocalDate.parse(fecha).toEpochDay() * 86_400_000)
            DatePickerDialog({ calendario = false }, { TextButton({
                estado.selectedDateMillis?.let { fecha = LocalDate.ofEpochDay(it / 86_400_000).toString() }
                calendario = false
            }) { Text("Aceptar") } }) { DatePicker(estado) }
        }
        Campo("Descripción (opcional)", nota) { nota = it }
        if (previo != null) TextButton({
            if (confirmar) { vm.borrar(previo); cerrar() } else confirmar = true
        }) { Text(if (confirmar) "Toca de nuevo para eliminar" else "Eliminar", color = Rojo) }
    }
}

@Composable
fun Movimientos(vm: FinanzasViewModel, ocultar: Boolean) {
    val movs by vm.movimientos.collectAsState()
    val cuentas by vm.cuentas.collectAsState()
    var texto by remember { mutableStateOf("") }
    var filtro by remember { mutableStateOf("Todos") }
    var editar by remember { mutableStateOf<Movimiento?>(null) }
    Pantalla("Movimientos") {
        Campo("Buscar", texto) { texto = it }
        Selector("Mostrar", listOf("Todos", "Gasto", "Ingreso", "Transferencia"), filtro) { filtro = it }
        val lista = movs.filter {
            (filtro == "Todos" || it.tipo == filtro) &&
                "${it.categoria} ${it.descripcion} ${it.fecha}".contains(texto.trim(), true)
        }
        if (lista.isEmpty()) Text("No hay movimientos para mostrar.")
        lista.forEach { m ->
            Fila(m, cuentas.find { it.id == m.cuentaId }?.nombre ?: "", ocultar) { editar = m }
        }
    }
    editar?.let { FormMovimiento(vm, it) { editar = null } }
}

@Composable
fun Cuentas(vm: FinanzasViewModel, ocultar: Boolean) {
    val cuentas by vm.cuentas.collectAsState()
    val movs by vm.movimientos.collectAsState()
    var nueva by remember { mutableStateOf(false) }
    Pantalla("Cuentas") {
        Button({ nueva = true }) { Text("Crear cuenta") }
        cuentas.forEach { c ->
            Tarjeta("${c.nombre} · ${c.tipo}") {
                Text(dinero(saldo(c, movs), ocultar), style = MaterialTheme.typography.headlineSmall)
            }
        }
    }
    if (nueva) {
        var nombre by remember { mutableStateOf("") }
        var tipo by remember { mutableStateOf("Efectivo") }
        var inicial by remember { mutableStateOf("") }
        val libre = nombre.isNotBlank() && cuentas.none { it.nombre.equals(nombre.trim(), true) }
        Dialogo("Nueva cuenta", libre, { nueva = false }, {
            vm.guardar(Cuenta(0, nombre.trim(), tipo, inicial.toLongOrNull() ?: 0))
        }) {
            Campo("Nombre", nombre) { nombre = it }
            Selector("Tipo", listOf("Efectivo", "Ahorros", "Corriente", "Nequi", "Daviplata",
                "Billetera digital", "Otra"), tipo) { tipo = it }
            Campo("Saldo inicial", inicial, true) { inicial = it }
        }
    }
}
