package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "intentos_pago_locales")
data class IntentoPagoEntity(
    @PrimaryKey val referencia: String,
    val reservaId: Int,
    val monto: Int,
    val resultado: String,
    val fecha: Long = System.currentTimeMillis()
)
