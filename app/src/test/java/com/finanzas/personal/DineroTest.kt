package com.finanzas.personal

import com.finanzas.personal.domain.formatoCop
import org.junit.Assert.assertEquals
import org.junit.Test

class DineroTest {
    @Test fun formatea() {
        assertEquals("$1.500.000", formatoCop(1_500_000))
        assertEquals("-$2.000", formatoCop(-2_000))
        assertEquals("$0", formatoCop(0))
    }
}
