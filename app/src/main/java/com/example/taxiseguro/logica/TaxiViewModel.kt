package com.example.taxiseguro.logica

import android.location.Location
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.taxiseguro.modelos.*
import com.example.taxiseguro.pantallas.acceso.RolUsuario
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlin.math.roundToInt

enum class ThemeMode(val label: String) {
    SYSTEM("Predeterminado del sistema"),
    LIGHT("Modo Claro"),
    DARK("Modo Oscuro")
}

enum class AppLanguage {
    ESPANOL,
    ENGLISH
}

class TaxiViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // --- ESTADO EN TIEMPO REAL ---
    var viajeActual by mutableStateOf<Viaje?>(null)
        private set

    val viajesDisponiblesParaConductor = mutableStateListOf<Viaje>()
    val historialViajes = mutableStateListOf<Viaje>()

    var conductorCalifico by mutableStateOf(false)
        private set

    // Listeners de Firestore
    private var listenerViajeActual: ListenerRegistration? = null
    private var listenerViajesPendientes: ListenerRegistration? = null
    private var listenerHistorial: ListenerRegistration? = null
    private var listenerConductores: ListenerRegistration? = null
    private var listenerReportes: ListenerRegistration? = null

    init {
        escucharHistorialViajes()
        escucharConductores()
        escucharReportes()
    }

    // --- CÁLCULOS GEOGRÁFICOS Y TARIFAS ---
    fun calcularDistanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return (results[0] / 1000.0 * 10).roundToInt() / 10.0
    }

    fun calcularTarifa(distanciaKm: Double, factorCategoria: Double = 1.0): Double {
        val tarifaBase = 35.0
        val costoPorKm = 8.5
        return ((tarifaBase + (distanciaKm * costoPorKm)) * factorCategoria).roundToInt().toDouble()
    }

    // --- IDIOMA Y TEMA ---
    var idiomaActual by mutableStateOf(AppLanguage.ESPANOL)
        private set

    fun cambiarIdioma() {
        idiomaActual = if (idiomaActual == AppLanguage.ESPANOL) AppLanguage.ENGLISH else AppLanguage.ESPANOL
    }

    fun tr(textoEspanol: String): String {
        return if (idiomaActual == AppLanguage.ENGLISH) diccionarioIngles[textoEspanol] ?: textoEspanol else textoEspanol
    }

    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    fun cambiarTema(nuevoModo: ThemeMode) {
        themeMode = nuevoModo
    }

    // --- USUARIOS Y PERFIL ---
    val cuentasRegistradas = mutableStateListOf<CuentaUsuario>()
    var usuarioActual by mutableStateOf<CuentaUsuario?>(null)
        private set

    val usuarioActualCorreo: String
        get() = usuarioActual?.correo ?: auth.currentUser?.email ?: "pasajero@taxiseguro.com"

    var rolActual by mutableStateOf(RolUsuario.PASAJERO)
        private set

    var direccionCasa by mutableStateOf("Av. Leona Vicario #142, Centro")
    var direccionTrabajo by mutableStateOf("Instituto Tecnológico (ITSCH / Oficina)")
    var notificacionesActivas by mutableStateOf(true)

    var saldoTaxiCash by mutableDoubleStateOf(180.0)
    val tarjetasGuardadas = mutableStateListOf<TarjetaGuardada>()
    val listaReportes = mutableStateListOf<ReporteProblema>()

    val lugaresDisponibles = listOf(
        LugarMaravatio("Jardín Juárez (Centro)", "Calle Madero s/n, Centro", 19.8925, -100.4428, 2.4, 0.48f, 0.42f),
        LugarMaravatio("Parque Melchor Ocampo", "Av. Leona Vicario, Maravatío", 19.8950, -100.4400, 3.5, 0.68f, 0.28f),
        LugarMaravatio("Central de Autobuses", "Blvd. Lázaro Cárdenas 120", 19.8850, -100.4500, 4.2, 0.28f, 0.65f),
        LugarMaravatio("Hospital General Maravatío", "Carr. Maravatío - Morelia", 19.9000, -100.4350, 5.8, 0.75f, 0.70f),
        LugarMaravatio("Colonia San José", "Av. Principal Col. San José", 19.8880, -100.4450, 3.1, 0.35f, 0.32f)
    )

    val listaConductores = mutableStateListOf(
        Conductor("C-01", "Carlos Hernández", "Nissan Versa Blanco", "A-432-LBC", "447 102 3344", 4.9, 148, true, "Excelente puntualidad")
    )

    val conductores: List<Conductor> get() = listaConductores

    private fun mapearDocumentoAViaje(doc: DocumentSnapshot): Viaje {
        val estadoStr = doc.getString("estado") ?: "pendiente"
        val estadoEnum = when (estadoStr.lowercase()) {
            "pendiente" -> EstadoViaje.SOLICITADO
            "aceptado" -> EstadoViaje.ACEPTADO
            "en_camino" -> EstadoViaje.EN_CAMINO
            "finalizado" -> EstadoViaje.FINALIZADO
            else -> EstadoViaje.SOLICITADO
        }

        val metodo = when (doc.getString("metodoPago")) {
            "TARJETA" -> MetodoPago.TARJETA
            "TRANSFERENCIA" -> MetodoPago.TRANSFERENCIA
            else -> MetodoPago.EFECTIVO
        }

        return Viaje(
            id = doc.id,
            pasajeroId = doc.getString("pasajeroId") ?: "",
            correoPasajero = doc.getString("correoPasajero") ?: "",
            origen = doc.getString("origen") ?: "",
            destino = doc.getString("destino") ?: "",
            categoriaTaxi = doc.getString("categoriaTaxi") ?: "Taxi Seguro",
            distanciaKm = doc.getDouble("distanciaKm") ?: 0.0,
            montoTotal = doc.getDouble("montoTotal") ?: 0.0,
            comisionApp = doc.getDouble("comisionApp") ?: 0.0,
            gananciaConductor = doc.getDouble("gananciaConductor") ?: 0.0,
            metodoPago = metodo,
            pagoProcesado = doc.getBoolean("pagoProcesado") ?: false,
            pinSeguridad = doc.getString("pinSeguridad") ?: "2748",
            conductorId = doc.getString("conductor") ?: "ninguno",
            conductorNombre = doc.getString("conductorNombre") ?: "Buscando conductor...",
            estado = estadoEnum,
            calificacionAlConductor = doc.getLong("calificacion")?.toInt(),
            calificacionAlPasajero = doc.getLong("calificacionAlPasajero")?.toInt(),
            alertaSOS = doc.getBoolean("alertaSOS") ?: false,
            mensajeRapido = doc.getString("mensajeRapido") ?: ""
        )
    }

    // 1. PASAJERO: CREA EL VIAJE EN FIRESTORE
    fun solicitarViaje(
        origen: String,
        destino: String,
        categoriaTaxi: String,
        distanciaKm: Double,
        montoTotal: Double,
        metodoPago: MetodoPago
    ) {
        val uid = auth.currentUser?.uid ?: "pasajero_demo"
        val comision = (montoTotal * 0.10 * 100).roundToInt() / 100.0
        val ganancia = montoTotal - comision
        val pin = (1000..9999).random().toString()

        conductorCalifico = false

        val nuevoViajeData = hashMapOf(
            "pasajeroId" to uid,
            "correoPasajero" to usuarioActualCorreo,
            "origen" to origen,
            "destino" to destino,
            "categoriaTaxi" to categoriaTaxi,
            "distanciaKm" to distanciaKm,
            "montoTotal" to montoTotal,
            "comisionApp" to comision,
            "gananciaConductor" to ganancia,
            "metodoPago" to metodoPago.name,
            "pagoProcesado" to (metodoPago != MetodoPago.EFECTIVO),
            "pinSeguridad" to pin,
            "conductor" to "ninguno",
            "conductorNombre" to "Buscando conductor...",
            "estado" to "pendiente",
            "alertaSOS" to false,
            "mensajeRapido" to "",
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("viajes").add(nuevoViajeData).addOnSuccessListener { docRef ->
            escucharViajeActual(docRef.id)
        }
    }

    // 2. PASAJERO Y CONDUCTOR: ESCUCHAN UN VIAJE EN ESPECÍFICO
    fun escucharViajeActual(viajeId: String? = null) {
        val id = viajeId ?: return
        listenerViajeActual?.remove()
        listenerViajeActual = db.collection("viajes").document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null || !snapshot.exists()) return@addSnapshotListener
                val viajeMapeado = mapearDocumentoAViaje(snapshot)
                viajeActual = viajeMapeado
                conductorCalifico = viajeMapeado.calificacionAlPasajero != null
            }
    }

    fun escucharViajesDisponibles() {
        listenerViajesPendientes?.remove()
        listenerViajesPendientes = db.collection("viajes")
            .whereEqualTo("estado", "pendiente")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val validos = snapshot.documents
                    .map { doc -> doc to (doc.getLong("timestamp") ?: 0L) }
                    .sortedByDescending { it.second }
                    .map { mapearDocumentoAViaje(it.first) }
                    .filter { it.origen.isNotBlank() && it.destino.isNotBlank() && it.montoTotal > 0.0 }

                viajesDisponiblesParaConductor.clear()
                viajesDisponiblesParaConductor.addAll(validos)
            }
    }

    // 4. CONDUCTOR: ACEPTA EL VIAJE
    fun aceptarViajeComoConductor(viajeId: String) {
        val uid = auth.currentUser?.uid ?: "conductor_demo"
        val nombreConductor = usuarioActual?.nombre?.takeIf { it.isNotBlank() } ?: "Carlos Hernández"

        conductorCalifico = false
        db.collection("viajes").document(viajeId).update(
            mapOf(
                "estado" to "aceptado",
                "conductor" to uid,
                "conductorNombre" to nombreConductor
            )
        ).addOnSuccessListener {
            escucharViajeActual(viajeId)
        }
    }

    // 5. CONDUCTOR: INICIA EL RECORRIDO (DESPUÉS DE VALIDAR EL PIN)
    fun iniciarRecorrido(viajeId: String? = null) {
        val id = viajeId ?: viajeActual?.id ?: return
        db.collection("viajes").document(id).update("estado", "en_camino")
    }

    // 6. CONDUCTOR: RECHAZA EL VIAJE EN FIRESTORE
    fun rechazarViajeActual(viajeId: String? = null) {
        val id = viajeId ?: viajeActual?.id ?: viajesDisponiblesParaConductor.firstOrNull()?.id
        if (id != null) {
            db.collection("viajes").document(id).update("estado", "rechazado")
            viajesDisponiblesParaConductor.removeAll { it.id == id }
        }
        listenerViajeActual?.remove()
        viajeActual = null
    }

    // PASAJERO: CANCELA SU SOLICITUD EN FIRESTORE
    fun cancelarViajeActual() {
        val id = viajeActual?.id
        if (id != null) {
            db.collection("viajes").document(id).update("estado", "cancelado")
        }
        cerrarViajeYGuardar()
    }

    // 7. CONDUCTOR: FINALIZA EL VIAJE
    fun finalizarViaje(viajeId: String? = null) {
        val id = viajeId ?: viajeActual?.id ?: return
        db.collection("viajes").document(id).update("estado", "finalizado")
    }

    // 8. CALIFICACIONES MUTUAS
    fun calificarConductor(estrellas: Int) {
        viajeActual?.id?.let { id ->
            db.collection("viajes").document(id).update("calificacion", estrellas)
        }
    }

    fun calificarPasajero(estrellas: Int) {
        viajeActual?.id?.let { id ->
            conductorCalifico = true
            db.collection("viajes").document(id).update("calificacionAlPasajero", estrellas)
        }
    }

    fun cerrarViajeYGuardar() {
        listenerViajeActual?.remove()
        viajeActual = null
        conductorCalifico = false
    }

    // 9. HISTORIAL GLOBAL EN TIEMPO REAL DESDE FIRESTORE
    fun escucharHistorialViajes() {
        listenerHistorial?.remove()
        listenerHistorial = db.collection("viajes")
            .whereEqualTo("estado", "finalizado")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                historialViajes.clear()
                for (doc in snapshot.documents) {
                    historialViajes.add(mapearDocumentoAViaje(doc))
                }
            }
    }

    fun autenticarPorCorreo(
        correo: String,
        contrasena: String,
        alExito: (RolUsuario) -> Unit,
        alError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo.trim(), contrasena).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                auth.currentUser?.uid?.let { uid ->
                    db.collection("usuarios").document(uid).get().addOnSuccessListener { document ->
                        if (document != null && document.exists()) {
                            val rolString = document.getString("rol") ?: "PASAJERO"
                            val nombreReal = document.getString("nombre") ?: "Usuario"
                            val rolDetectado = try {
                                RolUsuario.valueOf(rolString)
                            } catch (e: Exception) {
                                RolUsuario.PASAJERO
                            }
                            rolActual = rolDetectado
                            usuarioActual = CuentaUsuario(nombreReal, correo.trim(), "", rolDetectado)
                            if (rolDetectado == RolUsuario.CONDUCTOR) {
                                escucharViajesDisponibles()
                            }
                            alExito(rolDetectado)
                        } else {
                            alError("No se encontró el perfil en la base de datos.")
                        }
                    }
                }
            } else {
                alError(task.exception?.message ?: "Error al iniciar sesión")
            }
        }
    }

    fun registrarCuentaPorCorreo(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: RolUsuario,
        alExito: (RolUsuario) -> Unit,
        alError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo.trim(), contrasena).addOnCompleteListener { task ->
            if (task.isSuccessful) {
                val uid = auth.currentUser?.uid
                val nueva = CuentaUsuario(nombre.ifBlank { rol.titulo }, correo.trim(), contrasena, rol)
                if (uid != null) {
                    val usuarioData = hashMapOf(
                        "nombre" to nueva.nombre,
                        "correo" to nueva.correo,
                        "rol" to rol.name
                    )
                    db.collection("usuarios").document(uid).set(usuarioData).addOnSuccessListener {
                        usuarioActual = nueva
                        rolActual = rol
                        if (rol == RolUsuario.CONDUCTOR) {
                            escucharViajesDisponibles()
                        }
                        alExito(rol)
                    }
                }
            } else {
                alError(task.exception?.message ?: "Error al registrar cuenta")
            }
        }
    }

    fun verificarSesionActiva(alTerminar: (Boolean, RolUsuario?) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            alTerminar(false, null)
            return
        }
        db.collection("usuarios").document(currentUser.uid).get()
            .addOnSuccessListener { doc ->
                if (doc != null && doc.exists()) {
                    val rolStr = doc.getString("rol") ?: "PASAJERO"
                    val nombre = doc.getString("nombre") ?: "Usuario"
                    val rol = try {
                        RolUsuario.valueOf(rolStr)
                    } catch (e: Exception) {
                        RolUsuario.PASAJERO
                    }
                    rolActual = rol
                    usuarioActual = CuentaUsuario(nombre, currentUser.email ?: "", "", rol)
                    if (rol == RolUsuario.CONDUCTOR) {
                        escucharViajesDisponibles()
                    }
                    alTerminar(true, rol)
                } else {
                    alTerminar(false, null)
                }
            }
            .addOnFailureListener {
                alTerminar(false, null)
            }
    }

    fun cerrarSesion() {
        auth.signOut()
        usuarioActual = null
        viajeActual = null
        conductorCalifico = false
        viajesDisponiblesParaConductor.clear()
        listenerViajeActual?.remove()
        listenerViajesPendientes?.remove()
    }

    fun escucharConductores() {
        listenerConductores?.remove()
        listenerConductores = db.collection("conductores")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                if (snapshot.isEmpty) {
                    val base = hashMapOf(
                        "nombre" to "Carlos Hernández",
                        "modeloAuto" to "Nissan Versa Blanco",
                        "placas" to "A-432-LBC",
                        "telefono" to "447 102 3344",
                        "calificacion" to 4.9,
                        "viajesCompletados" to 148,
                        "activo" to true,
                        "observacionesAdmin" to "Documentación en regla",
                        "coautores" to listOf("Equipo Taxi Seguro")
                    )
                    db.collection("conductores").document("C-01").set(base)
                    return@addSnapshotListener
                }

                listaConductores.clear()
                for (doc in snapshot.documents) {
                    @Suppress("UNCHECKED_CAST")
                    val listaCoautores = doc.get("coautores") as? List<String> ?: emptyList()
                    listaConductores.add(
                        Conductor(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "Conductor",
                            modeloAuto = doc.getString("modeloAuto") ?: "Unidad Taxi",
                            placas = doc.getString("placas") ?: "S/P",
                            telefono = doc.getString("telefono") ?: "",
                            calificacion = doc.getDouble("calificacion") ?: 5.0,
                            viajesCompletados = doc.getLong("viajesCompletados")?.toInt() ?: 0,
                            activo = doc.getBoolean("activo") ?: true,
                            observacionesAdmin = doc.getString("observacionesAdmin") ?: "Documentación en regla",
                            coautores = listaCoautores
                        )
                    )
                }
            }
    }

    fun registrarNuevoConductor(
        nombre: String,
        modeloAuto: String,
        placas: String,
        telefono: String,
        coautoresTexto: String = ""
    ) {
        if (nombre.isBlank() || modeloAuto.isBlank() || placas.isBlank()) return
        val nuevoId = "C-0${listaConductores.size + 1}-${(10..99).random()}"
        val coautoresLista = coautoresTexto
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val data = hashMapOf(
            "nombre" to nombre.trim(),
            "modeloAuto" to modeloAuto.trim(),
            "placas" to placas.trim().uppercase(),
            "telefono" to telefono.trim(),
            "calificacion" to 5.0,
            "viajesCompletados" to 0,
            "activo" to true,
            "observacionesAdmin" to "Documentación en regla",
            "coautores" to coautoresLista
        )
        db.collection("conductores").document(nuevoId).set(data)
    }

    fun alternarEstadoConductor(idConductor: String) {
        val actual = listaConductores.find { it.id == idConductor } ?: return
        db.collection("conductores").document(idConductor)
            .update("activo", !actual.activo)
    }

    fun actualizarObservacionConductor(idConductor: String, nuevaNota: String) {
        db.collection("conductores").document(idConductor)
            .update("observacionesAdmin", nuevaNota)
    }

    // =========================================================================
    // 🚨 REPORTES, SOS Y MENSAJES RÁPIDOS EN TIEMPO REAL 🚨
    // =========================================================================

    fun escucharReportes() {
        listenerReportes?.remove()
        listenerReportes = db.collection("reportes")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val ordenados = snapshot.documents
                    .map { doc -> doc to (doc.getLong("timestamp") ?: 0L) }
                    .sortedByDescending { it.second }
                    .map { (doc, _) ->
                        ReporteProblema(
                            folio = doc.id,
                            correoPasajero = doc.getString("correoPasajero") ?: "",
                            motivo = doc.getString("motivo") ?: "Reporte",
                            conductorInvolucrado = doc.getString("conductorInvolucrado") ?: "Unidad Taxi Seguro",
                            descripcion = doc.getString("descripcion") ?: "",
                            atendidoPorAdmin = doc.getBoolean("atendidoPorAdmin") ?: false
                        )
                    }
                listaReportes.clear()
                listaReportes.addAll(ordenados)
            }
    }

    fun enviarReporteProblema(motivo: String, conductor: String, desc: String) {
        val folio = "REP-${(100..999).random()}"
        val data = hashMapOf(
            "correoPasajero" to usuarioActualCorreo,
            "motivo" to motivo,
            "conductorInvolucrado" to conductor.ifBlank { viajeActual?.conductorNombre ?: "Unidad Taxi Seguro" },
            "descripcion" to desc,
            "atendidoPorAdmin" to false,
            "timestamp" to System.currentTimeMillis()
        )
        db.collection("reportes").document(folio).set(data)
    }

    fun marcarReporteComoAtendido(folio: String) {
        val actual = listaReportes.find { it.folio == folio } ?: return
        db.collection("reportes").document(folio)
            .update("atendidoPorAdmin", !actual.atendidoPorAdmin)
    }

    fun activarAlertaSOS(activa: Boolean = true) {
        val id = viajeActual?.id ?: return
        db.collection("viajes").document(id).update("alertaSOS", activa)
        if (activa) {
            enviarReporteProblema(
                motivo = "🚨 ALERTA SOS EN VIVO",
                conductor = viajeActual?.conductorNombre ?: "Unidad en curso",
                desc = "El pasajero activó el botón de pánico durante el trayecto hacia ${viajeActual?.destino ?: "Maravatío"}."
            )
        }
    }

    fun enviarMensajeRapido(texto: String) {
        val id = viajeActual?.id ?: return
        val remitente = if (rolActual == RolUsuario.CONDUCTOR) "Conductor" else "Pasajero"
        db.collection("viajes").document(id).update("mensajeRapido", "$remitente: $texto")
    }

    fun actualizarLugaresFavoritos(nuevaCasa: String, nuevoTrabajo: String) {
        if (nuevaCasa.isNotBlank()) direccionCasa = nuevaCasa
        if (nuevoTrabajo.isNotBlank()) direccionTrabajo = nuevoTrabajo
    }

    fun actualizarNombrePerfil(nuevoNombre: String) {
        if (nuevoNombre.isNotBlank()) {
            usuarioActual = usuarioActual?.copy(nombre = nuevoNombre.trim())
        }
    }

    fun alternarNotificaciones(activo: Boolean) {
        notificacionesActivas = activo
    }

    fun recargarSaldoTaxiCash(monto: Double) {
        saldoTaxiCash += monto
    }

    fun agregarNuevaTarjeta(titular: String, numeroTarjeta: String, vencimiento: String) {
        val ultimos = numeroTarjeta.takeLast(4).ifBlank { "0000" }
        tarjetasGuardadas.add(
            TarjetaGuardada(
                id = "T-${tarjetasGuardadas.size + 1}",
                titular = titular,
                ultimosCuatro = ultimos,
                vencimiento = vencimiento,
                esPredeterminada = tarjetasGuardadas.isEmpty()
            )
        )
    }

    fun seleccionarTarjetaPredeterminada(idTarjeta: String) {
        for (i in tarjetasGuardadas.indices) {
            val t = tarjetasGuardadas[i]
            tarjetasGuardadas[i] = t.copy(esPredeterminada = t.id == idTarjeta)
        }
    }

    fun eliminarTarjeta(idTarjeta: String) {
        tarjetasGuardadas.removeAll { it.id == idTarjeta }
    }

    fun detectarRolPorCorreo(correo: String): RolUsuario {
        return when {
            correo.contains("conductor", ignoreCase = true) -> RolUsuario.CONDUCTOR
            correo.contains("admin", ignoreCase = true) -> RolUsuario.ADMIN
            else -> RolUsuario.PASAJERO
        }
    }

    fun autenticarUsuario(correo: String, contrasena: String, rol: RolUsuario): Boolean = false
    fun registrarNuevaCuenta(nombre: String, correo: String, contrasena: String, rol: RolUsuario): Boolean = false

    fun obtenerCuentaPorDefecto(rol: RolUsuario): CuentaUsuario {
        return when (rol) {
            RolUsuario.PASAJERO -> CuentaUsuario(
                nombre = "omar soto",
                correo = "pasajero@taxiseguro.com",
                contrasena = "123456",
                rol = RolUsuario.PASAJERO
            )
            RolUsuario.CONDUCTOR -> CuentaUsuario(
                nombre = "Carlos Hernández",
                correo = "conductor@taxiseguro.com",
                contrasena = "123456",
                rol = RolUsuario.CONDUCTOR
            )
            RolUsuario.ADMIN -> CuentaUsuario(
                nombre = "administrador",
                correo = "admin@taxiseguro.com",
                contrasena = "admin123",
                rol = RolUsuario.ADMIN
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        listenerViajeActual?.remove()
        listenerViajesPendientes?.remove()
        listenerHistorial?.remove()
        listenerConductores?.remove()
        listenerReportes?.remove()
    }
}