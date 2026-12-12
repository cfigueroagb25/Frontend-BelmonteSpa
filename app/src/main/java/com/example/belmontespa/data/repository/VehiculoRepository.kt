package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.VehiculoApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class VehiculoRepository(private val api: VehiculoApi) {
    suspend fun vehiculos(): List<VehiculoEntity> = api.vehiculos()
    suspend fun vehiculo(id: String, b: VehiculoEntity): VehiculoEntity = api.vehiculo(id, b)
}
