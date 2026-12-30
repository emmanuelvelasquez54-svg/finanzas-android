package com.finanzas.personal.ui

import android.content.Context
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.os.SystemClock
import android.util.Base64
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/** Vive en memoria: si Android cierra el proceso, vuelve a pedir el PIN. */
object Sesion {
    var abierta by mutableStateOf(false)
    var salida = 0L
}

fun Context.ajustes() = getSharedPreferences("ajustes", Context.MODE_PRIVATE)

private fun resumen(pin: String, sal: ByteArray): String = Base64.encodeToString(
    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        .generateSecret(PBEKeySpec(pin.toCharArray(), sal, 60_000, 256)).encoded, Base64.NO_WRAP)

private fun correcto(c: Context, pin: String): Boolean {
    val (sal, hash) = (c.ajustes().getString("pin", null) ?: return false).split(":")
    return resumen(pin, Base64.decode(sal, Base64.NO_WRAP)) == hash
}

@Composable
private fun CampoPin(titulo: String, valor: String, onValor: (String) -> Unit) = OutlinedTextField(
    valor, { onValor(it.filter(Char::isDigit).take(6)) }, label = { Text(titulo) }, singleLine = true,
    visualTransformation = PasswordVisualTransformation(),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))

@Composable
private fun PantallaPin() {
    val c = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    fun huella() {
        if (Build.VERSION.SDK_INT < 28) return
        BiometricPrompt.Builder(c).setTitle("Desbloquear Finanzas")
            .setNegativeButton("Usar PIN", c.mainExecutor) { _, _ -> }.build()
            .authenticate(CancellationSignal(), c.mainExecutor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(r: BiometricPrompt.AuthenticationResult) { Sesion.abierta = true }
            })
    }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.padding(32.dp), Arrangement.spacedBy(12.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
            Text("Finanzas está bloqueada", style = MaterialTheme.typography.titleLarge)
            CampoPin("PIN", pin) { pin = it }
            Button({
                val espera = c.ajustes().getLong("espera", 0) - System.currentTimeMillis()
                if (espera > 0) error = "Espera ${espera / 1000 + 1} segundos"
                else if (correcto(c, pin)) { c.ajustes().edit().remove("fallos").apply(); Sesion.abierta = true }
                else {
                    val fallos = c.ajustes().getInt("fallos", 0) + 1
                    c.ajustes().edit().putInt("fallos", fallos)
                        .putLong("espera", if (fallos >= 5) System.currentTimeMillis() + 30_000 else 0).apply()
                    error = "PIN incorrecto"; pin = ""
                }
            }, enabled = pin.length >= 4) { Text("Entrar") }
            if (Build.VERSION.SDK_INT >= 28) TextButton({ huella() }) { Text("Usar huella") }
            Text(error, color = Rojo)
        }
    }
}

@Composable
fun Candado(contenido: @Composable () -> Unit) {
    val c = LocalContext.current
    val hayPin = c.ajustes().contains("pin")
    var mostrado by remember { mutableStateOf(!hayPin || Sesion.abierta) }
    if (Sesion.abierta) mostrado = true
    if (mostrado) contenido()
    // Tras el primer ingreso se tapa con un diálogo, sin perder lo que estaba abierto.
    if (hayPin && !Sesion.abierta) {
        if (!mostrado) PantallaPin()
        else Dialog({}, DialogProperties(dismissOnBackPress = false, usePlatformDefaultWidth = false)) { PantallaPin() }
    }
}

fun alSalir() { Sesion.salida = SystemClock.elapsedRealtime() }
fun alVolver() {
    if (Sesion.salida > 0 && SystemClock.elapsedRealtime() - Sesion.salida > 60_000) Sesion.abierta = false
}

@Composable
fun Seguridad() {
    val c = LocalContext.current
    var hay by remember { mutableStateOf(c.ajustes().contains("pin")) }
    var abierto by remember { mutableStateOf(false) }
    Tarjeta("Seguridad") {
        Button({ abierto = true }) { Text(if (hay) "Quitar PIN" else "Crear PIN") }
        Text("Con PIN puedes usar tu huella. Si olvidas el PIN no hay recuperación: guarda copias.")
    }
    if (abierto) {
        var a by remember { mutableStateOf("") }
        var b by remember { mutableStateOf("") }
        val valido = if (hay) a.length >= 4 else a.length >= 4 && a == b
        AlertDialog({ abierto = false },
            { TextButton({
                if (!hay) {
                    val sal = ByteArray(16).also { java.security.SecureRandom().nextBytes(it) }
                    Sesion.abierta = true
                    c.ajustes().edit().putString("pin", Base64.encodeToString(sal, Base64.NO_WRAP) + ":" + resumen(a, sal)).apply()
                    hay = true; abierto = false
                } else if (correcto(c, a)) { c.ajustes().edit().remove("pin").apply(); hay = false; abierto = false }
                else a = ""
            }, enabled = valido) { Text("Aceptar") } },
            dismissButton = { TextButton({ abierto = false }) { Text("Cancelar") } },
            title = { Text(if (hay) "Quitar PIN" else "Crear PIN (4 a 6 dígitos)") },
            text = { Column {
                CampoPin(if (hay) "PIN actual" else "Nuevo PIN", a) { a = it }
                if (!hay) CampoPin("Repite el PIN", b) { b = it }
            } })
    }
}
