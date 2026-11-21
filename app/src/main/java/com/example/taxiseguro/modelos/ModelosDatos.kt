package com.example.taxiseguro.modelos

import com.example.taxiseguro.pantallas.acceso.RolUsuario

data class CuentaUsuario(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: RolUsuario
)

enum class EstadoViaje {
    SIN_VIAJE,
    SOLICITADO,
    ACEPTADO,
    EN_CAMINO,
    FINALIZADO
}

enum class MetodoPago(val etiqueta: String) {
    TARJETA("Tarjeta •••• 4582"),
    TRANSFERENCIA("Transferencia SPEI"),
    EFECTIVO("Efectivo")
}

data class LugarMaravatio(
    val nombre: String,
    val direccion: String,
    val distanciaKm: Double,
    val coordX: Float,
    val coordY: Float
)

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
    val posY: Float = 0.5f
)

data class Viaje(
    val id: String,
    val correoPasajero: String,
    val origen: String,
    val destino: String,
    val categoriaTaxi: String,
    val distanciaKm: Double,
    val montoTotal: Double,
    val comisionApp: Double,
    val gananciaConductor: Double,
    val metodoPago: MetodoPago,
    val pagoProcesado: Boolean = false,
    val pinSeguridad: String = "2748",
    val conductorAsignado: Conductor? = null,
    val estado: EstadoViaje = EstadoViaje.SOLICITADO,
    val calificacionAlConductor: Int? = null,
    val calificacionAlPasajero: Int? = null
)

data class TarjetaGuardada(
    val id: String,
    val titular: String,
    val ultimosCuatro: String,
    val vencimiento: String,
    val tipo: String = "Visa",
    val esPredeterminada: Boolean = false
)

data class ReporteProblema(
    val folio: String,
    val correoPasajero: String,
    val motivo: String,
    val conductorInvolucrado: String,
    val descripcion: String,
    val atendidoPorAdmin: Boolean = false
)