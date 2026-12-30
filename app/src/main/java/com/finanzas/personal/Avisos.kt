package com.finanzas.personal

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.work.*
import com.finanzas.personal.domain.*
import java.time.LocalDate
import java.time.ZoneId
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.first

class AvisoWorker(c: Context, p: WorkerParameters) : CoroutineWorker(c, p) {
    override suspend fun doWork(): Result {
        val dao = abrirBase(applicationContext).dao()
        val hoy = LocalDate.now(ZoneId.of("America/Bogota"))
        val limite = hoy.plusDays(2)
        val movs = dao.movimientos().first()
        val lineas = dao.pagos().first().filter { it.fecha <= limite.toString() }.map { "${it.nombre}: ${it.fecha}" } +
            dao.cuentas().first().filter { it.tipo == TARJETA && saldo(it, movs) < 0 && !proxima(it.pago, hoy).isAfter(limite) }
                .map { "Tarjeta ${it.nombre}: ${proxima(it.pago, hoy)}" }
        if (lineas.isNotEmpty()) {
            val gestor = applicationContext.getSystemService(NotificationManager::class.java)
            gestor.createNotificationChannel(NotificationChannel("pagos", "Pagos próximos", NotificationManager.IMPORTANCE_DEFAULT))
            gestor.notify(1, Notification.Builder(applicationContext, "pagos")
                .setSmallIcon(R.drawable.ic_aviso).setContentTitle("Pagos por atender")
                .setContentText(lineas.first()).setStyle(Notification.BigTextStyle().bigText(lineas.joinToString("\n")))
                .setVisibility(Notification.VISIBILITY_PRIVATE).setAutoCancel(true).build())
        }
        return Result.success()
    }
}

fun programarAvisos(c: Context, activos: Boolean) {
    val w = WorkManager.getInstance(c)
    if (!activos) { w.cancelUniqueWork("avisos"); return }
    w.enqueueUniquePeriodicWork("avisos", ExistingPeriodicWorkPolicy.UPDATE,
        PeriodicWorkRequestBuilder<AvisoWorker>(1, TimeUnit.DAYS).build())
}
