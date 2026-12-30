package com.finanzas.personal

import com.finanzas.personal.domain.*
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class CuotaTest {
    @Test fun sumaExacta() {
        val m = Movimiento(1, "Gasto", 100, 1, null, "Otros", "", "2026-12-15", 3)
        val cuotas = (0L..3L).map { cuotaDelMes(m, YearMonth.of(2026, 12).plusMonths(it)) }
        assertEquals(listOf(33L, 33L, 34L, 0L), cuotas)
    }
}
