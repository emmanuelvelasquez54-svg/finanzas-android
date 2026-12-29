package com.finanzas.personal.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finanzas.personal.FinanzasViewModel
import com.finanzas.personal.domain.*
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val destinos = listOf(
    "Inicio" to Icons.Filled.Home, "Movimientos" to Icons.Filled.SwapVert,
    "Cuentas" to Icons.Filled.AccountBalanceWallet,
    "Estadísticas" to Icons.Filled.BarChart, "Más" to Icons.Filled.Menu
)

@Composable
fun App(modo: String, onModo: (String) -> Unit, ocultar: Boolean, onOcultar: () -> Unit) {
    val vm: FinanzasViewModel = viewModel()
    val nav = rememberNavController()
    val actual = nav.currentBackStackEntryAsState().value?.destination?.route ?: "Inicio"
    var aviso by remember { mutableStateOf(false) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                destinos.forEach { (nombre, icono) ->
                    NavigationBarItem(
                        selected = actual == nombre,
                        onClick = {
                            nav.navigate(nombre) {
                                popUpTo("Inicio") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(icono, null) },
                        label = { Text(nombre, maxLines = 1, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { aviso = true }) { Icon(Icons.Filled.Add, "Nuevo movimiento") }
        },
        floatingActionButtonPosition = FabPosition.Center
    ) { margen ->
        NavHost(nav, "Inicio", Modifier.padding(margen)) {
            composable("Inicio") { Inicio(vm, ocultar, onOcultar) }
            composable("Movimientos") { Movimientos(vm, ocultar) }
            composable("Cuentas") { Cuentas(vm, ocultar) }
            composable("Estadísticas") { Vacio("Estadísticas", "Los gráficos llegan en la Etapa 4.") }
            composable("Más") { Mas(modo, onModo) }
        }
    }
    if (aviso) FormMovimiento(vm, null) { aviso = false }
}

@Composable
fun Pantalla(titulo: String, contenido: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        contenido()
        Spacer(Modifier.height(72.dp))
    }

@Composable
fun Tarjeta(titulo: String, contenido: @Composable ColumnScope.() -> Unit) =
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(titulo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            contenido()
        }
    }

@Composable
private fun Inicio(vm: FinanzasViewModel, ocultar: Boolean, onOcultar: () -> Unit) {
    val cuentas by vm.cuentas.collectAsState()
    val movs by vm.movimientos.collectAsState()
    val disponible = cuentas.sumOf { saldo(it, movs) }
    val mes = movs.filter { it.fecha.startsWith(hoy().toString().take(7)) }
    val ingresos = total("Ingreso", mes)
    val gastos = total("Gasto", mes)
    val fecha = remember {
        LocalDate.now(ZoneId.of("America/Bogota"))
            .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "CO")))
    }
    fun valor(v: Long) = if (ocultar) "••••••" else formatoCop(v)
    Pantalla("Finanzas") {
        Text("Tu dinero, bajo control · $fecha", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Tarjeta("Saldo total") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(valor(disponible), Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
                IconButton(onOcultar) {
                    Icon(if (ocultar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Ocultar saldos")
                }
            }
            Text("Disponible ${valor(disponible)} · Reservado ${valor(0)}")
        }
        Tarjeta("Este mes") {
            Text("Ingresos ${valor(ingresos)}", color = Verde)
            Text("Gastos ${valor(gastos)}", color = Rojo)
            Text("Balance ${valor(ingresos - gastos)}")
        }
        Tarjeta("Presupuestos") { Text("Todavía no has creado presupuestos.") }
        Tarjeta("Últimos movimientos") { if (movs.isEmpty()) Text("Aquí verás tu actividad.")
            movs.take(5).forEach { Text("${it.fecha} · ${it.categoria} · ${valor(it.valor)}") } }
    }
}

@Composable
private fun Vacio(titulo: String, mensaje: String) = Pantalla(titulo) { Tarjeta("Sin datos") { Text(mensaje) } }

@Composable
private fun Mas(modo: String, onModo: (String) -> Unit) = Pantalla("Más") {
    Tarjeta("Apariencia") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Sistema", "Claro", "Oscuro").forEach {
                FilterChip(selected = modo == it, onClick = { onModo(it) }, label = { Text(it) })
            }
        }
    }
    Tarjeta("Acerca de") { Text("Finanzas 0.2.0 · Gratis, sin publicidad · COP") }
}
