package com.finanzas.personal

import androidx.room.withTransaction
import com.finanzas.personal.domain.*
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

suspend fun crearRespaldo(dao: FinanzasDao): String = JSONObject()
    .put("version", 1)
    .put("cuentas", JSONArray(dao.cuentas().first().map {
        JSONObject().put("id", it.id).put("nombre", it.nombre).put("tipo", it.tipo).put("inicial", it.saldoInicial)
            .put("cupo", it.cupo).put("corte", it.corte).put("pago", it.pago) }))
    .put("movimientos", JSONArray(dao.movimientos().first().map {
        JSONObject().put("id", it.id).put("tipo", it.tipo).put("valor", it.valor).put("cuenta", it.cuentaId)
            .put("destino", it.destinoId ?: 0L).put("categoria", it.categoria)
            .put("descripcion", it.descripcion).put("fecha", it.fecha).put("cuotas", it.cuotas) }))
    .put("presupuestos", JSONArray(dao.presupuestos().first().map {
        JSONObject().put("categoria", it.categoria).put("limite", it.limite) }))
    .put("metas", JSONArray(dao.metas().first().map {
        JSONObject().put("id", it.id).put("nombre", it.nombre).put("objetivo", it.objetivo).put("ahorrado", it.ahorrado) }))
    .put("deudas", JSONArray(dao.deudas().first().map {
        JSONObject().put("id", it.id).put("acreedor", it.acreedor).put("monto", it.monto).put("pendiente", it.pendiente) }))
    .put("pagos", JSONArray(dao.pagos().first().map {
        JSONObject().put("id", it.id).put("nombre", it.nombre).put("valor", it.valor).put("fecha", it.fecha).put("mensual", it.mensual) }))
    .put("categorias", JSONArray(dao.categorias().first().map { JSONObject().put("nombre", it.nombre) }))
    .toString()

private fun <T> JSONObject.lista(clave: String, crear: (JSONObject) -> T): List<T> =
    getJSONArray(clave).let { a -> (0 until a.length()).map { crear(a.getJSONObject(it)) } }

suspend fun restaurarRespaldo(db: Base, texto: String) {
    val j = JSONObject(texto)
    require(j.getInt("version") == 1)
    // Se lee todo antes de borrar: un archivo dañado no toca los datos.
    val cuentas = j.lista("cuentas") { Cuenta(it.getLong("id"), it.getString("nombre"), it.getString("tipo"), it.getLong("inicial"),
        it.optLong("cupo"), it.optInt("corte"), it.optInt("pago")) }
    val movs = j.lista("movimientos") {
        Movimiento(it.getLong("id"), it.getString("tipo"), it.getLong("valor"), it.getLong("cuenta"),
            it.getLong("destino").takeIf { d -> d != 0L }, it.getString("categoria"),
            it.getString("descripcion"), it.getString("fecha"), it.optInt("cuotas", 1))
    }
    val presupuestos = j.lista("presupuestos") { Presupuesto(it.getString("categoria"), it.getLong("limite")) }
    val metas = j.lista("metas") { Meta(it.getLong("id"), it.getString("nombre"), it.getLong("objetivo"), it.getLong("ahorrado")) }
    // Las copias anteriores no traen deudas ni pagos.
    val deudas = if (!j.has("deudas")) emptyList() else j.lista("deudas") {
        Deuda(it.getLong("id"), it.getString("acreedor"), it.getLong("monto"), it.getLong("pendiente")) }
    val pagos = if (!j.has("pagos")) emptyList() else j.lista("pagos") {
        Pago(it.getLong("id"), it.getString("nombre"), it.getLong("valor"), it.getString("fecha"), it.getBoolean("mensual")) }
    val propias = if (!j.has("categorias")) emptyList() else j.lista("categorias") { Categoria(it.getString("nombre")) }
    db.withTransaction {
        val dao = db.dao()
        dao.vaciarCuentas(); dao.vaciarMovimientos(); dao.vaciarPresupuestos(); dao.vaciarMetas(); dao.vaciarDeudas(); dao.vaciarPagos(); dao.vaciarCategorias()
        propias.forEach { dao.guardar(it) }
        deudas.forEach { dao.guardar(it) }
        pagos.forEach { dao.guardar(it) }
        cuentas.forEach { dao.guardar(it) }
        movs.forEach { dao.guardar(it) }
        presupuestos.forEach { dao.guardar(it) }
        metas.forEach { dao.guardar(it) }
    }
}
