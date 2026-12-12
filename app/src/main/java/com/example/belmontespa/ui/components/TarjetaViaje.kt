package com.example.belmontespa.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.belmontespa.data.model.Viaje

@Composable
fun TarjetaViaje(viaje: Viaje, acciones: @Composable ColumnScope.() -> Unit = {}) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "Viaje #${viaje.id} · ${viaje.estado.etiqueta}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "${viaje.datos.origen.nombre} → ${viaje.datos.destino.nombre}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text("Fecha: ${viaje.datos.fecha} · Hora: ${viaje.datos.hora}")
            Text("Pasajero: ${viaje.datos.pasajero} · Personas: ${viaje.datos.pasajeros}")
            Text("Origen: ${viaje.datos.origen.lat}, ${viaje.datos.origen.lon}",
                style = MaterialTheme.typography.bodySmall)
            Text("Destino: ${viaje.datos.destino.lat}, ${viaje.datos.destino.lon}",
                style = MaterialTheme.typography.bodySmall)
            if (viaje.datos.numeroVuelo.isNotBlank()) Text("Vuelo: ${viaje.datos.numeroVuelo}")
            Text("Conductor: ${viaje.conductorId ?: "Sin asignar"} · Vehículo: ${viaje.vehiculoId ?: "Sin asignar"}")
            acciones()
        }
    }
}
