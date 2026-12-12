package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "historial_local")
data class HistorialEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val viajeId: Int,
    val anterior: String?,
    val nuevo: String,
    val autor: String,
    val fecha: Long = System.currentTimeMillis()
)
