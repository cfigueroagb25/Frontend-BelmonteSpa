package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "cotizaciones_locales")
data class CotizacionEntity(
    @PrimaryKey val id: Int,
    @Embedded(prefix = "traslado_") val traslado: ViajeEntity,
    val monto: Int,
    val expira: Long,
    val tarifaBase: Int,
    val tarifaKm: Int,
    val tarifaPasajero: Int,
    val aceptada: Boolean = false
)
