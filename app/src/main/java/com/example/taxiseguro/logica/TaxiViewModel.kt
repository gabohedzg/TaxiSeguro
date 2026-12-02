package com.example.taxiseguro.logica

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.taxiseguro.modelos.*
import com.example.taxiseguro.pantallas.acceso.RolUsuario
import kotlin.math.roundToInt
import kotlin.random.Random
import android.location.Location
// IMPORTAMOS FIREBASE
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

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
    fun calcularDistanciaKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        // results[0] viene en metros, lo pasamos a kilómetros y redondeamos a 1 decimal
        return (results[0] / 1000.0 * 10).roundToInt() / 10.0
    }
    // Variables para el idioma
    var idiomaActual by mutableStateOf(AppLanguage.ESPANOL)
        private set

    fun cambiarIdioma() {
        idiomaActual = if (idiomaActual == AppLanguage.ESPANOL) AppLanguage.ENGLISH else AppLanguage.ESPANOL
    }

    // Función que traduce los textos
    fun tr(textoEspanol: String): String {
        return if (idiomaActual == AppLanguage.ENGLISH) {
            diccionarioIngles[textoEspanol] ?: textoEspanol
        } else {
            textoEspanol
        }
    }
    //Variables para el tema
    var themeMode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    fun cambiarTema(nuevoModo: ThemeMode) {
        themeMode = nuevoModo
    }

    // Instancia de Firebase Auth
    private val auth = FirebaseAuth.getInstance()
    // NUEVO: Instancia de Firestore
    private val db = FirebaseFirestore.getInstance()

    //Logica de la app
    fun registrarNuevoConductor(
        nombre: String,
        modeloAuto: String,
        placas: String,
        telefono: String
    ) {
        val nuevoId = "C-0${listaConductores.size + 1}"
        val nuevoConductor = Conductor(
            id = nuevoId,
            nombre = nombre.trim().ifBlank { "Conductor Nuevo" },
            modeloAuto = modeloAuto.trim().ifBlank { "Nissan Versa • Taxi Seguro" },
            placas = placas.trim().uppercase().ifBlank { "M-000-TXS" },
            telefono = telefono.trim().ifBlank { "447 000 0000" },
            calificacion = 5.0,
            viajesCompletados = 0,
            activo = true,
            observacionesAdmin = "Alta reciente • Documentación verificada",
            posX = (20..80).random() / 100f,
            posY = (25..75).random() / 100f
        )
        listaConductores.add(0, nuevoConductor)
    }

    fun marcarReporteComoAtendido(folio: String) {
        val index = listaReportes.indexOfFirst { it.folio == folio }
        if (index != -1) {
            val actual = listaReportes[index]
            listaReportes[index] = actual.copy(atendidoPorAdmin = !actual.atendidoPorAdmin)
        }
    }

    val cuentasRegistradas = mutableStateListOf(
        CuentaUsuario(
            nombre = "Omar Soto",
            correo = "pasajero@taxiseguro.com",
            contrasena = "123456",
            rol = RolUsuario.PASAJERO
        ),
        CuentaUsuario(
            nombre = "Carlos Hernández",
            correo = "conductor@taxiseguro.com",
            contrasena = "123456",
            rol = RolUsuario.CONDUCTOR
        ),
        CuentaUsuario(
            nombre = "Administrador General",
            correo = "admin@taxiseguro.com",
            contrasena = "admin123",
            rol = RolUsuario.ADMIN
        )
    )

    // Lugares favoritos y configuración de cuenta del pasajero
    var direccionCasa by mutableStateOf("Av. Leona Vicario #142, Centro")
        private set
    var direccionTrabajo by mutableStateOf("Instituto Tecnológico (ITSCH / Oficina)")
        private set
    var notificacionesActivas by mutableStateOf(true)
        private set

    fun actualizarLugaresFavoritos(nuevaCasa: String, nuevoTrabajo: String) {
        if (nuevaCasa.isNotBlank()) direccionCasa = nuevaCasa.trim()
        if (nuevoTrabajo.isNotBlank()) direccionTrabajo = nuevoTrabajo.trim()
    }

    fun actualizarNombrePerfil(nuevoNombre: String) {
        val actual = usuarioActual ?: return
        if (nuevoNombre.isNotBlank()) {
            val actualizado = actual.copy(nombre = nuevoNombre.trim())
            usuarioActual = actualizado
            val index = cuentasRegistradas.indexOfFirst { it.correo == actual.correo && it.rol == actual.rol }
            if (index != -1) {
                cuentasRegistradas[index] = actualizado
            }
        }
    }

    fun alternarNotificaciones(activo: Boolean) {
        notificacionesActivas = activo
    }

    var usuarioActual by mutableStateOf<CuentaUsuario?>(null)
        private set

    val usuarioActualCorreo: String
        get() = usuarioActual?.correo ?: "pasajero@taxiseguro.com"

    var rolActual by mutableStateOf(RolUsuario.PASAJERO)
        private set

    //Billetera
    var saldoTaxiCash by mutableDoubleStateOf(180.0)
        private set

    val tarjetasGuardadas = mutableStateListOf(
        TarjetaGuardada(
            id = "T-01",
            titular = "Omar Soto",
            ultimosCuatro = "4582",
            vencimiento = "08/28",
            tipo = "Visa",
            esPredeterminada = true
        ),
        TarjetaGuardada(
            id = "T-02",
            titular = "Omar Soto",
            ultimosCuatro = "9104",
            vencimiento = "11/27",
            tipo = "Mastercard",
            esPredeterminada = false
        )
    )

    fun recargarSaldoTaxiCash(monto: Double) {
        saldoTaxiCash += monto
    }

    fun agregarNuevaTarjeta(titular: String, numeroTarjeta: String, vencimiento: String) {
        val limpio = numeroTarjeta.filter { it.isDigit() }
        val ultimos4 = if (limpio.length >= 4) limpio.takeLast(4) else "8821"
        val marca = if (limpio.startsWith("5")) "Mastercard" else "Visa"

        // Desmarcamos las anteriores y dejamos la nueva como predeterminada
        for (i in tarjetasGuardadas.indices) {
            tarjetasGuardadas[i] = tarjetasGuardadas[i].copy(esPredeterminada = false)
        }

        tarjetasGuardadas.add(
            0,
            TarjetaGuardada(
                id = "T-0${tarjetasGuardadas.size + 1}",
                titular = titular.ifBlank { usuarioActual?.nombre ?: "Usuario Taxi Seguro" },
                ultimosCuatro = ultimos4,
                vencimiento = vencimiento.ifBlank { "12/29" },
                tipo = marca,
                esPredeterminada = true
            )
        )
    }

    fun seleccionarTarjetaPredeterminada(idTarjeta: String) {
        for (i in tarjetasGuardadas.indices) {
            val actual = tarjetasGuardadas[i]
            tarjetasGuardadas[i] = actual.copy(esPredeterminada = actual.id == idTarjeta)
        }
    }

    fun eliminarTarjeta(idTarjeta: String) {
        if (tarjetasGuardadas.size > 1) {
            tarjetasGuardadas.removeAll { it.id == idTarjeta }
            if (tarjetasGuardadas.none { it.esPredeterminada }) {
                tarjetasGuardadas[0] = tarjetasGuardadas[0].copy(esPredeterminada = true)
            }
        }
    }

    //Reportes de problemas para el admin
    val listaReportes = mutableStateListOf<ReporteProblema>()

    fun enviarReporteProblema(
        motivo: String,
        conductorInvolucrado: String,
        descripcion: String
    ): ReporteProblema {
        val folioGenerado = "REP-${1000 + listaReportes.size + 1}"
        val nuevoReporte = ReporteProblema(
            folio = folioGenerado,
            correoPasajero = usuarioActualCorreo,
            motivo = motivo,
            conductorInvolucrado = conductorInvolucrado,
            descripcion = descripcion
        )
        listaReportes.add(0, nuevoReporte)

        // También anexamos el aviso en las observaciones del conductor para que el Admin lo vea directo
        val idxConductor = listaConductores.indexOfFirst { it.nombre == conductorInvolucrado }
        if (idxConductor != -1) {
            val cond = listaConductores[idxConductor]
            listaConductores[idxConductor] = cond.copy(
                observacionesAdmin = "Reporte ($folioGenerado - $motivo):$descripcion"
            )
        }

        return nuevoReporte
    }

    //Autenticacion y viajes
    fun detectarRolPorCorreo(correo: String): RolUsuario {
        val limpio = correo.trim().lowercase()
        val registrada = cuentasRegistradas.find { it.correo.equals(limpio, ignoreCase = true) }
        if (registrada != null) return registrada.rol
        return when {
            limpio.contains("admin") -> RolUsuario.ADMIN
            limpio.contains("conductor") || limpio.contains("chofer") || limpio.contains("driver") -> RolUsuario.CONDUCTOR
            else -> RolUsuario.PASAJERO
        }
    }

    // --- FUNCIÓN ACTUALIZADA CON FIREBASE ---
    fun autenticarPorCorreo(
        correo: String,
        contrasena: String,
        alExito: (RolUsuario) -> Unit,
        alError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(correo.trim(), contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    if (uid != null) {
                        // Buscar el rol en Firestore
                        db.collection("usuarios").document(uid).get()
                            .addOnSuccessListener { document ->
                                if (document != null && document.exists()) {
                                    val rolString = document.getString("rol") ?: "PASAJERO"
                                    val nombreReal = document.getString("nombre") ?: "Usuario"

                                    val rolDetectado = try {
                                        RolUsuario.valueOf(rolString)
                                    } catch (e: Exception) {
                                        RolUsuario.PASAJERO
                                    }

                                    rolActual = rolDetectado
                                    usuarioActual = CuentaUsuario(
                                        nombre = nombreReal,
                                        correo = correo.trim(),
                                        contrasena = "",
                                        rol = rolDetectado
                                    )

                                    alExito(rolDetectado)
                                } else {
                                    alError("No se encontró el perfil del usuario en la base de datos.")
                                }
                            }
                            .addOnFailureListener { e ->
                                alError("Error al leer Firestore: ${e.message}")
                            }
                    }
                } else {
                    alError(task.exception?.message ?: "Error al iniciar sesión")
                }
            }
    }

    fun autenticarUsuario(correo: String, contrasena: String, rol: RolUsuario): Boolean {
        val cuenta = cuentasRegistradas.find {
            it.correo.equals(correo.trim(), ignoreCase = true) &&
                    it.contrasena == contrasena &&
                    it.rol == rol
        }
        return if (cuenta != null) {
            usuarioActual = cuenta
            rolActual = cuenta.rol
            true
        } else {
            false
        }
    }

    // --- FUNCIÓN ACTUALIZADA CON FIREBASE ---
    fun registrarCuentaPorCorreo(
        nombre: String,
        correo: String,
        contrasena: String,
        rol: RolUsuario, // NUEVO: Recibimos el rol explícitamente
        alExito: (RolUsuario) -> Unit,
        alError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(correo.trim(), contrasena)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    val nueva = CuentaUsuario(
                        nombre = nombre.ifBlank { rol.titulo },
                        correo = correo.trim(),
                        contrasena = contrasena,
                        rol = rol
                    )

                    if (uid != null) {
                        // Guardar en Firestore
                        val usuarioData = hashMapOf(
                            "nombre" to nueva.nombre,
                            "correo" to nueva.correo,
                            "rol" to rol.name
                        )

                        db.collection("usuarios").document(uid).set(usuarioData)
                            .addOnSuccessListener {
                                cuentasRegistradas.add(nueva)
                                usuarioActual = nueva
                                rolActual = rol
                                alExito(rol)
                            }
                            .addOnFailureListener { e ->
                                alError("Error al guardar en Firestore: ${e.message}")
                            }
                    }
                } else {
                    alError(task.exception?.message ?: "Error al registrar usuario")
                }
            }
    }

    fun registrarNuevaCuenta(nombre: String, correo: String, contrasena: String, rol: RolUsuario): Boolean {
        val yaExiste = cuentasRegistradas.any {
            it.correo.equals(correo.trim(), ignoreCase = true) && it.rol == rol
        }
        if (yaExiste) return false

        val nueva = CuentaUsuario(
            nombre = nombre.ifBlank { rol.titulo },
            correo = correo.trim(),
            contrasena = contrasena,
            rol = rol
        )
        cuentasRegistradas.add(nueva)
        usuarioActual = nueva
        rolActual = rol
        return true
    }

    fun obtenerCuentaPorDefecto(rol: RolUsuario): CuentaUsuario {
        return cuentasRegistradas.first { it.rol == rol }
    }

    // NUEVO: Verificar sesión activa al abrir la app
    fun verificarSesionActiva(alTerminar: (Boolean, RolUsuario?) -> Unit) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            db.collection("usuarios").document(currentUser.uid).get()
                .addOnSuccessListener { document ->
                    if (document.exists()) {
                        val rolString = document.getString("rol") ?: "PASAJERO"
                        val rol = try { RolUsuario.valueOf(rolString) } catch (e: Exception) { RolUsuario.PASAJERO }
                        rolActual = rol
                        usuarioActual = CuentaUsuario(
                            nombre = document.getString("nombre") ?: "Usuario",
                            correo = currentUser.email ?: "",
                            contrasena = "",
                            rol = rol
                        )
                        alTerminar(true, rol)
                    } else {
                        alTerminar(false, null)
                    }
                }
                .addOnFailureListener {
                    alTerminar(false, null)
                }
        } else {
            alTerminar(false, null)
        }
    }

    val lugaresDisponibles = listOf(
        LugarMaravatio("Jardín Juárez (Centro)", "Calle Madero s/n, Centro", 19.8925, -100.4428, 2.4, 0.48f, 0.42f),
        LugarMaravatio("Parque Melchor Ocampo", "Av. Leona Vicario, Maravatío", 19.8950, -100.4400, 3.5, 0.68f, 0.28f),
        LugarMaravatio("Central de Autobuses", "Blvd. Lázaro Cárdenas 120", 19.8850, -100.4500, 4.2, 0.28f, 0.65f),
        LugarMaravatio("Hospital General Maravatío", "Carr. Maravatío - Morelia", 19.9000, -100.4350, 5.8, 0.75f, 0.70f),
        LugarMaravatio("Colonia San José", "Av. Principal Col. San José", 19.8880, -100.4450, 3.1, 0.35f, 0.32f)
    )

    val listaConductores = mutableStateListOf(
        Conductor(
            id = "C-01",
            nombre = "Carlos Hernández",
            modeloAuto = "Nissan Versa Blanco • Taxi Seguro",
            placas = "A-432-LBC",
            telefono = "447 102 3344",
            calificacion = 4.9,
            viajesCompletados = 148,
            activo = true,
            observacionesAdmin = "Excelente puntualidad y unidad limpia.",
            posX = 0.42f,
            posY = 0.38f
        ),
        Conductor(
            id = "C-02",
            nombre = "Roberto Mondragón",
            modeloAuto = "Nissan Tsuru Blanco/Amarillo",
            placas = "M-819-TSA",
            telefono = "447 115 8890",
            calificacion = 4.7,
            viajesCompletados = 95,
            activo = true,
            observacionesAdmin = "Verificación vehicular vigente.",
            posX = 0.62f,
            posY = 0.52f
        ),
        Conductor(
            id = "C-03",
            nombre = "Miguel Ángel Pérez",
            modeloAuto = "Chevrolet Aveo • Comfort",
            placas = "P-204-MKZ",
            telefono = "447 190 4412",
            calificacion = 4.3,
            viajesCompletados = 42,
            activo = false,
            observacionesAdmin = "Suspendido temporalmente por renovar seguro.",
            posX = 0.25f,
            posY = 0.48f
        )
    )

    var viajeActual by mutableStateOf<Viaje?>(null)
        private set
    // Variable para saber si el conductor ya calificó
    var conductorCalifico by mutableStateOf(false)
        private set
    val historialViajes = mutableStateListOf<Viaje>()

    fun calcularTarifa(distanciaKm: Double, factorCategoria: Double = 1.0): Double {
        val tarifaBase = 35.0
        val costoPorKm = 8.5
        return ((tarifaBase + (distanciaKm * costoPorKm)) * factorCategoria).roundToInt().toDouble()
    }

    fun solicitarViaje(
        origen: String,
        destino: String,
        categoriaTaxi: String,
        distanciaKm: Double,
        montoTotal: Double,
        metodoPago: MetodoPago
    ) {
        val comision = (montoTotal * 0.10 * 100).roundToInt() / 100.0
        val ganancia = (montoTotal - comision)
        val pinAleatorio = (1000..9999).random(Random(System.currentTimeMillis())).toString()

        viajeActual = Viaje(
            id = "V-${historialViajes.size + 101}",
            correoPasajero = usuarioActualCorreo,
            origen = origen,
            destino = destino,
            categoriaTaxi = categoriaTaxi,
            distanciaKm = distanciaKm,
            montoTotal = montoTotal,
            comisionApp = comision,
            gananciaConductor = ganancia,
            metodoPago = metodoPago,
            pagoProcesado = metodoPago != MetodoPago.EFECTIVO,
            pinSeguridad = pinAleatorio,
            conductorAsignado = null,
            estado = EstadoViaje.SOLICITADO
        )
    }

    fun aceptarViajeComoConductor(conductorId: String = "C-01") {
        val conductor = listaConductores.find { it.id == conductorId && it.activo }
            ?: listaConductores.first { it.activo }
        viajeActual = viajeActual?.copy(
            conductorAsignado = conductor,
            estado = EstadoViaje.ACEPTADO
        )
    }

    fun rechazarViajeActual() {
        viajeActual = null
    }

    fun iniciarRecorrido() {
        viajeActual = viajeActual?.copy(estado = EstadoViaje.EN_CAMINO)
    }

    fun finalizarViaje() {
        viajeActual = viajeActual?.copy(
            estado = EstadoViaje.FINALIZADO,
            pagoProcesado = true
        )
    }

    fun calificarConductor(estrellas: Int) {
        val viaje = viajeActual ?: return
        val actualizado = viaje.copy(calificacionAlConductor = estrellas)
        viajeActual = actualizado

        actualizado.conductorAsignado?.let { cond ->
            val index = listaConductores.indexOfFirst { it.id == cond.id }
            if (index != -1) {
                val totalAnterior = cond.calificacion * cond.viajesCompletados
                val nuevoTotalViajes = cond.viajesCompletados + 1
                val nuevoPromedio = ((totalAnterior + estrellas) / nuevoTotalViajes * 10).roundToInt() / 10.0
                listaConductores[index] = cond.copy(
                    calificacion = nuevoPromedio,
                    viajesCompletados = nuevoTotalViajes
                )
            }
        }
    }

    fun calificarPasajero(estrellas: Int) {
        viajeActual = viajeActual?.copy(calificacionAlPasajero = estrellas)
        conductorCalifico = true // <-- Marcamos que el conductor ya calificó
    }

    fun cerrarViajeYGuardar() {
        viajeActual?.let { historialViajes.add(0, it) }
        viajeActual = null
        conductorCalifico = false // <-- Reiniciamos la variable para el próximo viaje
    }

    fun alternarEstadoConductor(idConductor: String) {
        val index = listaConductores.indexOfFirst { it.id == idConductor }
        if (index != -1) {
            val actual = listaConductores[index]
            listaConductores[index] = actual.copy(activo = !actual.activo)
        }
    }

    fun actualizarObservacionConductor(idConductor: String, nuevaNota: String) {
        val index = listaConductores.indexOfFirst { it.id == idConductor }
        if (index != -1) {
            val actual = listaConductores[index]
            listaConductores[index] = actual.copy(observacionesAdmin = nuevaNota)
        }
    }
    fun cerrarSesion() {
        auth.signOut() // Esto le dice a Firebase: "Olvida a este usuario"
        usuarioActual = null // Limpiamos los datos locales
        rolActual = RolUsuario.PASAJERO // Reiniciamos el rol
    }
}