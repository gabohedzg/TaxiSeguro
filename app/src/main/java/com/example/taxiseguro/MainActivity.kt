package com.example.taxiseguro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.logica.ThemeMode
import com.example.taxiseguro.navegacion.NavegacionApp
import com.example.taxiseguro.ui.theme.TaxiSeguroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // 1. Instanciamos el ViewModel aquí
            val taxiViewModel: TaxiViewModel = viewModel()

            // 2. Leemos la opción que el usuario eligió en la pantalla de Cuenta
            val esOscuro = when (taxiViewModel.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme() // Sigue al celular
                ThemeMode.LIGHT -> false                  // Forzar claro
                ThemeMode.DARK -> true                    // Forzar oscuro
            }

            // 3. Le pasamos el resultado a nuestro Tema
            TaxiSeguroTheme(darkTheme = esOscuro) {
                // 4. Llamamos a tu navegación principal
                // (Asegúrate de que el nombre de tu función sea NavegacionApp o el que uses)
                NavegacionApp(taxiViewModel = taxiViewModel)
            }
        }
    }
}