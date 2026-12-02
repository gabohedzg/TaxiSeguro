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
    var comprobandoSesion by remember { mutableStateOf(true) }
    var rutaInicial by remember { mutableStateOf(Rutas.ACCESO) }

    // Comprobamos la sesión ANTES de dibujar el NavHost y definimos startDestination
    LaunchedEffect(Unit) {
        taxiViewModel.verificarSesionActiva { isActive, rol ->
            rutaInicial = if (isActive && rol != null) {
                when (rol) {
                    RolUsuario.PASAJERO -> Rutas.PASAJERO
                    RolUsuario.CONDUCTOR -> Rutas.CONDUCTOR
                    RolUsuario.ADMIN -> Rutas.ADMIN
                }
            } else {
                Rutas.ACCESO
            }
            comprobandoSesion = false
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
        return
    }

    // Ahora sí dibujamos el NavHost directamente en la ruta que corresponde
    NavHost(
        navController = navController,
        startDestination = rutaInicial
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
                    taxiViewModel.cerrarSesion() // <-- AGREGAR ESTA LÍNEA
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
                    taxiViewModel.cerrarSesion() // <-- AGREGAR ESTA LÍNEA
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
                    taxiViewModel.cerrarSesion() // <-- AGREGAR ESTA LÍNEA
                    navController.navigate(Rutas.ACCESO) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}