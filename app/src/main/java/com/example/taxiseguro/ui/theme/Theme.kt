package com.example.taxiseguro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Paleta Oscura
private val DarkColorScheme = darkColorScheme(
    primary = AmarilloPrincipal,
    background = NegroFondo,
    surface = NegroSuperficie,
    onBackground = Blanco,
    onSurface = Blanco
)

// Paleta Clara
private val LightColorScheme = lightColorScheme(
    primary = AmarilloPrincipal, // El amarillo se mantiene
    background = FondoClaro,
    surface = SuperficieClara,
    onBackground = TextoOscuro,
    onSurface = TextoOscuro
)

@Composable
fun TaxiSeguroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), // Detecta el modo del celular automáticamente
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}