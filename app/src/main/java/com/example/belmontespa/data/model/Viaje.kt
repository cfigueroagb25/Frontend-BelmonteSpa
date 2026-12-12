package com.example.belmontespa.data.model


data class Viaje(
    val id: Int,
    val datos: SolicitudDatos,
    val estado: EstadoViaje,
    val conductorId: String? = null,
    val vehiculoId: String? = null,
    val solicitanteId: String? = null
)
