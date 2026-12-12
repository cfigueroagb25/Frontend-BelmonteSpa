package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.ViajeApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class ViajeRepository(private val api: ViajeApi) {
    suspend fun viajes(fecha: String? = null): List<Viaje> = api.viajes(fecha)
    suspend fun viaje(id: Int): Viaje = api.viaje(id)
    suspend fun asignar(id: Int, b: AsignacionRequest): Viaje = api.asignar(id, b)
    suspend fun estado(id: Int, b: EstadoRequest): Viaje = api.estado(id, b)
}
