package com.example.belmontespa.ui

import android.content.Context
import com.example.belmontespa.ui.BelmonteViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions

/** Abre el lector QR que provee Google Play services y envía el contenido al ViewModel. */
fun iniciarLecturaQr(context: Context, vm: BelmonteViewModel) {
    try {
        val opciones = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()

        GmsBarcodeScanning.getClient(context, opciones)
            .startScan()
            .addOnSuccessListener { barcode ->
                vm.procesarCodigoQr(barcode.rawValue.orEmpty())
            }
            .addOnFailureListener {
                vm.mostrarErrorQr(
                    "No se pudo iniciar el escáner. Revisa que Google Play services esté actualizado y que el módulo de lectura se haya descargado."
                )
            }
    } catch (_: Exception) {
        vm.mostrarErrorQr(
            "Este dispositivo no pudo iniciar el lector QR. Prueba en un teléfono o emulador con Google Play services."
        )
    }
}
