package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.ReservaApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class ReservaRepository(private val api: ReservaApi) {
    suspend fun reservar(b: ReservaRequest): ReservaDto = api.reservar(b)
    suspend fun reservas(): List<ReservaDto> = api.reservas()
}
