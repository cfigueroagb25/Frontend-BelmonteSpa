package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.HistorialApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class HistorialRepository(private val api: HistorialApi) {
    suspend fun historial(id: Int): List<HistorialEntity> = api.historial(id)
}
