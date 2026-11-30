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
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.PolyUtil
import com.google.maps.android.compose.*
import com.example.taxiseguro.logica.*
import com.example.taxiseguro.modelos.Conductor
import com.example.taxiseguro.modelos.LugarMaravatio
import com.example.taxiseguro.ui.theme.AmarilloPrincipal
import kotlinx.coroutines.launch // IMPORTANTE: Importar launch
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.taxiseguro.BuildConfig

private val CENTRO_MARAVATIO = LatLng(19.8928, -100.4421)

@Composable
fun MapaInteractivoTaxi(
    conductores: List<Conductor>,
    destinoSeleccionado: LugarMaravatio?,
    modifier: Modifier = Modifier,
    enViajeActivo: Boolean = false
) {
    val context = LocalContext.current

    // 1. CREAMOS EL COROUTINE SCOPE
    val coroutineScope = rememberCoroutineScope()

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.Builder()
            .target(CENTRO_MARAVATIO)
            .zoom(15f)
            .tilt(45f)
            .build()
    }

    var tienePermisoUbicacion by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { esConcedido -> tienePermisoUbicacion = esConcedido }

    LaunchedEffect(tienePermisoUbicacion) {
        if (tienePermisoUbicacion) {
            val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                    location?.let {
                        val userLatLng = LatLng(it.latitude, it.longitude)
                        // 2. ENVOLVEMOS EL ANIMATE CON COROUTINE SCOPE
                        coroutineScope.launch {
                            cameraPositionState.animate(
                                update = CameraUpdateFactory.newCameraPosition(
                                    CameraPosition.Builder()
                                        .target(userLatLng)
                                        .zoom(16f)
                                        .tilt(45f)
                                        .build()
                                ),
                                durationMs = 1000
                            )
                        }
                    }
                }
            }
        }
    }

    var rutaPuntos by remember { mutableStateOf<List<LatLng>>(emptyList()) }

    LaunchedEffect(destinoSeleccionado) {
        if (destinoSeleccionado != null) {

            val apiKey =BuildConfig.ROUTES_API_KEY

            val request = RoutesRequest(
                origin = Waypoint(location = LocationLatLng(latLng = LatLngData(CENTRO_MARAVATIO.latitude, CENTRO_MARAVATIO.longitude))),
                destination = Waypoint(location = LocationLatLng(latLng = LatLngData(destinoSeleccionado.latitud, destinoSeleccionado.longitud)))
            )

            RetrofitClient.routesApiService.computeRoutes(apiKey, body = request)
                .enqueue(object : Callback<RoutesResponse> {
                    override fun onResponse(call: Call<RoutesResponse>, response: Response<RoutesResponse>) {
                        if (response.isSuccessful) {
                            val encodedPolyline = response.body()?.routes?.firstOrNull()?.polyline?.encodedPolyline
                            if (encodedPolyline != null) {
                                rutaPuntos = PolyUtil.decode(encodedPolyline)

                                // 3. ENVOLVEMOS EL ANIMATE CON COROUTINE SCOPE
                                coroutineScope.launch {
                                    cameraPositionState.animate(
                                        update = CameraUpdateFactory.newCameraPosition(
                                            CameraPosition.Builder()
                                                .target(LatLng(destinoSeleccionado.latitud, destinoSeleccionado.longitud))
                                                .zoom(15f)
                                                .tilt(50f)
                                                .build()
                                        ),
                                        durationMs = 1500
                                    )
                                }
                            }
                        }
                    }
                    override fun onFailure(call: Call<RoutesResponse>, t: Throwable) {
                        // Error
                    }
                })
        } else {
            rutaPuntos = emptyList()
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
                myLocationButtonEnabled = false,
                tiltGesturesEnabled = true
            )
        ) {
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

            destinoSeleccionado?.let { destino ->
                val puntoDestino = LatLng(destino.latitud, destino.longitud)
                Marker(
                    state = rememberMarkerState(position = puntoDestino),
                    title = destino.nombre,
                    snippet = destino.direccion
                )

                if (rutaPuntos.isNotEmpty()) {
                    Polyline(
                        points = rutaPuntos,
                        color = AmarilloPrincipal,
                        width = 12f
                    )
                }
            }
        }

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