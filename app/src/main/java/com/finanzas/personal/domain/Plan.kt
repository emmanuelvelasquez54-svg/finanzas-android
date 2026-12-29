package com.finanzas.personal.domain

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Presupuesto(@PrimaryKey val categoria: String, val limite: Long)

@Entity
data class Meta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nombre: String, val objetivo: Long, val ahorrado: Long
)

fun porcentaje(parte: Long, total: Long): Long = if (total <= 0) 0 else parte * 100 / total
