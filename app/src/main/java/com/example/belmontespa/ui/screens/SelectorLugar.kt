package com.example.belmontespa.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.belmontespa.data.model.Lugar

@Composable
fun SelectorLugar(etiqueta: String, seleccionado: Lugar, opciones: List<Lugar>, alElegir: (Lugar) -> Unit) {
    var expandido by remember { mutableStateOf(false) }
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        OutlinedButton(onClick = { expandido = true }, modifier = Modifier.fillMaxWidth()) {
            Text(seleccionado.nombre + "  ▾")
        }
        DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
            opciones.forEach { lugar ->
                DropdownMenuItem(text = { Text(lugar.nombre) }, onClick = {
                    alElegir(lugar)
                    expandido = false
                })
            }
        }
    }
}

@Composable
fun SelectorSimple(etiqueta: String, seleccionado: String, opciones: List<Pair<String,String>>,
                   alElegir: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Column {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth()) {
            Text((opciones.firstOrNull { it.first == seleccionado }?.second ?: seleccionado) + "  ▾")
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { (id, nombre) ->
                DropdownMenuItem(text = { Text(nombre) }, onClick = {
                    alElegir(id)
                    abierto = false
                })
            }
        }
    }
}
