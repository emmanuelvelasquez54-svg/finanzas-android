package com.finanzas.personal

import com.finanzas.personal.domain.*
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvTest {
    @Test fun neutralizaFormulas() {
        val m = Movimiento(1, "Gasto", 10, 1, null, "Otros", "=1+1", "2026-12-29")
        assertTrue(csv(listOf(m), emptyList()).endsWith("\"'=1+1\""))
    }
}
