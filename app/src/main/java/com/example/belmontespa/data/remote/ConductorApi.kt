package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface ConductorApi {
    @GET("api/conductores") suspend fun conductores(): List<ConductorDto>
    @POST("api/conductores/{id}") suspend fun disponibilidad(@Path("id") id: String, @Body b: DisponibilidadRequest): JsonObject
}
