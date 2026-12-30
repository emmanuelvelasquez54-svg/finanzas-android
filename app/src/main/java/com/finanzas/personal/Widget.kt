package com.finanzas.personal

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.finanzas.personal.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

class FinanzasWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, gestor: AppWidgetManager, ids: IntArray) {
        val espera = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val dao = abrirBase(c).dao()
                val movs = dao.movimientos().first()
                val neto = dao.cuentas().first().sumOf { saldo(it, movs) }
                val ajustes = c.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
                val oculto = ajustes.getBoolean("ocultar", false) || ajustes.contains("pin")
                val pago = dao.pagos().first().firstOrNull()
                val v = RemoteViews(c.packageName, R.layout.widget)
                v.setTextViewText(R.id.saldo, if (oculto) "••••••" else formatoCop(neto))
                v.setTextViewText(R.id.pago, pago?.let { "Próximo: ${it.nombre} · ${it.fecha}" } ?: "Sin pagos programados")
                fun abrir(codigo: Int, nuevo: Boolean) = PendingIntent.getActivity(c, codigo,
                    Intent(c, MainActivity::class.java).putExtra("nuevo", nuevo)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
                v.setOnClickPendingIntent(R.id.raiz, abrir(0, false))
                v.setOnClickPendingIntent(R.id.nuevo, abrir(1, true))
                gestor.updateAppWidget(ids, v)
            } finally { espera.finish() }
        }
    }
}

fun refrescarWidget(c: Context) {
    listOf(FinanzasWidget::class.java, PresupuestoWidget::class.java, AhorroWidget::class.java).forEach { clase ->
        val ids = AppWidgetManager.getInstance(c).getAppWidgetIds(ComponentName(c, clase))
        if (ids.isNotEmpty()) c.sendBroadcast(Intent(c, clase).setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids))
    }
}
