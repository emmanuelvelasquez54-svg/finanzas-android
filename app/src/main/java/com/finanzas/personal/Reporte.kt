package com.finanzas.personal

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.finanzas.personal.domain.*
import java.io.OutputStream

fun informePdf(salida: OutputStream, mes: String, movs: List<Movimiento>) {
    val delMes = movs.filter { it.fecha.startsWith(mes) }
    val ingresos = total("Ingreso", delMes)
    val gastos = total("Gasto", delMes)
    val lineas = listOf("Ingresos: ${formatoCop(ingresos)}", "Gastos: ${formatoCop(gastos)}",
        "Balance: ${formatoCop(ingresos - gastos)}", "", "Movimientos") +
        delMes.map { "${it.fecha}  ${it.tipo}  ${formatoCop(it.valor)}  ${it.descripcion.ifBlank { it.categoria }}".take(85) }
    val doc = PdfDocument()
    val lapiz = Paint().apply { textSize = 11f; isAntiAlias = true }
    val titulo = Paint(lapiz).apply { textSize = 18f; isFakeBoldText = true; color = 0xFF6C45E0.toInt() }
    lineas.chunked(40).forEachIndexed { i, grupo ->
        val pagina = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, i + 1).create())
        pagina.canvas.drawText("Finanzas · Informe $mes", 40f, 50f, titulo)
        grupo.forEachIndexed { n, t -> pagina.canvas.drawText(t, 40f, 90f + n * 18f, lapiz) }
        doc.finishPage(pagina)
    }
    try { doc.writeTo(salida) } finally { doc.close() }
}
