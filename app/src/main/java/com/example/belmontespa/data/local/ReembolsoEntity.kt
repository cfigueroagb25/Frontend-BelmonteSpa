package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "reembolsos_locales")
data class ReembolsoEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reservaId: Int,
    val monto: Int,
    val motivo: String,
    val fecha: Long = System.currentTimeMillis()
)
