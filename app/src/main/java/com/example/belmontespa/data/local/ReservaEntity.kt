package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "reservas_locales")
data class ReservaEntity(
    @PrimaryKey val reservaId: Int,
    @Embedded(prefix = "traslado_") val traslado: ViajeEntity,
    val monto: Int,
    val expira: Long,
    val estado: String = "PENDIENTE_PAGO",
    val intento: Int = 0,
    val resultadoPago: String = "SIN_PAGO",
    val referencia: String = "",
    val motivoCancelacion: String = "",
    val reembolsado: Int = 0
)
