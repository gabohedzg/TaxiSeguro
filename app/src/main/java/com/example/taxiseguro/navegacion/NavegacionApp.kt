package com.example.taxiseguro.navegacion

import androidx.compose.runtime.Composable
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
                    navController.navigate(destino)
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
                    navController.popBackStack(Rutas.ACCESO, inclusive = false)
                }
            )
        }

        composable(Rutas.CONDUCTOR) {
            PantallaConductor(
                taxiViewModel = taxiViewModel,
                alCerrarSesion = {
                    navController.popBackStack(Rutas.ACCESO, inclusive = false)
                }
            )
        }

        composable(Rutas.ADMIN) {
            PantallaAdmin(
                taxiViewModel = taxiViewModel,
                alCerrarSesion = {
                    navController.popBackStack(Rutas.ACCESO, inclusive = false)
                }
            )
        }
    }
}