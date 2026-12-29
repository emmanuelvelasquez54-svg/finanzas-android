package com.finanzas.personal.domain

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/** Pesos colombianos en Long: nunca Float ni Double. */
fun formatoCop(valor: Long): String {
    val simbolos = DecimalFormatSymbols(Locale.ROOT).apply { groupingSeparator = '.' }
    val texto = DecimalFormat("#,##0", simbolos).format(valor)
    return if (valor < 0) "-$" + texto.removePrefix("-") else "$$texto"
}
