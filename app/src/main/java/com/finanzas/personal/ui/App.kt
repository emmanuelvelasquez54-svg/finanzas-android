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
    val actividad = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    var aviso by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf(actividad?.intent?.getBooleanExtra("nuevo", false) == true)
    }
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
            composable("Estadísticas") { Estadisticas(vm, ocultar) }
            composable("Más") { Mas(modo, onModo) { Planificacion(vm, ocultar); Obligaciones(vm, ocultar); Avisos(); Categorias(vm); Seguridad(); Copia(vm) } }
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
private fun Vacio(titulo: String, mensaje: String) = Pantalla(titulo) { Tarjeta("Sin datos") { Text(mensaje) } }

@Composable
private fun Mas(modo: String, onModo: (String) -> Unit, plan: @Composable () -> Unit) = Pantalla("Más") {
    plan()
    Tarjeta("Apariencia") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Sistema", "Claro", "Oscuro").forEach {
                FilterChip(selected = modo == it, onClick = { onModo(it) }, label = { Text(it) })
            }
        }
    }
    Tarjeta("Acerca de") { Text("Finanzas 0.13.0 · Gratis, sin publicidad · COP") }
}
