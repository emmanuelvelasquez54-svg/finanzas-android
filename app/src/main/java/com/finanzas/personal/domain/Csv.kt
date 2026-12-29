package com.finanzas.personal.domain

private fun celda(t: String): String {
    // Evita que Excel ejecute como fórmula un texto escrito por el usuario.
    val seguro = if (t.firstOrNull() in listOf('=', '+', '-', '@')) "'$t" else t
    return "\"" + seguro.replace("\"", "\"\"") + "\""
}

fun csv(movs: List<Movimiento>, cuentas: List<Cuenta>): String {
    fun nombre(id: Long?) = cuentas.find { it.id == id }?.nombre ?: ""
    val filas = movs.joinToString("\r\n") { m ->
        listOf(m.fecha, m.tipo, m.valor.toString(), celda(nombre(m.cuentaId)), celda(nombre(m.destinoId)),
            celda(m.categoria), celda(m.descripcion)).joinToString(";")
    }
    return "\uFEFFFecha;Tipo;Valor;Cuenta;Destino;Categoría;Descripción\r\n$filas"
}
