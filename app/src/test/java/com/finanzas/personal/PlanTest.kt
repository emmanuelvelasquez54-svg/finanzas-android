package com.finanzas.personal

import com.finanzas.personal.domain.porcentaje
import org.junit.Assert.assertEquals
import org.junit.Test

class PlanTest {
    @Test fun calcula() {
        assertEquals(75L, porcentaje(750, 1000))
        assertEquals(0L, porcentaje(5, 0))
    }
}
