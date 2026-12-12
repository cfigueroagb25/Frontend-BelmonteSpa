package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface ReservaApi {
    @POST("api/reservas") suspend fun reservar(@Body b: ReservaRequest): ReservaDto
    @GET("api/reservas") suspend fun reservas(): List<ReservaDto>
}
