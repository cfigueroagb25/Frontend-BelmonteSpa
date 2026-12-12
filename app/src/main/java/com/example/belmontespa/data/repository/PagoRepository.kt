package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.PagoApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class PagoRepository(private val api: PagoApi) {
    suspend fun iniciarPago(id: Int): PagoDto = api.iniciarPago(id)
    suspend fun verificarPago(id: Int): PagoDto = api.verificarPago(id)
    suspend fun pago(id: Int): PagoDto = api.pago(id)
}
