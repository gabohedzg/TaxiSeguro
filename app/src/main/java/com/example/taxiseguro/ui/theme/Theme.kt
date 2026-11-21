package com.example.taxiseguro.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaOscuro = darkColorScheme(
    primary = AmarilloPrincipal,
    onPrimary = NegroFondo,
    secondary = AmarilloSecundario,
    onSecondary = NegroFondo,
    background = NegroFondo,
    onBackground = Blanco,
    surface = NegroSuperficie,
    onSurface = Blanco,
    outline = GrisBordeOscuro
)

private val EsquemaClaro = lightColorScheme(
    primary = NegroFondo,
    onPrimary = AmarilloPrincipal,
    secondary = AmarilloPrincipal,
    onSecondary = NegroFondo,
    background = GrisClaro,
    onBackground = NegroFondo,
    surface = Blanco,
    onSurface = NegroFondo,
    outline = GrisBordeClaro
)

@Composable
fun TaxiSeguroTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}