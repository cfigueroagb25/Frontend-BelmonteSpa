package com.example.belmontespa.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.belmontespa.data.model.EstadoViaje
import com.example.belmontespa.data.model.Lugar
import com.example.belmontespa.data.model.SolicitudDatos
import com.example.belmontespa.data.model.Viaje

@Entity(tableName = "viajes_locales")
data class ViajeEntity(
    @PrimaryKey val id: Int,
    val pasajero: String,
    val fecha: String,
    val hora: String,
    val origenNombre: String,
    val origenLat: Double,
    val origenLon: Double,
    val destinoNombre: String,
    val destinoLat: Double,
    val destinoLon: Double,
    val cantidadPasajeros: Int,
    val numeroVuelo: String,
    val estado: String,
    val conductorId: String?,
    val vehiculoId: String?,
    val solicitanteId: String?
) {
    fun aModelo(): Viaje = Viaje(
        id = id,
        datos = SolicitudDatos(
            pasajero = pasajero,
            fecha = fecha,
            hora = hora,
            origen = Lugar(origenNombre, origenLat, origenLon),
            destino = Lugar(destinoNombre, destinoLat, destinoLon),
            pasajeros = cantidadPasajeros,
            numeroVuelo = numeroVuelo
        ),
        estado = EstadoViaje.valueOf(estado),
        conductorId = conductorId,
        vehiculoId = vehiculoId,
        solicitanteId = solicitanteId
    )

    companion object {
        fun desdeModelo(viaje: Viaje): ViajeEntity = ViajeEntity(
            id = viaje.id,
            pasajero = viaje.datos.pasajero,
            fecha = viaje.datos.fecha,
            hora = viaje.datos.hora,
            origenNombre = viaje.datos.origen.nombre,
            origenLat = viaje.datos.origen.lat,
            origenLon = viaje.datos.origen.lon,
            destinoNombre = viaje.datos.destino.nombre,
            destinoLat = viaje.datos.destino.lat,
            destinoLon = viaje.datos.destino.lon,
            cantidadPasajeros = viaje.datos.pasajeros,
            numeroVuelo = viaje.datos.numeroVuelo,
            estado = viaje.estado.name,
            conductorId = viaje.conductorId,
            vehiculoId = viaje.vehiculoId,
            solicitanteId = viaje.solicitanteId
        )
    }
}
