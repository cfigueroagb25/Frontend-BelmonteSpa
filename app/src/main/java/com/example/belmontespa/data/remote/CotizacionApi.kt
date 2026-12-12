package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface CotizacionApi {
    @POST("api/cotizaciones") suspend fun cotizar(@Body b: SolicitudDatos): CotizacionDto
    @GET("api/cotizaciones/{id}") suspend fun cotizacion(@Path("id") id: Int): CotizacionDto
}
