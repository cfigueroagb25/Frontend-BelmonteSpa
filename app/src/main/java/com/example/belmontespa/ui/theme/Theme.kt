package com.example.belmontespa.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BelmonteColores = lightColorScheme(
    primary = AzulPrincipal,
    onPrimary = Color.White,
    secondary = AzulSecundario,
    onSecondary = Color.White,
    tertiary = Turquesa,
    background = FondoClaro,
    onBackground = TextoOscuro,
    surface = Color.White,
    onSurface = TextoOscuro
)

@Composable
fun BelmonteTheme(content: @Composable () -> Unit) {
    // Colores propios de Belmonte, sin reemplazarlos por colores dinámicos del teléfono.
    MaterialTheme(colorScheme = BelmonteColores, content = content)
}
