package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.TarifaApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class TarifaRepository(private val api: TarifaApi) {
    suspend fun tarifa(): TarifaEntity = api.tarifa()
    suspend fun tarifa(b: TarifaEntity): TarifaEntity = api.tarifa(b)
}
