package com.example.belmontespa.data.model

import com.example.belmontespa.data.local.*

data class ReservaDto(val reservaId: Int, val datos: SolicitudDatos, val solicitanteId: String, val monto: Int, val expira: Long, val estado: String, val intento: Int, val resultadoPago: String, val referencia: String, val motivoCancelacion: String, val reembolsado: Int) {
    fun local() = ReservaEntity(reservaId, ViajeEntity.desdeModelo(Viaje(reservaId, datos, EstadoViaje.PENDIENTE, solicitanteId=solicitanteId)), monto, expira, estado, intento, resultadoPago, referencia, motivoCancelacion, reembolsado)
}
