package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.CancelacionApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class CancelacionRepository(private val api: CancelacionApi) {
    suspend fun cancelar(id: Int, b: CancelacionRequest): JsonObject = api.cancelar(id, b)
    suspend fun reembolsar(id: Int, b: ReembolsoRequest): JsonObject = api.reembolsar(id, b)
}
