package com.finanzas.personal.domain

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Entity
data class Categoria(@PrimaryKey val nombre: String)

/** Cuota sin intereses que cae en ese mes; la última absorbe el residuo. */
fun cuotaDelMes(m: Movimiento, mes: YearMonth): Long {
    val k = ChronoUnit.MONTHS.between(YearMonth.parse(m.fecha.take(7)), mes)
    val n = m.cuotas.coerceAtLeast(1)
    if (k < 0 || k >= n) return 0
    return m.valor / n + if (k == n - 1L) m.valor % n else 0
}
