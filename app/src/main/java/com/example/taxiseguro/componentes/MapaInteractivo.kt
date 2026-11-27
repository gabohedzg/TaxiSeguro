package com.example.taxiseguro.componentes

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.example.taxiseguro.modelos.Conductor
import com.example.taxiseguro.modelos.LugarMaravatio
import com.example.taxiseguro.ui.theme.AmarilloPrincipal

// Coordenadas reales de Maravatío, Michoacán
private val CENTRO_MARAVATIO = LatLng(19.8928, -100.4421)

@Composable
fun MapaInteractivoTaxi(
    conductores: List<Conductor>,
    destinoSeleccionado: LugarMaravatio?,
    modifier: Modifier = Modifier,
    enViajeActivo: Boolean = false
) {
    val context = LocalContext.current
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(CENTRO_MARAVATIO, 14f)
    }

    // 1. Estado para saber si tenemos permiso de ubicación
    var tienePermisoUbicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // 2. Lanzador para pedir el permiso si no lo tiene
    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { esConcedido ->
        tienePermisoUbicacion = esConcedido
    }

    // 3. Efecto para obtener la ubicación GPS si hay permiso
    LaunchedEffect(tienePermisoUbicacion) {
        if (tienePermisoUbicacion) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    location?.let {
                        val userLatLng = LatLng(it.latitude, it.longitude)
                        cameraPositionState.move(
                            com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(userLatLng, 15f)
                        )
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(
                isMyLocationEnabled = tienePermisoUbicacion,
                mapType = MapType.NORMAL
            ),
            uiSettings = MapUiSettings(
                zoomControlsEnabled = false,
                myLocationButtonEnabled = false
            )
        ) {
            // Dibujar los taxis (Usando posiciones simuladas)
            conductores.filter { it.activo }.forEach { conductor ->
                val taxiPos = LatLng(
                    19.8928 + (conductor.posY * 0.01),
                    -100.4421 + (conductor.posX * 0.01)
                )
                Marker(
                    state = rememberMarkerState(position = taxiPos),
                    title = conductor.nombre,
                    snippet = conductor.modeloAuto
                )
            }

            // Dibujar el destino si hay uno seleccionado
            destinoSeleccionado?.let { destino ->
                val puntoDestino = LatLng(
                    19.8928 + (destino.coordY * 0.01),
                    -100.4421 + (destino.coordX * 0.01)
                )
                Marker(
                    state = rememberMarkerState(position = puntoDestino),
                    title = destino.nombre,
                    snippet = destino.direccion
                )
                Polyline(
                    points = listOf(CENTRO_MARAVATIO, puntoDestino),
                    color = AmarilloPrincipal,
                    width = 10f
                )
            }
        }

        // Botón para pedir el permiso si no está concedido
        if (!tienePermisoUbicacion) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            ) {
                Button(
                    onClick = { lanzadorPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                    colors = ButtonDefaults.buttonColors(containerColor = AmarilloPrincipal)
                ) {
                    Text("Activar mi ubicación", color = Color.Black)
                }
            }
        }
    }
}