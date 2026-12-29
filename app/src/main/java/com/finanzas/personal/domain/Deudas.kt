package com.finanzas.personal.domain

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Deuda(@PrimaryKey(autoGenerate = true) val id: Long = 0, val acreedor: String, val monto: Long, val pendiente: Long)

@Entity
data class Pago(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String, val valor: Long, val fecha: String, val mensual: Boolean
)
