package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface PagoApi {
    @POST("api/pagos/{id}/iniciar") suspend fun iniciarPago(@Path("id") id: Int): PagoDto
    @POST("api/pagos/{id}/verificar") suspend fun verificarPago(@Path("id") id: Int): PagoDto
    @GET("api/pagos/{id}") suspend fun pago(@Path("id") id: Int): PagoDto
}
