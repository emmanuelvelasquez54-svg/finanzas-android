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
import com.finanzas.personal.domain.formatoCop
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
            composable("Inicio") { Inicio(ocultar, onOcultar) }
            composable("Movimientos") { Vacio("Movimientos", "Aún no hay movimientos.") }
            composable("Cuentas") { Vacio("Cuentas", "Aún no hay cuentas.") }
            composable("Estadísticas") { Vacio("Estadísticas", "Necesitamos movimientos para graficar.") }
            composable("Más") { Mas(modo, onModo) }
        }
    }
    if (aviso) AlertDialog(
        onDismissRequest = { aviso = false },
        confirmButton = { TextButton({ aviso = false }) { Text("Entendido") } },
        title = { Text("Próximamente") },
        text = { Text("El registro de movimientos llega en la Etapa 2.") }
    )
}

@Composable
private fun Pantalla(titulo: String, contenido: @Composable ColumnScope.() -> Unit) =
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        contenido()
        Spacer(Modifier.height(72.dp))
    }

@Composable
private fun Tarjeta(titulo: String, contenido: @Composable ColumnScope.() -> Unit) =
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(titulo, color = MaterialTheme.colorScheme.onSurfaceVariant)
            contenido()
        }
    }

@Composable
private fun Inicio(ocultar: Boolean, onOcultar: () -> Unit) {
    val fecha = remember {
        LocalDate.now(ZoneId.of("America/Bogota"))
            .format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", Locale("es", "CO")))
    }
    fun valor(v: Long) = if (ocultar) "••••••" else formatoCop(v)
    Pantalla("Finanzas") {
        Text("Tu dinero, bajo control · $fecha", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Tarjeta("Saldo total") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(valor(0), Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
                IconButton(onOcultar) {
                    Icon(if (ocultar) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, "Ocultar saldos")
                }
            }
            Text("Disponible ${valor(0)} · Reservado ${valor(0)}")
        }
        Tarjeta("Este mes") {
            Text("Ingresos ${valor(0)}", color = Verde)
            Text("Gastos ${valor(0)}", color = Rojo)
            Text("Balance ${valor(0)}")
        }
        Tarjeta("Presupuestos") { Text("Todavía no has creado presupuestos.") }
        Tarjeta("Últimos movimientos") { Text("Aquí verás tu actividad.") }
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
    Tarjeta("Acerca de") { Text("Finanzas 0.1.0 · Gratis, sin publicidad · COP") }
}
