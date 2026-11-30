package com.example.taxiseguro.logica

import com.google.gson.annotations.SerializedName
import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

// --- 1. MODELOS DE DATOS ---
data class RoutesRequest(
    val origin: Waypoint,
    val destination: Waypoint,
    val travelMode: String = "DRIVE"
)

data class Waypoint(
    val location: LocationLatLng
)

data class LocationLatLng(
    val latLng: LatLngData
)

data class LatLngData(
    val latitude: Double,
    val longitude: Double
)

data class RoutesResponse(
    @SerializedName("routes") val routes: List<RouteData>?
)

data class RouteData(
    @SerializedName("polyline") val polyline: PolylineData?
)

data class PolylineData(
    @SerializedName("encodedPolyline") val encodedPolyline: String?
)

// --- 2. SERVICIO DE RETROFIT ---
interface RoutesApiService {
    @POST("directions/v2:computeRoutes")
    fun computeRoutes(
        @Header("X-Goog-Api-Key") apiKey: String,
        @Header("X-Goog-FieldMask") fieldMask: String = "routes.polyline.encodedPolyline",
        @Body body: RoutesRequest
    ): Call<RoutesResponse>
}

// --- 3. CLIENTE RETROFIT ---
object RetrofitClient {
    private const val BASE_URL = "https://routes.googleapis.com/"

    val routesApiService: RoutesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RoutesApiService::class.java)
    }
}