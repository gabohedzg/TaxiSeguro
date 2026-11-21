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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taxiseguro.componentes.BarraNavegacionOvalada
import com.example.taxiseguro.componentes.bordeLuminosoActivo
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.componentes.BarraNavegacionOvalada
import com.example.taxiseguro.componentes.ItemBarraOvalada
import com.example.taxiseguro.componentes.MapaInteractivoTaxi
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.modelos.EstadoViaje
import com.example.taxiseguro.ui.theme.*

@Composable
fun PantallaConductor(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    val itemsNavegacion = remember {
        listOf(
            ItemBarraOvalada("inicio", "Inicio", Icons.Default.Home),
            ItemBarraOvalada("solicitudes", "Solicitudes", Icons.Default.NotificationsActive),
            ItemBarraOvalada("ganancias", "Ganancias", Icons.Default.AccountBalanceWallet),
            ItemBarraOvalada("cuenta", "Cuenta", Icons.Default.Person)
        )
    }

    var pestanaActiva by remember { mutableStateOf("inicio") }
    var estaConectado by remember { mutableStateOf(true) }
    var pinIngresado by remember { mutableStateOf("") }
    var errorPin by remember { mutableStateOf<String?>(null) }
    var estrellasAlPasajero by remember { mutableIntStateOf(5) }
    var etiquetaSeleccionada by remember { mutableStateOf("Puntual") }

    val mostrarBarraOvalada = pestanaActiva != "inicio" || taxiViewModel.viajeActual == null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(NegroFondo)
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
                            errorPin = "El PIN no coincide ($pinReal)."
                        }
                    },
                    estrellasPasajero = estrellasAlPasajero,
                    alCambiarEstrellas = { estrellasAlPasajero = it },
                    etiquetaSeleccionada = etiquetaSeleccionada,
                    alCambiarEtiqueta = { etiquetaSeleccionada = it },
                    alTerminarFlujoViaje = {
                        pinIngresado = ""
                        errorPin = null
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
                    estaConectado = estaConectado,
                    alCambiarConexion = { estaConectado = it },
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

// =============================================================================
// PESTAÑA 1: INICIO Y FLUJO DE VIAJE EN CURSO (5 VISTAS DEL MOCKUP CONDUCTOR)
// =============================================================================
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
    val conductorActual = taxiViewModel.listaConductores.first()
    val viaje = taxiViewModel.viajeActual
    val destinoMapa = taxiViewModel.lugaresDisponibles.find { it.nombre == viaje?.destino }

    val gananciasHoy = taxiViewModel.historialViajes.sumOf { it.gananciaConductor }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        // 1. CABECERA SUPERIOR DEL CONDUCTOR (Como en el Mockup T Driver)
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
                        tint = NegroFondo,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Hola, ${conductorActual.nombre.substringBefore(" ")}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Blanco
                    )
                    Text(
                        text = "★ ${conductorActual.calificacion}  •  ${conductorActual.placas}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = AmarilloPrincipal
                    )
                }
            }

            // Pastilla de Ganancias acumuladas hoy (Mockup 1 Conductor)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NegroSuperficie)
                    .border(1.5.dp, AmarilloPrincipal, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Hoy: $${gananciasHoy.toInt()} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = AmarilloPrincipal
                )
            }
        }

        // 2. MAPA CON BANNER DE NAVEGACIÓN SUPERIOR CUANDO HAY RUTA ACTIVA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.44f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, GrisBordeOscuro, RoundedCornerShape(24.dp))
        ) {
            MapaInteractivoTaxi(
                conductores = taxiViewModel.listaConductores,
                destinoSeleccionado = destinoMapa,
                enViajeActivo = viaje != null
            )

            // Banner de dirección tipo GPS (Pantallas 3 y 4 del Mockup Conductor)
            if (viaje != null && (viaje.estado == EstadoViaje.ACEPTADO || viaje.estado == EstadoViaje.EN_CAMINO)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NegroFondo.copy(alpha = 0.94f))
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
                                "A 250m • Recoge al pasajero"
                            } else {
                                "A 300m • Da vuelta a la derecha"
                            },
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Blanco
                        )
                        Text(
                            text = if (viaje.estado == EstadoViaje.ACEPTADO) {
                                viaje.origen
                            } else {
                                "Hacia ${viaje.destino} (${viaje.distanciaKm} km)"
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

        // 3. PANEL INFERIOR DINÁMICO SEGÚN EL ESTADO DEL VIAJE
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.56f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(NegroSuperficie)
                .border(
                    width = 1.dp,
                    color = GrisBordeOscuro,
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
                    .background(GrisBordeOscuro)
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
            ) { estadoViajeActual ->
                Column(modifier = Modifier.fillMaxWidth()) {
            when {
                // -----------------------------------------------------------------
                // ESTADO 1: SIN VIAJE (Esperando solicitudes reales del Pasajero)
                // -----------------------------------------------------------------
                viaje == null -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bordeLuminosoActivo(activo = estaConectado, shape = RoundedCornerShape(50), grosorActivo = 1.8.dp, elevacionGlow = 12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(if (estaConectado) AmarilloPrincipal else NegroCapsula)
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
                                tint = if (estaConectado) NegroFondo else AmarilloPrincipal,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = if (estaConectado) "Conectado" else "Desconectado",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = if (estaConectado) NegroFondo else Blanco,
                                    maxLines = 1
                                )
                                Text(
                                    text = if (estaConectado) "Recibiendo viajes" else "Toca para activar",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = if (estaConectado) NegroFondo.copy(alpha = 0.8f) else GrisTexto,
                                    maxLines = 1
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (estaConectado) NegroFondo else AmarilloPrincipal)
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (estaConectado) "Pausar" else "Activar",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = if (estaConectado) AmarilloPrincipal else NegroFondo,
                                maxLines = 1
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(NegroCapsula)
                            .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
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
                                "Esperando viajes cercanos en Maravatío..."
                            } else {
                                "Conéctate para recibir solicitudes de pasajeros"
                            },
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Blanco,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Cuando un usuario solicite un taxi desde el perfil de Pasajero, aparecerá aquí automáticamente para que lo aceptes.",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                            color = GrisTexto,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // -----------------------------------------------------------------
                // ESTADO 2: ¡NUEVO VIAJE ASIGNADO! (Pantalla 2 del Mockup Conductor)
                // -----------------------------------------------------------------
                viaje.estado == EstadoViaje.SOLICITADO -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "¡Nuevo Viaje Asignado!",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = AmarilloPrincipal
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(NegroCapsula)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${viaje.distanciaKm} km",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Blanco
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tarjeta del monto total, método de pago y desglose 10% / 90%
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .bordeLuminosoActivo(activo = true, shape = RoundedCornerShape(16.dp), grosorActivo = 1.8.dp, elevacionGlow = 12.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(NegroCapsula)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$${viaje.montoTotal.toInt()}.00 MXN",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = AmarilloPrincipal
                            )
                            Text(
                                text = viaje.metodoPago.etiqueta,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = VerdeExito
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Tu ganancia neta (90%): $${viaje.gananciaConductor} MXN  •  App (10%): $${viaje.comisionApp} MXN",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = Blanco
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Punto de partida y Destino
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(NegroFondo)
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
                                Text("PUNTO DE PARTIDA", fontSize = 10.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = GrisTexto)
                                Text(viaje.origen, fontSize = 14.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = Blanco)
                            }
                        }
                        HorizontalDivider(color = GrisBordeOscuro)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = AmarilloPrincipal,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text("DESTINO", fontSize = 10.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = GrisTexto)
                                Text(viaje.destino, fontSize = 14.sp, fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = Blanco)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Botones Aceptar Viaje y Rechazar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { taxiViewModel.rechazarViajeActual() },
                            modifier = Modifier
                                .weight(0.38f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RojoError)
                        ) {
                            Text(
                                text = "Rechazar",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = { taxiViewModel.aceptarViajeComoConductor(conductorActual.id) },
                            modifier = Modifier
                                .weight(0.62f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmarilloPrincipal,
                                contentColor = NegroFondo
                            )
                        ) {
                            Text(
                                text = "Aceptar Viaje",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // -----------------------------------------------------------------
                // ESTADO 3: VALIDACIÓN DEL PIN DE 4 DÍGITOS (Pantalla 3 del Mockup)
                // -----------------------------------------------------------------
                viaje.estado == EstadoViaje.ACEPTADO -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pasajero: ${viaje.correoPasajero.substringBefore("@")}",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                                color = Blanco,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Ingresa el PIN del usuario para iniciar el viaje",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = GrisTexto
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Botón rápido para autocompletar el PIN del pasajero durante pruebas
                        TextButton(
                            onClick = { alCambiarPin(viaje.pinSeguridad) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PIN: ${viaje.pinSeguridad}",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                color = AmarilloPrincipal,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Las 4 casillas visuales del PIN (Como en el Mockup 3 del Conductor)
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
                                            Brush.verticalGradient(listOf(Color(0xFF2B2618), NegroCapsula))
                                        } else {
                                            Brush.verticalGradient(listOf(NegroCapsula, NegroCapsula))
                                        }
                                    )
                                    .border(
                                        width = if (tieneValor) 2.dp else 1.dp,
                                        brush = if (tieneValor) {
                                            Brush.linearGradient(listOf(AmarilloPrincipal, AmarilloSecundario))
                                        } else {
                                            Brush.linearGradient(listOf(GrisBordeOscuro, GrisBordeOscuro))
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
                                    color = if (tieneValor) AmarilloPrincipal else GrisTexto
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = pinIngresado,
                        onValueChange = alCambiarPin,
                        placeholder = {
                            Text("Escribe los 4 dígitos del PIN (${viaje.pinSeguridad})", color = GrisTexto)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Blanco
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = NegroCapsula,
                            unfocusedContainerColor = NegroCapsula,
                            focusedBorderColor = AmarilloPrincipal,
                            unfocusedBorderColor = GrisBordeOscuro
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
                        onClick = { alValidarPinEIniciar(viaje.pinSeguridad) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AmarilloPrincipal,
                            contentColor = NegroFondo
                        )
                    ) {
                        Icon(imageVector = Icons.Default.LockOpen, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Verificar PIN e Iniciar Viaje",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // -----------------------------------------------------------------
                // ESTADO 4: VIAJE EN CURSO + DESGLOSE COMISIÓN (Pantalla 4 Mockup)
                // -----------------------------------------------------------------
                viaje.estado == EstadoViaje.EN_CAMINO -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Viaje en curso",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = AmarilloPrincipal
                            )
                            Text(
                                text = viaje.destino,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Blanco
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
                                text = "Pago simulado OK",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = VerdeExito
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Desglose transparente: Monto total, 10% App y 90% Conductor
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(NegroCapsula)
                            .border(1.dp, GrisBordeOscuro, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Monto del trayecto (${viaje.distanciaKm} km):", fontFamily = Montserrat, fontSize = 13.sp, color = GrisTexto)
                            Text("$${viaje.montoTotal.toInt()}.00 MXN", fontFamily = Montserrat, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Blanco)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Comisión Taxi Seguro (10%):", fontFamily = Montserrat, fontSize = 13.sp, color = GrisTexto)
                            Text("-$${viaje.comisionApp} MXN", fontFamily = Montserrat, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = RojoError)
                        }
                        HorizontalDivider(color = GrisBordeOscuro)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Ganancia neta para ti (90%):", fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = Blanco)
                            Text("$${viaje.gananciaConductor} MXN", fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = AmarilloPrincipal)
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
                            contentColor = NegroFondo
                        )
                    ) {
                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Finalizar Viaje en Destino",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // -----------------------------------------------------------------
                // ESTADO 5: ¡VIAJE FINALIZADO! CALIFICA AL PASAJERO (Pantalla 5 Mockup)
                // -----------------------------------------------------------------
                viaje.estado == EstadoViaje.FINALIZADO -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "¡Viaje Finalizado!",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Blanco
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cobrado: $${viaje.montoTotal.toInt()}.00 MXN (${viaje.metodoPago.etiqueta}) • Tu 90%: $${viaje.gananciaConductor} MXN",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = AmarilloPrincipal,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Califica al pasajero",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Blanco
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

                        // Etiquetas rápidas del Mockup 5 (Puntual | Respetuoso | Muy amable)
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
                                        .background(if (activa) AmarilloPrincipal else NegroCapsula)
                                        .clickConRebote(escalaPresionado = 0.94f) { alCambiarEtiqueta(tag) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tag,
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = if (activa) NegroFondo else Blanco,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                taxiViewModel.calificarPasajero(estrellasPasajero)
                                taxiViewModel.cerrarViajeYGuardar()
                                alTerminarFlujoViaje()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmarilloPrincipal,
                                contentColor = NegroFondo
                            )
                        ) {
                            Text(
                                text = "Listo. Esperar siguiente viaje",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 2: SOLICITUDES ENTRANTES REALES
// =============================================================================
@Composable
private fun VistaSolicitudesConductor(
    taxiViewModel: TaxiViewModel,
    alIrAlMapa: () -> Unit
) {
    val viaje = taxiViewModel.viajeActual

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
            text = "Solicitudes",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = Blanco
        )
        Text(
            text = "Peticiones en tiempo real de pasajeros en Maravatío",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = GrisTexto
        )

        Spacer(modifier = Modifier.height(22.dp))

        if (viaje == null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NegroSuperficie)
                    .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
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
                    text = "Sin solicitudes pendientes",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = Blanco
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Pide un viaje desde la sesión de Pasajero y aparecerá aquí para aceptarlo.",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = GrisTexto,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NegroSuperficie)
                    .border(2.dp, AmarilloPrincipal, RoundedCornerShape(18.dp))
                    .padding(18.dp)
            ) {
                Text(
                    text = "Solicitud activa (${viaje.estado.name})",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Destino: ${viaje.destino}",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Blanco
                )
                Text(
                    text = "Origen: ${viaje.origen} • ${viaje.distanciaKm} km",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = GrisTexto
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tarifa: $${viaje.montoTotal.toInt()} MXN  |  Tu 90%: $${viaje.gananciaConductor} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = alIrAlMapa,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmarilloPrincipal,
                        contentColor = NegroFondo
                    )
                ) {
                    Text(
                        text = "Ver en el mapa y atender viaje",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 3: GANANCIAS Y DESGLOSE DEL 10% APP / 90% CONDUCTOR
// =============================================================================
@Composable
private fun VistaGananciasConductor(taxiViewModel: TaxiViewModel) {
    val totalBruto = taxiViewModel.historialViajes.sumOf { it.montoTotal }
    val totalComisionApp = taxiViewModel.historialViajes.sumOf { it.comisionApp }
    val totalNetoConductor = taxiViewModel.historialViajes.sumOf { it.gananciaConductor }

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
            text = "Ganancias",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = Blanco
        )
        Text(
            text = "Balance transparente (90% Conductor / 10% Taxi Seguro)",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = GrisTexto
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta Dorada de Ganancia Neta (90%)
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
                        colors = listOf(Blanco.copy(alpha = 0.6f), Color.Transparent)
                    ),
                    shape = RoundedCornerShape(22.dp)
                )
                .padding(20.dp)
        ) {
            Text(
                text = "GANANCIA NETA ACUMULADA (90%)",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                color = NegroFondo
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$${totalNetoConductor} MXN",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                color = NegroFondo
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cobrado: $${totalBruto.toInt()} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = NegroFondo,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Retención (10%): -$${totalComisionApp} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = NegroFondo,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Desglose por viaje realizado",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 17.sp,
            color = Blanco
        )

        Spacer(modifier = Modifier.height(10.dp))

        if (taxiViewModel.historialViajes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(NegroSuperficie)
                    .border(1.dp, GrisBordeOscuro, RoundedCornerShape(16.dp))
                    .padding(22.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Completa tu primer viaje para ver aquí el desglose del 10% y tu ganancia.",
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = GrisTexto,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            taxiViewModel.historialViajes.forEach { v ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(NegroSuperficie)
                        .border(1.dp, GrisBordeOscuro, RoundedCornerShape(16.dp))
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
                            color = Blanco,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "+$${v.gananciaConductor} MXN",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = AmarilloPrincipal,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Trayecto: $${v.montoTotal.toInt()} MXN (${v.metodoPago.etiqueta}) • Comisión 10%: -$${v.comisionApp} MXN",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = GrisTexto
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
    estaConectado: Boolean,
    alCambiarConexion: (Boolean) -> Unit,
    alCerrarSesion: () -> Unit
) {
    val conductor = taxiViewModel.listaConductores.first()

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
                    text = conductor.nombre,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Blanco
                )
                Text(
                    text = "Calificación: ★ ${conductor.calificacion} (${conductor.viajesCompletados} viajes)",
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
                    tint = NegroFondo,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // Datos del vehículo y estado ante el Administrador
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(NegroSuperficie)
                .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Datos de tu unidad registrada",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = AmarilloPrincipal
            )
            Text("Vehículo: ${conductor.modeloAuto}", fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Blanco)
            Text("Placas: ${conductor.placas}", fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Blanco)
            Text("Teléfono: ${conductor.telefono}", fontFamily = Montserrat, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = Blanco)
            HorizontalDivider(color = GrisBordeOscuro)
            Text(
                text = "Observación del Administrador:",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = GrisTexto
            )
            Text(
                text = conductor.observacionesAdmin,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = Blanco
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = alCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NegroSuperficie,
                contentColor = AmarilloPrincipal
            )
        ) {
            Icon(imageVector = Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Cambiar de usuario / Cerrar sesión",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}