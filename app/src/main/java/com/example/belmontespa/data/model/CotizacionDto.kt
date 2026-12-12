package com.example.belmontespa.data.model

import com.example.belmontespa.data.local.*

data class CotizacionDto(val id: Int, val datos: SolicitudDatos, val solicitanteId: String, val monto: Int, val expira: Long, val tarifaBase: Int, val tarifaKm: Int, val tarifaPasajero: Int) {
    fun local() = CotizacionEntity(id, ViajeEntity.desdeModelo(Viaje(id, datos, EstadoViaje.PENDIENTE, solicitanteId=solicitanteId)), monto, expira, tarifaBase, tarifaKm, tarifaPasajero)
}
