package com.example.taxiseguro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.taxiseguro.navegacion.NavegacionApp
import com.example.taxiseguro.ui.theme.TaxiSeguroTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaxiSeguroTheme {
                NavegacionApp()
            }
        }
    }
}