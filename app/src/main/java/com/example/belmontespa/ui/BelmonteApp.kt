package com.example.belmontespa.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.belmontespa.data.model.Rol
import com.example.belmontespa.ui.screens.*
import com.example.belmontespa.ui.BelmonteViewModel

/** La sesión autenticada determina el menú; el backend aplica permisos. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BelmonteApp(vm: BelmonteViewModel) {
    val context = LocalContext.current
    val rol = vm.rolActual
    if (rol == null) {
        LoginScreen(vm)
        return
    }

    val menu = when (rol) {
        Rol.SOLICITANTE -> listOf(
            "inicio" to "Inicio",
            "nueva" to "Nueva solicitud",
            "viajes" to "Mis reservas"
        )
        Rol.ADMINISTRADOR -> listOf("inicio" to "Inicio", "admin" to "Solicitudes")
        Rol.CONDUCTOR -> listOf("inicio" to "Inicio", "conductor" to "Mis viajes")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Belmonte SpA") },
                actions = {
                    TextButton(onClick = vm::recargar, enabled = !vm.estaGuardando) { Text("Actualizar", color = MaterialTheme.colorScheme.onPrimary) }
                    TextButton(onClick = { iniciarLecturaQr(context, vm) }) {
                        Text("Leer QR", color = MaterialTheme.colorScheme.onPrimary)
                    }
                    TextButton(onClick = vm::salir) {
                        Text("Salir", color = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            if (rol == Rol.SOLICITANTE && vm.pantalla != "nueva") {
                FloatingActionButton(
                    onClick = { vm.irA("nueva") },
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary
                ) { Text("+", style = MaterialTheme.typography.headlineMedium) }
            }
        },
        bottomBar = {
            NavigationBar {
                menu.forEach { (ruta, nombre) ->
                    NavigationBarItem(
                        selected = vm.pantalla == ruta,
                        onClick = { vm.irA(ruta) },
                        enabled = !vm.estaGuardando,
                        icon = { Text(if (vm.pantalla == ruta) "●" else "○") },
                        label = { Text(nombre) }
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "PERFIL: ${rol.etiqueta}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(vm.mensaje, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground)
            if (vm.estaGuardando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            HorizontalDivider()
            when (vm.pantalla) {
                "nueva" -> if (rol == Rol.SOLICITANTE) NuevaSolicitudScreen(vm) else InicioScreen(rol, vm)
                "viajes" -> if (rol == Rol.SOLICITANTE) ViajesClienteScreen(vm) else InicioScreen(rol, vm)
                "admin" -> if (rol == Rol.ADMINISTRADOR) AdministradorScreen(vm) else InicioScreen(rol, vm)
                "conductor" -> if (rol == Rol.CONDUCTOR) ConductorScreen(vm) else InicioScreen(rol, vm)
                else -> InicioScreen(rol, vm)
            }
        }
    }

    vm.errorOperacion?.let { detalle ->
        AlertDialog(
            onDismissRequest = vm::cerrarErrorOperacion,
            title = { Text("No se pudo completar la operación") },
            text = { Text(detalle) },
            confirmButton = { TextButton(onClick = vm::cerrarErrorOperacion) { Text("Aceptar") } }
        )
    }
    vm.qrContenido?.let { contenido ->
        AlertDialog(
            onDismissRequest = vm::cerrarResultadoQr,
            title = { Text("Resultado de lectura QR") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Contenido leído:")
                    Text(contenido, style = MaterialTheme.typography.bodyMedium)
                    HorizontalDivider()
                    Text(vm.qrDetalle)
                    Text(
                        "Para consultar un viaje autorizado, el QR puede contener BELMONTE:VIAJE:<id>.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = vm::cerrarResultadoQr) { Text("Cerrar") }
            }
        )
    }
}

