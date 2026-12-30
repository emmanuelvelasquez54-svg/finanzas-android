package com.finanzas.personal

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.finanzas.personal.domain.*
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first

/** Base de los widgets de resumen: título, cifra y detalle. */
abstract class ResumenWidget(private val titulo: String) : AppWidgetProvider() {
    abstract suspend fun datos(dao: FinanzasDao): Pair<String, String>

    override fun onUpdate(c: Context, gestor: AppWidgetManager, ids: IntArray) {
        val espera = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val (cifra, detalle) = datos(abrirBase(c).dao())
                val ajustes = c.getSharedPreferences("ajustes", Context.MODE_PRIVATE)
                val oculto = ajustes.getBoolean("ocultar", false) || ajustes.contains("pin")
                val v = RemoteViews(c.packageName, R.layout.widget)
                v.setTextViewText(R.id.titulo, titulo)
                v.setTextViewText(R.id.saldo, if (oculto) "••••••" else cifra)
                v.setTextViewText(R.id.pago, detalle)
                v.setViewVisibility(R.id.nuevo, View.GONE)
                v.setOnClickPendingIntent(R.id.raiz, PendingIntent.getActivity(c, 2,
                    Intent(c, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
                gestor.updateAppWidget(ids, v)
            } finally { espera.finish() }
        }
    }
}

class PresupuestoWidget : ResumenWidget("Presupuesto restante") {
    override suspend fun datos(dao: FinanzasDao): Pair<String, String> {
        val presupuestos = dao.presupuestos().first()
        if (presupuestos.isEmpty()) return "—" to "Sin presupuestos"
        val mes = LocalDate.now(ZoneId.of("America/Bogota")).toString().take(7)
        val categorias = presupuestos.map { it.categoria }.toSet()
        val gastado = total("Gasto", dao.movimientos().first().filter { it.fecha.startsWith(mes) && it.categoria in categorias })
        val limite = presupuestos.sumOf { it.limite }
        return formatoCop(limite - gastado) to "${porcentaje(gastado, limite)}% usado este mes"
    }
}

class AhorroWidget : ResumenWidget("Ahorro en metas") {
    override suspend fun datos(dao: FinanzasDao): Pair<String, String> {
        val metas = dao.metas().first()
        if (metas.isEmpty()) return "—" to "Sin metas"
        val ahorrado = metas.sumOf { it.ahorrado }
        return formatoCop(ahorrado) to "${porcentaje(ahorrado, metas.sumOf { it.objetivo })}% del objetivo"
    }
}
