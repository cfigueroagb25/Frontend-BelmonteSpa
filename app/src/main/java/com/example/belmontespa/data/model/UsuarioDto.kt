package com.example.belmontespa.data.model

import com.example.belmontespa.data.local.*

data class UsuarioDto(val id: String, val nombre: String, val correo: String, val rol: Rol, val token: String?)
