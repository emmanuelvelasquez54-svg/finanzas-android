package com.finanzas.personal.domain

import java.time.LocalDate

const val TARJETA = "Tarjeta de crédito"

/** Próxima fecha para un día del mes; si el mes es corto usa su último día. */
fun proxima(dia: Int, hoy: LocalDate): LocalDate {
    fun en(m: LocalDate) = m.withDayOfMonth(dia.coerceIn(1, m.lengthOfMonth()))
    val d = en(hoy)
    return if (d.isBefore(hoy)) en(hoy.plusMonths(1)) else d
}
