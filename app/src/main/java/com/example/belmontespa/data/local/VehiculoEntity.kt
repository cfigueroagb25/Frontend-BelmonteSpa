package com.example.belmontespa.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Registro académico local. No representa una transacción bancaria. */
@Entity(tableName = "vehiculos_locales")
data class VehiculoEntity(@PrimaryKey val id: String, val nombre: String, val capacidad: Int, val activo: Boolean)
