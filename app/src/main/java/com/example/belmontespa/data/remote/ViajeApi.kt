package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface ViajeApi {
    @GET("api/viajes") suspend fun viajes(@Query("fecha") fecha: String? = null): List<Viaje>
    @GET("api/viajes/{id}") suspend fun viaje(@Path("id") id: Int): Viaje
    @POST("api/viajes/{id}/asignar") suspend fun asignar(@Path("id") id: Int, @Body b: AsignacionRequest): Viaje
    @POST("api/viajes/{id}/estado") suspend fun estado(@Path("id") id: Int, @Body b: EstadoRequest): Viaje
}
