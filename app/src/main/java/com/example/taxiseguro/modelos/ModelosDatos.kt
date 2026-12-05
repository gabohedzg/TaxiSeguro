package com.example.taxiseguro.modelos

import com.example.taxiseguro.pantallas.acceso.RolUsuario

data class CuentaUsuario(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: RolUsuario,
    val telefono: String = "4471234567"
)

data class LugarMaravatio(
    val nombre: String,
    val direccion: String,
    val latitud: Double = 19.8925,
    val longitud: Double = -100.4428,
    val distanciaKm: Double = 0.0,
    val coordX: Float = 0.5f,
    val coordY: Float = 0.5f
)

val lugaresDisponibles = listOf(
    LugarMaravatio("Jardín Juárez (Centro)", "Calle Madero s/n, Centro", 19.8925, -100.4428, 2.4, 0.48f, 0.42f),
    LugarMaravatio("Parque Melchor Ocampo", "Av. Leona Vicario, Maravatío", 19.8950, -100.4400, 3.5, 0.68f, 0.28f),
    LugarMaravatio("Central de Autobuses", "Blvd. Lázaro Cárdenas 120", 19.8850, -100.4500, 4.2, 0.28f, 0.65f),
    LugarMaravatio("Hospital General Maravatío", "Carr. Maravatío - Morelia", 19.9000, -100.4350, 5.8, 0.75f, 0.70f),
    LugarMaravatio("Colonia San José", "Av. Principal Col. San José", 19.8880, -100.4450, 3.1, 0.35f, 0.32f)
)

enum class EstadoViaje {
    SIN_VIAJE, SOLICITADO, ACEPTADO, EN_CAMINO, FINALIZADO
}

enum class MetodoPago(val etiqueta: String) {
    TARJETA("Tarjeta •••• 4582"),
    TRANSFERENCIA("Transferencia SPEI"),
    EFECTIVO("Efectivo")
}

data class Conductor(
    val id: String,
    val nombre: String,
    val modeloAuto: String,
    val placas: String,
    val telefono: String,
    val calificacion: Double,
    val viajesCompletados: Int,
    val activo: Boolean = true,
    val observacionesAdmin: String = "Documentación en regla",
    val posX: Float = 0.5f,
    val posY: Float = 0.5f,
    val coautores: List<String> = emptyList()
)

// MODELO ADAPTADO PARA FIREBASE EN TIEMPO REAL
data class Viaje(
    val id: String = "",
    val pasajeroId: String = "",
    val correoPasajero: String = "",
    val origen: String = "",
    val destino: String = "",
    val categoriaTaxi: String = "",
    val distanciaKm: Double = 0.0,
    val montoTotal: Double = 0.0,
    val comisionApp: Double = 0.0,
    val gananciaConductor: Double = 0.0,
    val metodoPago: MetodoPago = MetodoPago.EFECTIVO,
    val pagoProcesado: Boolean = false,
    val pinSeguridad: String = "2748",
    val conductorId: String = "ninguno",
    val conductorNombre: String = "ninguno",
    val estado: EstadoViaje = EstadoViaje.SOLICITADO,
    val calificacionAlConductor: Int? = null,
    val calificacionAlPasajero: Int? = null,
    val alertaSOS: Boolean = false,
    val mensajeRapido: String = ""
)

data class TarjetaGuardada(
    val id: String, val titular: String, val ultimosCuatro: String,
    val vencimiento: String, val tipo: String = "Visa", val esPredeterminada: Boolean = false
)

data class ReporteProblema(
    val folio: String, val correoPasajero: String, val motivo: String,
    val conductorInvolucrado: String, val descripcion: String, val atendidoPorAdmin: Boolean = false
)