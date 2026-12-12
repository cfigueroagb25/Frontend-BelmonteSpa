package com.example.belmontespa.data.model

import com.example.belmontespa.data.local.*

data class PagoDto(val estado: String, val checkoutPath: String?, val referencia: String?, val comprobante: String?)
