package com.example.belmontespa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.belmontespa.data.model.EstadoViaje
import com.example.belmontespa.data.model.Viaje
import com.example.belmontespa.ui.components.TarjetaViaje
import com.example.belmontespa.ui.BelmonteViewModel

@Composable
fun AdministradorScreen(vm: BelmonteViewModel) {
    var filtro by remember { mutableStateOf("") }
    var soloPendientes by remember { mutableStateOf(false) }
    Text("Administración de traslados", style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.primary)
    Text("Consultar, filtrar por fecha, asignar y modificar conductor y vehículo.")
    OutlinedTextField(filtro, { filtro = it }, label = { Text("Filtrar fecha AAAA-MM-DD (vacío = todos)") },
        modifier = Modifier.fillMaxWidth(), singleLine = true)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = soloPendientes, onClick = { soloPendientes = !soloPendientes },
            label = { Text("Solo PENDIENTE") })
    }
    GestionServidor(vm)
    val solicitudesCancelacion = vm.reservas.filter { it.motivoCancelacion.isNotBlank() || it.resultadoPago == "CONCILIACION" }
    if (solicitudesCancelacion.isNotEmpty()) {
        Text("Solicitudes de cancelación", style = MaterialTheme.typography.titleMedium)
        solicitudesCancelacion.forEach { r ->
            Text("Reserva #${r.reservaId}: ${r.motivoCancelacion} · ${r.estado}")
            if (r.estado == "CONFIRMADA" || r.resultadoPago == "CONCILIACION") {
                var monto by remember(r.reservaId) { mutableStateOf("") }
                Text("Saldo de prueba: ${r.monto - r.reembolsado} CLP")
                OutlinedTextField(monto, { monto = it }, label = { Text("Monto de reembolso autorizado (prueba)") })
                Button(onClick = { vm.registrarReembolso(r.reservaId, monto.toIntOrNull() ?: 0) }, enabled = !vm.estaGuardando && (monto.toIntOrNull() ?: 0) > 0) { Text("Registrar devolución de prueba") }
            }
        }
    }
    val resultado = vm.viajes.filter { viaje ->
        (filtro.isBlank() || viaje.datos.fecha == filtro.trim()) &&
        (!soloPendientes || viaje.estado == EstadoViaje.PENDIENTE)
    }
    Text("Resultados: ${resultado.size}")
    if (resultado.isEmpty()) Text("No hay solicitudes con ese filtro.")
    resultado.forEach { viaje ->
        TarjetaViaje(viaje) {
            if (vm.reservas.any { it.reservaId == viaje.id && it.motivoCancelacion.isNotBlank() }) {
                Text("Despacho bloqueado: cancelación solicitada.")
            } else if (viaje.estado in listOf(EstadoViaje.PENDIENTE, EstadoViaje.ASIGNADO)) {
                FormularioAsignacion(viaje, vm)
            } else {
                Text("No se modifica la asignación de un viaje EN_CURSO o FINALIZADO.")
            }
        }
    }
    Spacer(Modifier.height(72.dp))
}

@Composable
private fun FormularioAsignacion(viaje: Viaje, vm: BelmonteViewModel) {
    if (vm.vehiculos.isEmpty() || vm.conductores.isEmpty()) { Text("No hay conductores o vehículos activos."); return }
    var conductor by remember(viaje.id, viaje.conductorId) {
        mutableStateOf(viaje.conductorId ?: vm.conductores.first().id)
    }
    var vehiculo by remember(viaje.id, viaje.vehiculoId) {
        mutableStateOf(viaje.vehiculoId ?: vm.vehiculos.first().id)
    }
    SelectorSimple("Conductor", conductor,
        vm.conductores.map { it.id to it.nombre }) { conductor = it }
    SelectorSimple("Vehículo", vehiculo,
        vm.vehiculos.map { it.id to it.nombre }) { vehiculo = it }
    Button(onClick = { vm.asignar(viaje.id, conductor, vehiculo) },
        modifier = Modifier.fillMaxWidth()) {
        Text(if (viaje.estado == EstadoViaje.PENDIENTE) "Asignar traslado" else "Modificar asignación")
    }
}

@Composable
private fun GestionServidor(vm: BelmonteViewModel) {
    Text("Conductores", style = MaterialTheme.typography.titleMedium)
    vm.listaConductores.forEach { d ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(d.nombre)
            Switch(checked = d.activo, onCheckedChange = { vm.cambiarDisponibilidad(d.id, it) }, enabled = !vm.estaGuardando)
        }
    }
    var mostrar by remember { mutableStateOf(false) }
    OutlinedButton(onClick = { mostrar = !mostrar }) { Text("Vehículos y tarifas de prueba") }
    if (!mostrar) return
    var id by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var capacidad by remember { mutableStateOf("") }
    var activo by remember { mutableStateOf(true) }
    vm.flota.forEach { v ->
        TextButton(onClick = { id = v.id; nombre = v.nombre; capacidad = v.capacidad.toString(); activo = v.activo }) {
            Text("${v.id} · ${v.nombre} · ${v.capacidad} plazas · ${if (v.activo) "Activo" else "Inactivo"}")
        }
    }
    OutlinedTextField(id, { id = it }, label = { Text("Código vehículo") })
    OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") })
    OutlinedTextField(capacidad, { capacidad = it }, label = { Text("Capacidad") })
    Row { Checkbox(activo, { activo = it }); Text("Disponible") }
    Button(onClick = { vm.guardarVehiculo(id.trim(), nombre, capacidad.toIntOrNull() ?: 0, activo) },
        enabled = !vm.estaGuardando && id.isNotBlank() && nombre.isNotBlank() && (capacidad.toIntOrNull() ?: 0) in 1..100) { Text("Guardar vehículo") }
    var base by remember(vm.tarifa) { mutableStateOf(vm.tarifa.base.toString()) }
    var km by remember(vm.tarifa) { mutableStateOf(vm.tarifa.kilometro.toString()) }
    var pasajero by remember(vm.tarifa) { mutableStateOf(vm.tarifa.pasajero.toString()) }
    Text("Tarifa provisional en CLP")
    OutlinedTextField(base, { base = it }, label = { Text("Base") })
    OutlinedTextField(km, { km = it }, label = { Text("Por km en línea recta") })
    OutlinedTextField(pasajero, { pasajero = it }, label = { Text("Por pasajero") })
    Button(onClick = { vm.actualizarTarifa(base.toIntOrNull() ?: 0, km.toIntOrNull() ?: 0, pasajero.toIntOrNull() ?: 0) },
        enabled = !vm.estaGuardando && listOf(base, km, pasajero).all { (it.toIntOrNull() ?: 0) in 1..100000 }) { Text("Guardar tarifa") }
}
