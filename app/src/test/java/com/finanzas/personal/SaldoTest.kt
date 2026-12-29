package com.finanzas.personal

import com.finanzas.personal.domain.*
import org.junit.Assert.assertEquals
import org.junit.Test

class SaldoTest {
    @Test fun transferenciaNoEsGasto() {
        val a = Cuenta(1, "A", "Efectivo", 1000)
        val b = Cuenta(2, "B", "Nequi", 0)
        val movs = listOf(Movimiento(1, "Transferencia", 300, 1, 2, "", "", "2026-12-28"))
        assertEquals(700L, saldo(a, movs))
        assertEquals(300L, saldo(b, movs))
        assertEquals(0L, total("Gasto", movs))
    }
}
