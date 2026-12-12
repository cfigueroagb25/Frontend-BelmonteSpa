package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "tarifa_local")
data class TarifaEntity(@PrimaryKey val id: Int = 1, val base: Int = 3500, val kilometro: Int = 900, val pasajero: Int = 500)
