package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.CotizacionApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class CotizacionRepository(private val api: CotizacionApi) {
    suspend fun cotizar(b: SolicitudDatos): CotizacionDto = api.cotizar(b)
    suspend fun cotizacion(id: Int): CotizacionDto = api.cotizacion(id)
}
