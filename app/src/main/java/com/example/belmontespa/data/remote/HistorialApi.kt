package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface HistorialApi {
    @GET("api/historial/{id}") suspend fun historial(@Path("id") id: Int): List<HistorialEntity>
}
