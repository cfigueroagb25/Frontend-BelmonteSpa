package com.example.belmontespa.data.repository

import com.example.belmontespa.data.remote.UsuarioApi
import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject

class UsuarioRepository(private val api: UsuarioApi) {
    suspend fun login(b: LoginDto): UsuarioDto = api.login(b)
    suspend fun registro(b: RegistroDto): UsuarioDto = api.registro(b)
}
