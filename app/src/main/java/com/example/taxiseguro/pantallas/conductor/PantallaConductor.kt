package com.example.taxiseguro.pantallas.conductor

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taxiseguro.componentes.BarraNavegacionOvalada
import com.example.taxiseguro.componentes.ItemBarraOvalada
import com.example.taxiseguro.componentes.MapaInteractivoTaxi
import com.example.taxiseguro.componentes.bordeLuminosoActivo
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.logica.ThemeMode
import com.example.taxiseguro.modelos.EstadoViaje
import com.example.taxiseguro.ui.theme.*

@Composable
fun PantallaConductor(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    val itemsNavegacion = remember(taxiViewModel.idiomaActual) {
        listOf(
            ItemBarraOvalada("inicio", taxiViewModel.tr("Inicio"), Icons.Default.Home),
            ItemBarraOvalada("solicitudes", taxiViewModel.tr("Solicitudes"), Icons.Default.NotificationsActive),
            ItemBarraOvalada("ganancias", taxiViewModel.tr("Ganancias"), Icons.Default.AccountBalanceWallet),
            ItemBarraOvalada("cuenta", taxiViewModel.tr("Cuenta"), Icons.Default.Person)
        )
    }

    var pestanaActiva by remember { mutableStateOf("inicio") }
    var estaConectado by remember { mutableStateOf(true) }
    var pinIngresado by remember { mutableStateOf("") }
    var errorPin by remember { mutableStateOf<String?>(null) }
    var estrellasAlPasajero by remember { mutableIntStateOf(5) }
    var etiquetaSeleccionada by remember { mutableStateOf("Puntual") }

    // Activa el listener de Firebase en tiempo real cuando el conductor está conectado
    LaunchedEffect(estaConectado) {
        if (estaConectado) {
            taxiViewModel.escucharViajesDisponibles()
        }
    }

    // Viaje en curso o la primera solicitud pendiente entrante desde Firestore
    val viajeActivo = taxiViewModel.viajeActual
        ?: if (estaConectado) taxiViewModel.viajesDisponiblesParaConductor.firstOrNull() else null

    val mostrarBarraOvalada = pestanaActiva != "inicio" || viajeActivo == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedContent(
            targetState = pestanaActiva,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
            },
            label = "transicionPestanaConductor"
        ) { tabActual ->
            when (tabActual) {
                "inicio" -> {
                    VistaInicioConductor(
                        taxiViewModel = taxiViewModel,
                        estaConectado = estaConectado,
                        alCambiarConexion = { estaConectado = it },
                        pinIngresado = pinIngresado,
                        alCambiarPin = {
                            if (it.length <= 4) {
                                pinIngresado = it.filter { c -> c.isDigit() }
                                errorPin = null
                            }
                        },
                        errorPin = errorPin,
                        alValidarPinEIniciar = { pinReal ->
                            if (pinIngresado == pinReal) {
                                errorPin = null
                                taxiViewModel.iniciarRecorrido()
                            } else {
                                errorPin = taxiViewModel.tr("El PIN no coincide ($pinReal).")
                            }
                        },
                        estrellasPasajero = estrellasAlPasajero,
                        alCambiarEstrellas = { estrellasAlPasajero = it },
                        etiquetaSeleccionada = etiquetaSeleccionada,
                        alCambiarEtiqueta = { etiquetaSeleccionada = it },
                        alTerminarFlujoViaje = {
                            pinIngresado = ""
                            errorPin = null
                            taxiViewModel.cerrarViajeYGuardar()
                        }
                    )
                }

                "solicitudes" -> {
                    VistaSolicitudesConductor(
                        taxiViewModel = taxiViewModel,
                        alIrAlMapa = { pestanaActiva = "inicio" }
                    )
                }

                "ganancias" -> {
                    VistaGananciasConductor(taxiViewModel = taxiViewModel)
                }

                "cuenta" -> {
                    VistaCuentaConductor(
                        taxiViewModel = taxiViewModel,
                        alCerrarSesion = alCerrarSesion
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = mostrarBarraOvalada,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        ) {
            BarraNavegacionOvalada(
                items = itemsNavegacion,
                itemSeleccionadoId = pestanaActiva,
                alSeleccionarItem = { nuevoId: String -> pestanaActiva = nuevoId }
            )
        }
    }
}

@Composable
private fun VistaInicioConductor(
    taxiViewModel: TaxiViewModel,
    estaConectado: Boolean,
    alCambiarConexion: (Boolean) -> Unit,
    pinIngresado: String,
    alCambiarPin: (String) -> Unit,
    errorPin: String?,
    alValidarPinEIniciar: (String) -> Unit,
    estrellasPasajero: Int,
    alCambiarEstrellas: (Int) -> Unit,
    etiquetaSeleccionada: String,
    alCambiarEtiqueta: (String) -> Unit,
    alTerminarFlujoViaje: () -> Unit
) {
    val conductorActual = taxiViewModel.listaConductores.firstOrNull()
    val nombreConductor = taxiViewModel.usuarioActual?.nombre?.takeIf { it.isNotBlank() }
        ?: conductorActual?.nombre
        ?: "Carlos Hernández"

    // Prioriza el viaje aceptado/en curso; si no hay, toma la solicitud entrante desde Firebase
    val viaje = taxiViewModel.viajeActual
        ?: if (estaConectado) taxiViewModel.viajesDisponiblesParaConductor.firstOrNull() else null

    val destinoMapa = taxiViewModel.lugaresDisponibles.find { it.nombre == viaje?.destino }
    val gananciasHoy = taxiViewModel.historialViajes.sumOf { it.gananciaConductor }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // 1. CABECERA SUPERIOR DEL CONDUCTOR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(AmarilloPrincipal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = taxiViewModel.tr("Hola, ") + nombreConductor.substringBefore(" "),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "★ ${conductorActual?.calificacion ?: 4.9}  •  ${conductorActual?.placas ?: "A-432-LBC"}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = AmarilloPrincipal
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, AmarilloPrincipal, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = taxiViewModel.tr("Hoy: ") + "$${gananciasHoy.toInt()} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = AmarilloPrincipal
                )
            }
        }

        // 2. MAPA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.44f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
        ) {
            MapaInteractivoTaxi(
                conductores = taxiViewModel.listaConductores,
                destinoSeleccionado = destinoMapa,
                enViajeActivo = viaje != null
            )

            if (viaje != null && (viaje.estado == EstadoViaje.ACEPTADO || viaje.estado == EstadoViaje.EN_CAMINO)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                        .border(1.5.dp, AmarilloPrincipal, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.TurnRight,
                        contentDescription = null,
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(30.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (viaje.estado == EstadoViaje.ACEPTADO) {
                                taxiViewModel.tr("A 250m • Recoge al pasajero")
                            } else {
                                taxiViewModel.tr("A 300m • Da vuelta a la derecha")
                            },
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (viaje.estado == EstadoViaje.ACEPTADO) {
                                viaje.origen
                            } else {
                                taxiViewModel.tr("Hacia ") + "${viaje.destino} (${viaje.distanciaKm} km)"
                            },
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = AmarilloPrincipal
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. PANEL INFERIOR
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.56f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                )
                .animateContentSize(animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing))
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .padding(bottom = 90.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.outlineVariant)
                    .align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = viaje?.estado,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(250)) + slideInVertically { it / 8 })
                        .togetherWith(fadeOut(animationSpec = tween(180)))
                },
                label = "transicionPanelConductor"
            ) { estadoAnimado ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (estadoAnimado) {
                        // ESTADO 1: SIN VIAJE
                        null -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bordeLuminosoActivo(activo = estaConectado, shape = RoundedCornerShape(50), grosorActivo = 1.8.dp, elevacionGlow = 12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (estaConectado) AmarilloPrincipal else MaterialTheme.colorScheme.surfaceVariant)
                                    .clickConRebote(escalaPresionado = 0.96f) { alCambiarConexion(!estaConectado) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PowerSettingsNew,
                                        contentDescription = null,
                                        tint = if (estaConectado) Color.Black else AmarilloPrincipal,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (estaConectado) taxiViewModel.tr("Conectado") else taxiViewModel.tr("Desconectado"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = if (estaConectado) Color.Black else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (estaConectado) taxiViewModel.tr("Recibiendo viajes en tiempo real") else taxiViewModel.tr("Toca para activar"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp,
                                            color = if (estaConectado) Color.Black.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (estaConectado) Color.Black else AmarilloPrincipal)
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (estaConectado) taxiViewModel.tr("Pausar") else taxiViewModel.tr("Activar"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = if (estaConectado) AmarilloPrincipal else Color.Black,
                                        maxLines = 1
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Radar,
                                    contentDescription = null,
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (estaConectado) {
                                        taxiViewModel.tr("Esperando viajes cercanos en Maravatío...")
                                    } else {
                                        taxiViewModel.tr("Conéctate para recibir solicitudes de pasajeros")
                                    },
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = taxiViewModel.tr("Cuando un usuario solicite un taxi desde otro dispositivo, aparecerá aquí automáticamente para que lo aceptes."),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // ESTADO 2: NUEVO VIAJE ENTRANTE DESDE FIREBASE
                        EstadoViaje.SOLICITADO -> {
                            val solicitud = viaje ?: return@Column

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = taxiViewModel.tr("¡Nuevo Viaje Solicitado!"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = AmarilloPrincipal
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${solicitud.distanciaKm} km",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bordeLuminosoActivo(activo = true, shape = RoundedCornerShape(16.dp), grosorActivo = 1.8.dp, elevacionGlow = 12.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$${solicitud.montoTotal.toInt()}.00 MXN",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = AmarilloPrincipal
                                    )
                                    Text(
                                        text = taxiViewModel.tr(solicitud.metodoPago.etiqueta),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = VerdeExito
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = taxiViewModel.tr("Tu ganancia neta (90%): ") + "$${solicitud.gananciaConductor} MXN  •  " + taxiViewModel.tr("App (10%): ") + "$${solicitud.comisionApp} MXN",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.TripOrigin,
                                        contentDescription = null,
                                        tint = AmarilloPrincipal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(taxiViewModel.tr("PUNTO DE PARTIDA"), fontSize = 10.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(solicitud.origen, fontSize = 14.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = AmarilloPrincipal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(taxiViewModel.tr("DESTINO"), fontSize = 10.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(solicitud.destino, fontSize = 14.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        taxiViewModel.viajesDisponiblesParaConductor.removeAll { it.id == solicitud.id }
                                        taxiViewModel.rechazarViajeActual()
                                    },
                                    modifier = Modifier
                                        .weight(0.38f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RojoError)
                                ) {
                                    Text(
                                        text = taxiViewModel.tr("Rechazar"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Button(
                                    onClick = { taxiViewModel.aceptarViajeComoConductor(solicitud.id) },
                                    modifier = Modifier
                                        .weight(0.62f)
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AmarilloPrincipal,
                                        contentColor = Color.Black
                                    )
                                ) {
                                    Text(
                                        text = taxiViewModel.tr("Aceptar Viaje"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        // ESTADO 3: VALIDACIÓN DEL PIN Y MENSAJES RÁPIDOS
                        EstadoViaje.ACEPTADO -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = taxiViewModel.tr("Pasajero: ") + "${viaje?.correoPasajero?.substringBefore("@") ?: ""}",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = taxiViewModel.tr("Ingresa el PIN del usuario para iniciar el viaje"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                TextButton(
                                    onClick = { alCambiarPin(viaje?.pinSeguridad ?: "") },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "PIN: ${viaje?.pinSeguridad ?: ""}",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = AmarilloPrincipal,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            // 💬 MENSAJE RÁPIDO RECIBIDO Y CHIPS DE 1 TOQUE DEL CONDUCTOR
                            if (!viaje?.mensajeRapido.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AmarilloPrincipal.copy(alpha = 0.16f))
                                        .border(1.dp, AmarilloPrincipal, RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "💬 ${viaje?.mensajeRapido}",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf("Ya llegué al punto", "Enciendo intermitentes", "Te espero enfrente").forEach { msg ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .border(1.dp, AmarilloPrincipal.copy(alpha = 0.4f), RoundedCornerShape(50))
                                            .clickable { taxiViewModel.enviarMensajeRapido(msg) }
                                            .padding(vertical = 8.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = taxiViewModel.tr(msg),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                for (i in 0..3) {
                                    val digito = pinIngresado.getOrNull(i)?.toString() ?: "•"
                                    val tieneValor = i < pinIngresado.length
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .then(
                                                if (tieneValor) {
                                                    Modifier.shadow(
                                                        elevation = 12.dp,
                                                        shape = RoundedCornerShape(14.dp),
                                                        ambientColor = AmarilloPrincipal.copy(alpha = 0.35f),
                                                        spotColor = AmarilloPrincipal.copy(alpha = 0.55f)
                                                    )
                                                } else Modifier
                                            )
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                brush = if (tieneValor) {
                                                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surfaceVariant))
                                                } else {
                                                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background))
                                                }
                                            )
                                            .border(
                                                width = if (tieneValor) 2.dp else 1.dp,
                                                brush = if (tieneValor) {
                                                    Brush.linearGradient(listOf(AmarilloPrincipal, AmarilloSecundario))
                                                } else {
                                                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.outlineVariant))
                                                },
                                                shape = RoundedCornerShape(14.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = digito,
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp,
                                            color = if (tieneValor) AmarilloPrincipal else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = pinIngresado,
                                onValueChange = alCambiarPin,
                                placeholder = {
                                    Text(taxiViewModel.tr("Escribe los 4 dígitos del PIN") + " (${viaje?.pinSeguridad ?: ""})", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                textStyle = TextStyle(
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    focusedBorderColor = AmarilloPrincipal,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            if (errorPin != null) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = errorPin,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = RojoError
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { alValidarPinEIniciar(viaje?.pinSeguridad ?: "") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmarilloPrincipal,
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = taxiViewModel.tr("Verificar PIN e Iniciar Viaje"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // ESTADO 4: VIAJE EN CURSO
                        EstadoViaje.EN_CAMINO -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = taxiViewModel.tr("Viaje en curso"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        color = AmarilloPrincipal
                                    )
                                    Text(
                                        text = viaje?.destino ?: "",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VerdeExito.copy(alpha = 0.2f))
                                        .border(1.dp, VerdeExito, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = taxiViewModel.tr("En ruta activa"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        color = VerdeExito
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(taxiViewModel.tr("Monto del trayecto") + " (${viaje?.distanciaKm ?: 0.0} km):", fontFamily = Montserrat, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$${viaje?.montoTotal?.toInt() ?: 0}.00 MXN", fontFamily = Montserrat, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(taxiViewModel.tr("Comisión Taxi Seguro (10%):"), fontFamily = Montserrat, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("-$${viaje?.comisionApp ?: 0.0} MXN", fontFamily = Montserrat, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RojoError)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(taxiViewModel.tr("Ganancia neta para ti (90%):"), fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                                    Text("$${viaje?.gananciaConductor ?: 0.0} MXN", fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AmarilloPrincipal)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = { taxiViewModel.finalizarViaje() },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmarilloPrincipal,
                                    contentColor = Color.Black
                                )
                            ) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = taxiViewModel.tr("Finalizar Viaje en Destino"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // ESTADO 5: VIAJE FINALIZADO
                        EstadoViaje.FINALIZADO -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = taxiViewModel.tr("¡Viaje Finalizado!"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = taxiViewModel.tr("Cobrado: ") + "$${viaje?.montoTotal?.toInt() ?: 0}.00 MXN (${taxiViewModel.tr(viaje?.metodoPago?.etiqueta ?: "")}) • " + taxiViewModel.tr("Tu 90%: ") + "$${viaje?.gananciaConductor ?: 0.0} MXN",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = AmarilloPrincipal,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = taxiViewModel.tr("Califica al pasajero"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (i in 1..5) {
                                        IconButton(onClick = { alCambiarEstrellas(i) }) {
                                            Icon(
                                                imageVector = if (i <= estrellasPasajero) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = "$i estrellas",
                                                tint = AmarilloPrincipal,
                                                modifier = Modifier.size(34.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Puntual", "Respetuoso", "Muy amable").forEach { tag ->
                                        val activa = tag == etiquetaSeleccionada
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .bordeLuminosoActivo(activo = activa, shape = RoundedCornerShape(50), grosorActivo = 1.5.dp, elevacionGlow = 8.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(if (activa) AmarilloPrincipal else MaterialTheme.colorScheme.surfaceVariant)
                                                .clickConRebote(escalaPresionado = 0.94f) { alCambiarEtiqueta(tag) }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = taxiViewModel.tr(tag),
                                                fontFamily = Montserrat,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp,
                                                color = if (activa) Color.Black else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                if (!taxiViewModel.conductorCalifico) {
                                    Button(
                                        onClick = {
                                            taxiViewModel.calificarPasajero(estrellasPasajero)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmarilloPrincipal,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Text(
                                            text = taxiViewModel.tr("Enviar calificación"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                } else {
                                    Button(
                                        onClick = alTerminarFlujoViaje,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmarilloPrincipal,
                                            contentColor = Color.Black
                                        )
                                    ) {
                                        Text(
                                            text = taxiViewModel.tr("Listo • Esperar nuevo viaje"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        )
                                    }
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 2: SOLICITUDES ENTRANTES REALES DESDE FIRESTORE
// =============================================================================
@Composable
private fun VistaSolicitudesConductor(
    taxiViewModel: TaxiViewModel,
    alIrAlMapa: () -> Unit
) {
    val pendientes = taxiViewModel.viajesDisponiblesParaConductor

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .padding(bottom = 95.dp)
    ) {
        Text(
            text = taxiViewModel.tr("Solicitudes"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = taxiViewModel.tr("Peticiones en tiempo real de pasajeros en Maravatío"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (pendientes.isEmpty() && taxiViewModel.viajeActual == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsNone,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(42.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = taxiViewModel.tr("Sin solicitudes pendientes"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = taxiViewModel.tr("Pide un viaje desde la sesión de Pasajero y aparecerá aquí al instante."),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val listaMostrar = if (taxiViewModel.viajeActual != null) {
                listOfNotNull(taxiViewModel.viajeActual)
            } else {
                pendientes.toList()
            }

            listaMostrar.forEach { viaje ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(2.dp, AmarilloPrincipal, RoundedCornerShape(18.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = taxiViewModel.tr("Solicitud") + " (${viaje.estado.name})",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = AmarilloPrincipal
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = taxiViewModel.tr("Destino: ") + viaje.destino,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = taxiViewModel.tr("Origen: ") + "${viaje.origen} • ${viaje.distanciaKm} km",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = taxiViewModel.tr("Tarifa: ") + "$${viaje.montoTotal.toInt()} MXN  |  " + taxiViewModel.tr("Tu 90%: ") + "$${viaje.gananciaConductor} MXN",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = AmarilloPrincipal
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            if (viaje.estado == EstadoViaje.SOLICITADO) {
                                taxiViewModel.aceptarViajeComoConductor(viaje.id)
                            }
                            alIrAlMapa()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmarilloPrincipal,
                            contentColor = Color.Black
                        )
                    ) {
                        Text(
                            text = if (viaje.estado == EstadoViaje.SOLICITADO) {
                                taxiViewModel.tr("Aceptar y ver en el mapa")
                            } else {
                                taxiViewModel.tr("Ver viaje activo en el mapa")
                            },
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 3: GANANCIAS Y SALDO EN TIEMPO REAL
// =============================================================================
@Composable
private fun VistaGananciasConductor(taxiViewModel: TaxiViewModel) {
    val totalBruto = taxiViewModel.historialViajes.sumOf { it.montoTotal }
    val totalComisionApp = taxiViewModel.historialViajes.sumOf { it.comisionApp }
    val totalNetoConductor = taxiViewModel.historialViajes.sumOf { it.gananciaConductor }

    // Saldo en cartera: abona 90% en digital y descuenta 10% de comisión en efectivo
    val saldoCarteraReal = taxiViewModel.historialViajes.sumOf { viaje ->
        if (viaje.metodoPago.name == "EFECTIVO") -viaje.comisionApp else viaje.gananciaConductor
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .padding(bottom = 95.dp)
    ) {
        Text(
            text = taxiViewModel.tr("Ganancias y Saldo"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = taxiViewModel.tr("Balance en tiempo real (90% Conductor / 10% App)"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(22.dp),
                    ambientColor = AmarilloPrincipal.copy(alpha = 0.35f),
                    spotColor = AmarilloPrincipal.copy(alpha = 0.50f)
                )
                .clip(RoundedCornerShape(22.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(AmarilloPrincipal, Color(0xFFFFD54F), AmarilloSecundario)
                    )
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.6f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = taxiViewModel.tr("GANANCIA NETA (90%)"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = Color.Black
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${taxiViewModel.tr("Cartera: ")}${if (saldoCarteraReal >= 0) "+" else ""}$${String.format("%.2f", saldoCarteraReal)}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = if (saldoCarteraReal >= 0) AmarilloPrincipal else RojoError
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$${String.format("%.2f", totalNetoConductor)} MXN",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = taxiViewModel.tr("Cobrado: ") + "$${totalBruto.toInt()} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = Color.Black,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = taxiViewModel.tr("Comisión (10%): ") + "-$${String.format("%.2f", totalComisionApp)} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = Color.Black,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = taxiViewModel.tr("Movimientos por viaje en tiempo real"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (taxiViewModel.historialViajes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = taxiViewModel.tr("Completa tu primer viaje para ver aquí el aumento o descuento en tu saldo."),
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            taxiViewModel.historialViajes.forEach { v ->
                val esEfectivo = v.metodoPago.name == "EFECTIVO"
                val impactoCartera = if (esEfectivo) "-$${v.comisionApp} MXN (10%)" else "+$${v.gananciaConductor} MXN (90%)"
                val colorImpacto = if (esEfectivo) RojoError else VerdeExito

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = v.destino,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = impactoCartera,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.5.sp,
                            color = colorImpacto,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = taxiViewModel.tr("Total viaje: ") + "$${v.montoTotal.toInt()} MXN (${taxiViewModel.tr(v.metodoPago.etiqueta)}) • " + taxiViewModel.tr("Neto: ") + "$${v.gananciaConductor} MXN",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 4: CUENTA Y UNIDAD DEL CONDUCTOR
// =============================================================================
@Composable
private fun VistaCuentaConductor(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    val conductor = taxiViewModel.listaConductores.firstOrNull()
    val nombreMostrar = taxiViewModel.usuarioActual?.nombre?.takeIf { it.isNotBlank() }
        ?: conductor?.nombre
        ?: "Carlos Hernández"
    var mostrarMenuTema by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .padding(bottom = 95.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = nombreMostrar,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = taxiViewModel.tr("Calificación: ") + "★ ${conductor?.calificacion ?: 4.9} (${conductor?.viajesCompletados ?: 148} ${taxiViewModel.tr("viajes")})",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = AmarilloPrincipal
                )
            }
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(AmarilloPrincipal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = taxiViewModel.tr("Datos de tu unidad registrada"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = AmarilloPrincipal
            )
            Text(taxiViewModel.tr("Vehículo: ") + (conductor?.modeloAuto ?: "Nissan Versa Blanco"), fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(taxiViewModel.tr("Placas: ") + (conductor?.placas ?: "A-432-LBC"), fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(taxiViewModel.tr("Teléfono: ") + (conductor?.telefono ?: "447 102 3344"), fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = taxiViewModel.tr("Observación del Administrador:"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = conductor?.observacionesAdmin ?: "Documentación en regla",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ---------------- INICIO DEL MENÚ DE TEMA ----------------
        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .clickable { mostrarMenuTema = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Brightness4,
                        contentDescription = "Apariencia",
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = taxiViewModel.tr("Apariencia"),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = taxiViewModel.tr(taxiViewModel.themeMode.label),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            DropdownMenu(
                expanded = mostrarMenuTema,
                onDismissRequest = { mostrarMenuTema = false },
                modifier = Modifier.background(MaterialTheme.colorScheme.surface)
            ) {
                ThemeMode.entries.forEach { modo ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = taxiViewModel.tr(modo.label),
                                fontFamily = Montserrat,
                                fontWeight = if (taxiViewModel.themeMode == modo) FontWeight.ExtraBold else FontWeight.Medium,
                                color = if (taxiViewModel.themeMode == modo) AmarilloPrincipal else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        onClick = {
                            taxiViewModel.cambiarTema(modo)
                            mostrarMenuTema = false
                        },
                        leadingIcon = {
                            if (taxiViewModel.themeMode == modo) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = AmarilloPrincipal)
                            }
                        }
                    )
                }
            }
        }
        // ---------------- FIN DEL MENÚ DE TEMA ----------------

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = alCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = AmarilloPrincipal
            )
        ) {
            Icon(imageVector = Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = taxiViewModel.tr("Cambiar de usuario / Cerrar sesión"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}