package com.finanzas.personal.domain

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Cuenta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String, val tipo: String, val saldoInicial: Long,
    @ColumnInfo(defaultValue = "0") val cupo: Long = 0,
    @ColumnInfo(defaultValue = "0") val corte: Int = 0,
    @ColumnInfo(defaultValue = "0") val pago: Int = 0
)

/** Una transferencia es una sola fila: es atómica y no cuenta como ingreso ni gasto. */
@Entity
data class Movimiento(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tipo: String, val valor: Long, val cuentaId: Long, val destinoId: Long?,
    val categoria: String, val descripcion: String, val fecha: String,
    @ColumnInfo(defaultValue = "1") val cuotas: Int = 1
)

fun saldo(c: Cuenta, movs: List<Movimiento>): Long = c.saldoInicial + movs.sumOf {
    when {
        it.cuentaId == c.id && it.tipo == "Ajuste" -> it.valor
        it.cuentaId == c.id && it.tipo == "Ingreso" -> it.valor
        it.cuentaId == c.id -> -it.valor
        it.destinoId == c.id -> it.valor
        else -> 0L
    }
}

fun total(tipo: String, movs: List<Movimiento>) = movs.filter { it.tipo == tipo }.sumOf { it.valor }
