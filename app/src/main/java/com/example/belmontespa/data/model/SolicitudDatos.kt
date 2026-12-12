package com.example.belmontespa.data.model


data class SolicitudDatos(
    val pasajero: String,
    val fecha: String,             // ISO: AAAA-MM-DD
    val hora: String,              // 24 h: HH:mm
    val origen: Lugar,
    val destino: Lugar,
    val pasajeros: Int,
    val numeroVuelo: String
)
