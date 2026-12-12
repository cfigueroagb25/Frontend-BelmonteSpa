package com.example.belmontespa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.belmontespa.ui.components.TarjetaViaje
import com.example.belmontespa.ui.BelmonteViewModel

/** Reservas y viajes consultados por API. */
@Composable
fun ViajesClienteScreen(vm: BelmonteViewModel) {
    val misViajes = vm.viajes.filter { it.solicitanteId == vm.usuarioId }
    Text("Mis reservas y pagos", style = MaterialTheme.typography.headlineSmall)
    Text("La información se obtiene desde el servidor.")
    vm.reservas.filter { it.traslado.solicitanteId == vm.usuarioId }.forEach { r ->
        var motivo by remember(r.reservaId) { mutableStateOf("") }
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reserva #${r.reservaId} · ${r.estado}", style = MaterialTheme.typography.titleMedium)
                Text("${r.traslado.origenNombre} → ${r.traslado.destinoNombre}")
                Text("Total: ${r.monto} CLP · ${r.resultadoPago}")
                Text("Vencimiento: " + java.time.Instant.ofEpochMilli(r.expira).atZone(java.time.ZoneId.systemDefault()).toLocalDateTime().toString())
                if (r.reembolsado > 0) Text("Reembolso de prueba acumulado: ${r.reembolsado} CLP")
                if (r.referencia.isNotBlank()) Text("Referencia: ${r.referencia}")
                if (r.estado == "CONFIRMADA") Text("Comprobante operativo de prueba: ${r.referencia} (sin validez tributaria)")
                if (r.estado == "PENDIENTE_PAGO") {
                    Text("Pasarela externa de pruebas: sin cobros reales.")
                    Button(onClick = { vm.abrirPago(r.reservaId) }, enabled = !vm.estaGuardando) { Text("Ir a pagar") }
                    OutlinedButton(onClick = { vm.verificarPago(r.reservaId) }, enabled = !vm.estaGuardando) { Text("Verificar pago") }
                }
                if (r.motivoCancelacion.isNotBlank()) Text("Cancelación solicitada: ${r.motivoCancelacion}")
                else if (r.estado in listOf("PENDIENTE_PAGO", "CONFIRMADA")) {
                    OutlinedTextField(motivo, { motivo = it }, label = { Text("Motivo de cancelación") })
                    OutlinedButton(onClick = { vm.solicitarCancelacion(r.reservaId, motivo) }, enabled = motivo.isNotBlank() && !vm.estaGuardando) { Text("Solicitar cancelación") }
                }
            }
        }
    }
    Text("Viajes operativos", style = MaterialTheme.typography.titleLarge)
    if (misViajes.isEmpty()) {
        Text("Todavía no tienes viajes con pago aprobado.")
    } else {
        misViajes.forEach { viaje -> TarjetaViaje(viaje) }
    }
    Spacer(Modifier.height(72.dp))
}
