package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface CancelacionApi {
    @POST("api/cancelaciones/{id}") suspend fun cancelar(@Path("id") id: Int, @Body b: CancelacionRequest): JsonObject
    @POST("api/cancelaciones/{id}/reembolsar") suspend fun reembolsar(@Path("id") id: Int, @Body b: ReembolsoRequest): JsonObject
}
