package com.example.belmontespa.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.belmontespa.data.model.Lugar

/** Abre Google Maps o Waze mediante Intent. No requiere un SDK de mapas ni GPS continuo. */
fun abrirMapa(context: Context, lugar: Lugar, waze: Boolean) {
    val latLon = "${lugar.lat},${lugar.lon}"
    val paquete = if (waze) "com.waze" else "com.google.android.apps.maps"
    val uriAplicacion = if (waze) {
        "waze://?ll=$latLon&navigate=yes"
    } else {
        "google.navigation:q=$latLon"
    }
    val uriWeb = if (waze) {
        "https://waze.com/ul?ll=$latLon&navigate=yes"
    } else {
        "https://www.google.com/maps/dir/?api=1&destination=$latLon"
    }

    fun intentView(uri: String, packageName: String? = null): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(uri)).apply {
            if (packageName != null) setPackage(packageName)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

    try {
        context.startActivity(intentView(uriAplicacion, paquete))
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(intentView(uriWeb))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No hay una aplicación disponible para abrir la ruta.", Toast.LENGTH_LONG).show()
        }
    }
}
