package com.example.belmontespa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.belmontespa.data.model.LugaresEjemplo
import com.example.belmontespa.data.model.SolicitudDatos
import com.example.belmontespa.ui.BelmonteViewModel
import java.time.LocalDate

@Composable
fun NuevaSolicitudScreen(vm: BelmonteViewModel) {
    var pasajero by remember { mutableStateOf("Pasajero de prueba") }
    var fecha by remember { mutableStateOf(LocalDate.now().plusDays(1).toString()) }
    var hora by remember { mutableStateOf("10:30") }
    var origen by remember { mutableStateOf(LugaresEjemplo.todos[0]) }
    var destino by remember { mutableStateOf(LugaresEjemplo.todos[1]) }
    var pasajerosTexto by remember { mutableStateOf("2") }
    var vuelo by remember { mutableStateOf("") }

    Text("Nueva solicitud de traslado", style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary)
    Text("Completa los datos para cotizar. El viaje solo se genera después de verificar el pago en el backend.")

    OutlinedTextField(
        value = pasajero,
        onValueChange = { pasajero = it },
        label = { Text("Nombre del pasajero") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    OutlinedTextField(
        value = fecha,
        onValueChange = { fecha = it },
        label = { Text("Fecha (AAAA-MM-DD)") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    OutlinedTextField(
        value = hora,
        onValueChange = { hora = it },
        label = { Text("Hora (HH:mm)") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    SelectorLugar("Origen (coordenadas de prueba)", origen, LugaresEjemplo.todos) { origen = it }
    SelectorLugar("Destino (coordenadas de prueba)", destino, LugaresEjemplo.todos) { destino = it }
    OutlinedTextField(
        value = pasajerosTexto,
        onValueChange = { pasajerosTexto = it.filter { caracter -> caracter.isDigit() }.take(2) },
        label = { Text("Cantidad de pasajeros (1 a 12)") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
    OutlinedTextField(
        value = vuelo,
        onValueChange = { vuelo = it },
        label = { Text("Número de vuelo (opcional)") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )

    vm.cotizacion?.let { oferta ->
        AlertDialog(onDismissRequest = { if (!vm.estaGuardando) vm.descartarCotizacion() },
            title = { Text("Cotización de prueba") },
            text = { Text("Total: ${oferta.monto} CLP. Vence: ${java.time.Instant.ofEpochMilli(oferta.expira).atZone(java.time.ZoneId.of("America/Santiago")).toLocalDateTime()}. Sin cobros reales.") },
            confirmButton = { TextButton(onClick = vm::aceptarCotizacion, enabled = !vm.estaGuardando) { Text("Aceptar y reservar") } },
            dismissButton = { TextButton(onClick = vm::descartarCotizacion, enabled = !vm.estaGuardando) { Text("Volver") } })
    }
    Button(
        onClick = {
            vm.crearSolicitud(
                SolicitudDatos(
                    pasajero = pasajero.trim(),
                    fecha = fecha.trim(),
                    hora = hora.trim(),
                    origen = origen,
                    destino = destino,
                    pasajeros = pasajerosTexto.toIntOrNull() ?: 0,
                    numeroVuelo = vuelo.trim()
                )
            )
        },
        modifier = Modifier.fillMaxWidth(),
        enabled = !vm.estaGuardando
    ) {
        Text(if (vm.estaGuardando) "Guardando solicitud…" else "Cotizar traslado")
    }
    Text(
        "Los nombres y coordenadas precargados son ficticios y se usan solo para la evaluación.",
        style = MaterialTheme.typography.bodySmall
    )
    Spacer(Modifier.height(72.dp))
}
