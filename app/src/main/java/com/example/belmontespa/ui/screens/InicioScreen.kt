package com.example.belmontespa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.belmontespa.data.model.EstadoViaje
import com.example.belmontespa.data.model.Rol
import com.example.belmontespa.ui.BelmonteViewModel

@Composable
fun InicioScreen(rol: Rol, vm: BelmonteViewModel) {
    Text("Bienvenido a Belmonte SpA", style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary)
    Text("Plataforma académica para la gestión de traslados corporativos.")

    when (rol) {
        Rol.SOLICITANTE -> {
            ServicioCard(
                "Solicitar un traslado",
                "Registra pasajero, fecha, hora, origen, destino y número de vuelo si corresponde."
            ) { vm.irA("nueva") }
            OutlinedButton(onClick = { vm.irA("viajes") }, modifier = Modifier.fillMaxWidth()) {
                Text("Consultar mis solicitudes")
            }
        }
        Rol.ADMINISTRADOR -> {
            Text("Solicitudes pendientes: ${vm.viajes.count { it.estado == EstadoViaje.PENDIENTE }}")
            Text("Viajes asignados: ${vm.viajes.count { it.estado == EstadoViaje.ASIGNADO }}")
            Text("Viajes en curso: ${vm.viajes.count { it.estado == EstadoViaje.EN_CURSO }}")
            Button(onClick = { vm.irA("admin") }, modifier = Modifier.fillMaxWidth()) {
                Text("Consultar y asignar traslados")
            }
        }
        Rol.CONDUCTOR -> {
            Text("Viajes del conductor: ${vm.viajes.count { it.conductorId == vm.conductorActual }}")
            Button(onClick = { vm.irA("conductor") }, modifier = Modifier.fillMaxWidth()) {
                Text("Consultar mis viajes")
            }
        }
    }
    Spacer(Modifier.height(16.dp))
    Text("Para probar el flujo completo: cotiza, reserva, completa el pago en la pasarela de pruebas y asigna el viaje como administrador y actualiza su estado como conductor.")
}

@Composable
private fun ServicioCard(titulo: String, descripcion: String, onClick: () -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(titulo, style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary)
            Text(descripcion)
            Button(onClick = onClick) { Text("Nueva solicitud") }
        }
    }
}
