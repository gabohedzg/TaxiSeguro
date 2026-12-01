package com.example.taxiseguro.navegacion

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.pantallas.EcoAppScreen
import com.example.taxiseguro.pantallas.acceso.PantallaAcceso
import com.example.taxiseguro.pantallas.acceso.RolUsuario
import com.example.taxiseguro.pantallas.administrador.PantallaAdmin
import com.example.taxiseguro.pantallas.conductor.PantallaConductor
import com.example.taxiseguro.pantallas.pasajero.PantallaPasajero
import com.example.taxiseguro.ui.theme.AmarilloPrincipal

object Rutas {
    const val ACCESO = "acceso"
    const val PASAJERO = "inicio_pasajero"
    const val CONDUCTOR = "inicio_conductor"
    const val ADMIN = "inicio_admin"
    const val ECO_APP = "eco_app"
}

@Composable
fun NavegacionApp(
    navController: NavHostController = rememberNavController(),
    taxiViewModel: TaxiViewModel = viewModel()
) {
    // Estado para saber si estamos comprobando la sesión inicial
    var comprobandoSesion by remember { mutableStateOf(true) }

    // Este bloque se ejecuta una sola vez al abrir la app
    LaunchedEffect(Unit) {
        taxiViewModel.verificarSesionActiva { isActive, rol ->
            comprobandoSesion = false
            if (isActive && rol != null) {
                val destino = when (rol) {
                    RolUsuario.PASAJERO -> Rutas.PASAJERO
                    RolUsuario.CONDUCTOR -> Rutas.CONDUCTOR
                    RolUsuario.ADMIN -> Rutas.ADMIN
                }
                // Mandamos al usuario a su pantalla y borramos el historial de navegación
                navController.navigate(destino) {
                    popUpTo(Rutas.ACCESO) { inclusive = true }
                }
            }
        }
    }

    // Mientras Firebase responde, mostramos un indicador de carga
    if (comprobandoSesion) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = AmarilloPrincipal)
        }
        return // No dibujamos el NavHost hasta saber el resultado
    }

    // Si no hay sesión activa (o terminó de comprobar), mostramos las pantallas normales
    NavHost(
        navController = navController,
        startDestination = Rutas.ACCESO
    ) {
        composable(Rutas.ACCESO) {
            PantallaAcceso(
                taxiViewModel = taxiViewModel,
                alIniciarSesionExitoso = { rolElegido ->
                    val destino = when (rolElegido) {
                        RolUsuario.PASAJERO -> Rutas.PASAJERO
                        RolUsuario.CONDUCTOR -> Rutas.CONDUCTOR
                        RolUsuario.ADMIN -> Rutas.ADMIN
                    }
                    // IMPORTANTE: popUpTo(...) limpia la pila para que no puedan volver al Login
                    navController.navigate(destino) {
                        popUpTo(Rutas.ACCESO) { inclusive = true }
                    }
                },
                alAbrirEcoApp = {
                    navController.navigate(Rutas.ECO_APP)
                }
            )
        }

        composable(Rutas.ECO_APP) {
            EcoAppScreen(
                navController = navController,
                taxiViewModel = taxiViewModel
            )
        }

        composable(Rutas.PASAJERO) {
            PantallaPasajero(
                taxiViewModel = taxiViewModel,
                alCerrarSesion = {
                    // Al cerrar sesión, volvemos al login y borramos todo el historial
                    navController.navigate(Rutas.ACCESO) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.CONDUCTOR) {
            PantallaConductor(
                taxiViewModel = taxiViewModel,
                alCerrarSesion = {
                    navController.navigate(Rutas.ACCESO) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.ADMIN) {
            PantallaAdmin(
                taxiViewModel = taxiViewModel,
                alCerrarSesion = {
                    navController.navigate(Rutas.ACCESO) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}