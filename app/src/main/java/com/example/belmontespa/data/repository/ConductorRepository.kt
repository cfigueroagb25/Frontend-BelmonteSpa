package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.ConductorApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class ConductorRepository(private val api: ConductorApi) {
    suspend fun conductores(): List<ConductorDto> = api.conductores()
    suspend fun disponibilidad(id: String, b: DisponibilidadRequest): JsonObject = api.disponibilidad(id, b)
}
