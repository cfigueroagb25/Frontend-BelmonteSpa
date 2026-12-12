package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface VehiculoApi {
    @GET("api/vehiculos") suspend fun vehiculos(): List<VehiculoEntity>
    @POST("api/vehiculos/{id}") suspend fun vehiculo(@Path("id") id: String, @Body b: VehiculoEntity): VehiculoEntity
}
