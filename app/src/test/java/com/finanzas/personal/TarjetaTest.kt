package com.finanzas.personal

import com.finanzas.personal.domain.*
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TarjetaTest {
    @Test fun pagarNoDuplicaElGasto() {
        val t = Cuenta(2, "Visa", TARJETA, 0)
        val movs = listOf(
            Movimiento(1, "Gasto", 500, 2, null, "Comida", "", "2026-12-01"),
            Movimiento(2, "Transferencia", 500, 1, 2, "", "", "2026-12-20"))
        assertEquals(0L, saldo(t, movs))
        assertEquals(500L, total("Gasto", movs))
    }

    @Test fun fechas() {
        assertEquals(LocalDate.of(2027, 1, 5), proxima(5, LocalDate.of(2026, 12, 29)))
        assertEquals(LocalDate.of(2027, 2, 28), proxima(31, LocalDate.of(2027, 2, 1)))
    }
}
