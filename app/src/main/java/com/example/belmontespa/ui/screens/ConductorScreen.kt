package com.example.belmontespa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.belmontespa.data.model.EstadoViaje
import com.example.belmontespa.ui.abrirMapa
import com.example.belmontespa.ui.components.TarjetaViaje
import com.example.belmontespa.ui.BelmonteViewModel
import java.time.LocalDate

@Composable
fun ConductorScreen(vm: BelmonteViewModel) {
    var soloHoy by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Text("Mis viajes asignados", style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary)
    Text("Conductor autenticado: ${vm.conductores.firstOrNull { it.id == vm.conductorActual }?.nombre ?: vm.conductorActual}")
    FilterChip(selected = soloHoy, onClick = { soloHoy = !soloHoy },
        label = { Text("Solo viajes de hoy") })
    val misViajes = vm.viajes.filter {
        it.conductorId == vm.conductorActual &&
        (!soloHoy || it.datos.fecha == LocalDate.now().toString())
    }
    if (misViajes.isEmpty()) Text("No tienes viajes asignados con este filtro.")
    misViajes.forEach { viaje ->
        TarjetaViaje(viaje) {
            Text("NAVEGACIÓN EXTERNA (datos ficticios)", style = MaterialTheme.typography.labelMedium)
            OutlinedButton(onClick = { abrirMapa(context, viaje.datos.origen, false) },
                modifier = Modifier.fillMaxWidth()) { Text("Google Maps · Origen") }
            OutlinedButton(onClick = { abrirMapa(context, viaje.datos.destino, false) },
                modifier = Modifier.fillMaxWidth()) { Text("Google Maps · Destino") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { abrirMapa(context, viaje.datos.origen, true) }) { Text("Waze · Origen") }
                TextButton(onClick = { abrirMapa(context, viaje.datos.destino, true) }) { Text("Waze · Destino") }
            }
            when (viaje.estado) {
                EstadoViaje.ASIGNADO -> if (vm.reservas.any { it.reservaId == viaje.id && it.motivoCancelacion.isNotBlank() }) {
                    Text("Cancelación solicitada. Contacta a administración.")
                } else Button(onClick = { vm.iniciar(viaje.id) },
                    modifier = Modifier.fillMaxWidth()) { Text("Iniciar viaje → EN_CURSO") }
                EstadoViaje.EN_CURSO -> Button(onClick = { vm.finalizar(viaje.id) },
                    modifier = Modifier.fillMaxWidth()) { Text("Finalizar viaje → FINALIZADO") }
                EstadoViaje.FINALIZADO -> Text("✓ Este viaje ya fue finalizado")
                EstadoViaje.PENDIENTE -> Text("Pendiente de asignación del administrador")
            }
        }
    }
    Spacer(Modifier.height(72.dp))
}
