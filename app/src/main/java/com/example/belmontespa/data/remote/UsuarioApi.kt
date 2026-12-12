package com.example.belmontespa.data.remote

import com.example.belmontespa.data.model.*
import com.example.belmontespa.data.local.*
import com.google.gson.JsonObject
import retrofit2.http.*

interface UsuarioApi {
    @POST("api/auth/login") suspend fun login(@Body b: LoginDto): UsuarioDto
    @POST("api/auth/register") suspend fun registro(@Body b: RegistroDto): UsuarioDto
}
