package com.example.taxiseguro.pantallas.pasajero

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taxiseguro.componentes.BarraNavegacionOvalada
import com.example.taxiseguro.componentes.ItemBarraOvalada
import com.example.taxiseguro.componentes.MapaInteractivoTaxi
import com.example.taxiseguro.componentes.bordeLuminosoActivo
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.logica.AppLanguage
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.logica.ThemeMode
import com.example.taxiseguro.modelos.EstadoViaje
import com.example.taxiseguro.modelos.LugarMaravatio
import com.example.taxiseguro.modelos.MetodoPago
import com.example.taxiseguro.ui.theme.*
import kotlinx.coroutines.delay

private enum class PasoPanelMapa {
    COMPACTO_UBER,
    BUSCADOR_DESTINO,
    ELEGIR_CATEGORIA_Y_PAGO,
    TAXI_EN_CAMINO,
    CALIFICAR_CONDUCTOR
}

private data class CategoriaUnidad(
    val nombre: String,
    val descripcion: String,
    val tiempoLlegada: String,
    val factorPrecio: Double
)

@Composable
fun PantallaPasajero(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    val itemsNavegacion = remember(taxiViewModel.idiomaActual) {
        listOf(
            ItemBarraOvalada("inicio", taxiViewModel.tr("Inicio"), Icons.Default.Home),
            ItemBarraOvalada("opciones", taxiViewModel.tr("Opciones"), Icons.Default.Apps),
            ItemBarraOvalada("actividad", taxiViewModel.tr("Actividad"), Icons.Default.ReceiptLong),
            ItemBarraOvalada("cuenta", taxiViewModel.tr("Cuenta"), Icons.Default.Person)
        )
    }

    var pestanaActiva by remember { mutableStateOf("inicio") }
    var pasoMapa by remember { mutableStateOf(PasoPanelMapa.COMPACTO_UBER) }
    var mostrarCentroSeguridad by remember { mutableStateOf(false) }

    var textoBusqueda by remember { mutableStateOf("") }
    var destinoElegido by remember { mutableStateOf<LugarMaravatio?>(null) }

    val categoriasTaxi = remember(taxiViewModel.idiomaActual) {
        listOf(
            CategoriaUnidad(taxiViewModel.tr("Taxi Seguro"), taxiViewModel.tr("4 pasajeros • Más cercano"), taxiViewModel.tr("3 min"), 1.0),
            CategoriaUnidad(taxiViewModel.tr("Comfort"), taxiViewModel.tr("Autos recientes y amplios"), taxiViewModel.tr("5 min"), 1.35),
            CategoriaUnidad(taxiViewModel.tr("Taxi XL"), taxiViewModel.tr("Grupos o equipaje grande"), taxiViewModel.tr("7 min"), 1.65)
        )
    }
    var categoriaSeleccionada by remember { mutableStateOf(categoriasTaxi.first()) }
    var metodoPagoSeleccionado by remember { mutableStateOf(MetodoPago.TARJETA) }
    var estrellasCalificacion by remember { mutableIntStateOf(5) }

    val mostrarBarraOvalada = pestanaActiva != "inicio" || pasoMapa == PasoPanelMapa.COMPACTO_UBER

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
            label = "transicionPestanaPasajero"
        ) { tabActual ->
            when (tabActual) {
                "inicio" -> {
                    VistaInicioMapaUber(
                        taxiViewModel = taxiViewModel,
                        pasoMapa = pasoMapa,
                        alCambiarPaso = {
                            pasoMapa = it
                            if (it == PasoPanelMapa.COMPACTO_UBER) {
                                destinoElegido = null
                            }
                        },
                        textoBusqueda = textoBusqueda,
                        alCambiarBusqueda = { textoBusqueda = it },
                        destinoElegido = destinoElegido,
                        alElegirDestino = { lugar ->
                            destinoElegido = lugar
                            pasoMapa = PasoPanelMapa.ELEGIR_CATEGORIA_Y_PAGO
                        },
                        categorias = categoriasTaxi,
                        categoriaSeleccionada = categoriaSeleccionada,
                        alSeleccionarCategoria = { categoriaSeleccionada = it },
                        metodoPago = metodoPagoSeleccionado,
                        alCambiarMetodoPago = { metodoPagoSeleccionado = it },
                        estrellas = estrellasCalificacion,
                        alCambiarEstrellas = { estrellasCalificacion = it },
                        alAbrirCentroSeguridad = { mostrarCentroSeguridad = true }
                    )
                }

                "opciones" -> {
                    VistaOpcionesUber(
                        taxiViewModel = taxiViewModel,
                        alSeleccionarServicio = {
                            pestanaActiva = "inicio"
                            pasoMapa = PasoPanelMapa.BUSCADOR_DESTINO
                        }
                    )
                }

                "actividad" -> {
                    VistaActividadUber(taxiViewModel = taxiViewModel)
                }

                "cuenta" -> {
                    VistaCuentaUber(
                        taxiViewModel = taxiViewModel,
                        alAbrirSeguridad = { mostrarCentroSeguridad = true },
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

        if (mostrarCentroSeguridad) {
            DialogoCentroSeguridad(
                taxiViewModel = taxiViewModel,
                alCerrar = { mostrarCentroSeguridad = false }
            )
        }
    }
}

@Composable
private fun VistaInicioMapaUber(
    taxiViewModel: TaxiViewModel,
    pasoMapa: PasoPanelMapa,
    alCambiarPaso: (PasoPanelMapa) -> Unit,
    textoBusqueda: String,
    alCambiarBusqueda: (String) -> Unit,
    destinoElegido: LugarMaravatio?,
    alElegirDestino: (LugarMaravatio) -> Unit,
    categorias: List<CategoriaUnidad>,
    categoriaSeleccionada: CategoriaUnidad,
    alSeleccionarCategoria: (CategoriaUnidad) -> Unit,
    metodoPago: MetodoPago,
    alCambiarMetodoPago: (MetodoPago) -> Unit,
    estrellas: Int,
    alCambiarEstrellas: (Int) -> Unit,
    alAbrirCentroSeguridad: () -> Unit
) {
    val lugares = taxiViewModel.lugaresDisponibles
    val viajeActual = taxiViewModel.viajeActual

    var segundosLlegada by remember(viajeActual?.id, viajeActual?.estado) { mutableIntStateOf(3) }
    var taxiEnPuerta by remember(viajeActual?.id, viajeActual?.estado) { mutableStateOf(false) }

    // Simulación rápida de 4 segundos cuando el conductor acepta el viaje
    LaunchedEffect(viajeActual?.id, viajeActual?.estado) {
        if (viajeActual?.estado == EstadoViaje.ACEPTADO) {
            taxiEnPuerta = false
            segundosLlegada = 3
            delay(1300)
            segundosLlegada = 2
            delay(1300)
            segundosLlegada = 1
            delay(1400)
            segundosLlegada = 0
            taxiEnPuerta = true
        } else {
            taxiEnPuerta = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = taxiViewModel.tr("Taxi Seguro"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = AmarilloPrincipal,
                maxLines = 1
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AmarilloPrincipal)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = taxiViewModel.tr("Maravatío, Mich."),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.2.dp, AmarilloPrincipal, CircleShape)
                        .clickable { taxiViewModel.cambiarIdioma() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = "Idioma",
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (pasoMapa == PasoPanelMapa.COMPACTO_UBER) 0.45f else 0.36f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
        ) {
            MapaInteractivoTaxi(
                conductores = taxiViewModel.listaConductores,
                destinoSeleccionado = destinoElegido,
                enViajeActivo = pasoMapa == PasoPanelMapa.TAXI_EN_CAMINO
            )

            // Tarjeta emergente cuando el conductor acepta el viaje
            if (pasoMapa == PasoPanelMapa.TAXI_EN_CAMINO &&
                (viajeActual?.estado == EstadoViaje.ACEPTADO || viajeActual?.estado == EstadoViaje.EN_CAMINO)
            ) {
                val esLlegada = viajeActual?.estado == EstadoViaje.ACEPTADO && taxiEnPuerta
                val colorBorde = if (esLlegada) VerdeExito else AmarilloPrincipal
                val conductorInfo = taxiViewModel.listaConductores.firstOrNull()

                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.96f))
                        .border(2.dp, colorBorde, RoundedCornerShape(16.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colorBorde),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (esLlegada) Icons.Default.CheckCircle else Icons.Default.LocalTaxi,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                viajeActual?.estado == EstadoViaje.EN_CAMINO -> taxiViewModel.tr("En ruta hacia tu destino")
                                esLlegada -> taxiViewModel.tr("¡Tu taxi está afuera!")
                                else -> "${taxiViewModel.tr("Conductor en camino • ")}$segundosLlegada min"
                            },
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = if (esLlegada) VerdeExito else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${viajeActual?.conductorNombre ?: "Carlos Hernández"} • ${conductorInfo?.placas ?: "A-432-LBC"}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (viajeActual?.estado == EstadoViaje.ACEPTADO) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(colorBorde.copy(alpha = 0.18f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "PIN ${viajeActual.pinSeguridad}",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = colorBorde
                            )
                        }
                    }
                }
            }

            if (pasoMapa != PasoPanelMapa.COMPACTO_UBER && pasoMapa != PasoPanelMapa.TAXI_EN_CAMINO) {
                IconButton(
                    onClick = {
                        when (pasoMapa) {
                            PasoPanelMapa.BUSCADOR_DESTINO -> alCambiarPaso(PasoPanelMapa.COMPACTO_UBER)
                            PasoPanelMapa.ELEGIR_CATEGORIA_Y_PAGO -> alCambiarPaso(PasoPanelMapa.BUSCADOR_DESTINO)
                            else -> alCambiarPaso(PasoPanelMapa.COMPACTO_UBER)
                        }
                    },
                    modifier = Modifier
                        .padding(12.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                        .border(1.2.dp, AmarilloPrincipal, CircleShape)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = taxiViewModel.tr("Volver"),
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (pasoMapa != PasoPanelMapa.TAXI_EN_CAMINO || viajeActual?.estado == EstadoViaje.SOLICITADO) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                        .border(1.2.dp, AmarilloPrincipal, RoundedCornerShape(50))
                        .clickable { alAbrirCentroSeguridad() }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = taxiViewModel.tr("Seguridad"),
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = taxiViewModel.tr("Seguridad"),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (pasoMapa == PasoPanelMapa.COMPACTO_UBER) 0.55f else 0.64f)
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
                .padding(
                    bottom = if (pasoMapa == PasoPanelMapa.COMPACTO_UBER) 88.dp else 24.dp
                )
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
                targetState = pasoMapa,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(250)) + slideInVertically { it / 8 })
                        .togetherWith(fadeOut(animationSpec = tween(180)))
                },
                label = "transicionPanelPasajero"
            ) { estadoPaso ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    when (estadoPaso) {
                        PasoPanelMapa.COMPACTO_UBER -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .bordeLuminosoActivo(activo = true, shape = RoundedCornerShape(50), grosorActivo = 1.6.dp, elevacionGlow = 10.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickConRebote(escalaPresionado = 0.97f) { alCambiarPaso(PasoPanelMapa.BUSCADOR_DESTINO) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = taxiViewModel.tr("Buscar"),
                                        tint = AmarilloPrincipal,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = taxiViewModel.tr("¿A dónde vas?"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = AmarilloPrincipal,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = taxiViewModel.tr("Ahora"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            lugares.take(2).forEach { lugar ->
                                val latOrigen = 19.8925
                                val lonOrigen = -100.4428
                                val distReal = taxiViewModel.calcularDistanciaKm(latOrigen, lonOrigen, lugar.latitud, lugar.longitud)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { alElegirDestino(lugar) }
                                        .padding(vertical = 9.dp, horizontal = 6.dp),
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
                                            imageVector = Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = AmarilloPrincipal,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = taxiViewModel.tr(lugar.nombre),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${lugar.direccion} • $distReal km",
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            colors = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.background)
                                        )
                                    )
                                    .border(1.dp, AmarilloPrincipal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                    .clickable { alAbrirCentroSeguridad() }
                                    .padding(16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = taxiViewModel.tr("Viaja con tranquilidad"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = taxiViewModel.tr("Código PIN, compartir viaje y línea de emergencia en Maravatío"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(AmarilloPrincipal),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }

                        PasoPanelMapa.BUSCADOR_DESTINO -> {
                            Text(
                                text = taxiViewModel.tr("Planifica tu viaje"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = textoBusqueda,
                                onValueChange = alCambiarBusqueda,
                                placeholder = {
                                    Text(
                                        text = taxiViewModel.tr("¿A dónde vas en Maravatío?"),
                                        fontFamily = Montserrat,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Place,
                                        contentDescription = null,
                                        tint = AmarilloPrincipal
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    focusedBorderColor = AmarilloPrincipal,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = taxiViewModel.tr("Destinos sugeridos para trazar ruta"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = AmarilloPrincipal
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            val filtrados = lugares.filter {
                                it.nombre.contains(textoBusqueda, ignoreCase = true) ||
                                        it.direccion.contains(textoBusqueda, ignoreCase = true)
                            }

                            filtrados.forEach { lugar ->
                                val latOrigen = 19.8925
                                val lonOrigen = -100.4428
                                val distReal = taxiViewModel.calcularDistanciaKm(latOrigen, lonOrigen, lugar.latitud, lugar.longitud)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { alElegirDestino(lugar) }
                                        .padding(vertical = 10.dp, horizontal = 8.dp),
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
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = AmarilloPrincipal
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = taxiViewModel.tr(lugar.nombre),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = lugar.direccion,
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "$distReal km",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = AmarilloPrincipal
                                    )
                                }
                            }
                        }

                        PasoPanelMapa.ELEGIR_CATEGORIA_Y_PAGO -> {
                            val destino = destinoElegido ?: lugares.first()
                            val latOrigen = 19.8925
                            val lonOrigen = -100.4428
                            val distanciaReal = taxiViewModel.calcularDistanciaKm(latOrigen, lonOrigen, destino.latitud, destino.longitud)

                            Text(
                                text = taxiViewModel.tr("Elige cómo viajar"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${taxiViewModel.tr("Ruta hacia ")}${taxiViewModel.tr(destino.nombre)} ($distanciaReal km)",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            categorias.forEach { cat ->
                                val seleccionada = cat.nombre == categoriaSeleccionada.nombre
                                val precioCalculado = taxiViewModel.calcularTarifa(distanciaReal, cat.factorPrecio)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .then(
                                            if (seleccionada) {
                                                Modifier.shadow(
                                                    elevation = 10.dp,
                                                    shape = RoundedCornerShape(14.dp),
                                                    ambientColor = AmarilloPrincipal.copy(alpha = 0.25f),
                                                    spotColor = AmarilloPrincipal.copy(alpha = 0.45f)
                                                )
                                            } else Modifier
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            brush = if (seleccionada) {
                                                Brush.horizontalGradient(
                                                    colors = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface)
                                                )
                                            } else {
                                                Brush.horizontalGradient(
                                                    colors = listOf(MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background)
                                                )
                                            }
                                        )
                                        .border(
                                            width = if (seleccionada) 2.dp else 1.dp,
                                            brush = if (seleccionada) {
                                                Brush.linearGradient(
                                                    colors = listOf(AmarilloPrincipal, AmarilloSecundario, AmarilloPrincipal.copy(alpha = 0.45f))
                                                )
                                            } else {
                                                Brush.linearGradient(colors = listOf(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.outlineVariant))
                                            },
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickConRebote(escalaPresionado = 0.97f) { alSeleccionarCategoria(cat) }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalTaxi,
                                        contentDescription = cat.nombre,
                                        tint = AmarilloPrincipal,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${cat.nombre} • ${cat.tiempoLlegada}",
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = cat.descripcion,
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "$${precioCalculado.toInt()} MXN",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = AmarilloPrincipal
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = taxiViewModel.tr("Método de pago"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MetodoPago.entries.forEach { metodo ->
                                    val activo = metodo == metodoPago
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .bordeLuminosoActivo(activo = activo, shape = RoundedCornerShape(10.dp), grosorActivo = 1.5.dp, elevacionGlow = 8.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (activo) AmarilloPrincipal else MaterialTheme.colorScheme.surfaceVariant)
                                            .clickConRebote(escalaPresionado = 0.95f) { alCambiarMetodoPago(metodo) }
                                            .padding(vertical = 10.dp, horizontal = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = taxiViewModel.tr(metodo.etiqueta),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            val montoFinal = taxiViewModel.calcularTarifa(
                                distanciaReal,
                                categoriaSeleccionada.factorPrecio
                            )

                            Button(
                                onClick = {
                                    taxiViewModel.solicitarViaje(
                                        origen = "Av. Leona Vicario, Maravatío",
                                        destino = destino.nombre,
                                        categoriaTaxi = categoriaSeleccionada.nombre,
                                        distanciaKm = distanciaReal,
                                        montoTotal = montoFinal,
                                        metodoPago = metodoPago
                                    )
                                    alCambiarPaso(PasoPanelMapa.TAXI_EN_CAMINO)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmarilloPrincipal,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(
                                    text = "${taxiViewModel.tr("Confirmar ")}${categoriaSeleccionada.nombre} • $${montoFinal.toInt()} MXN",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        PasoPanelMapa.TAXI_EN_CAMINO -> {
                            val viaje = taxiViewModel.viajeActual
                            val conductorDemo = taxiViewModel.listaConductores.firstOrNull()
                            val esperandoAceptacion = viaje == null || viaje.estado == EstadoViaje.SOLICITADO

                            // Escuchamos cambios en tiempo real cuando ya tenemos el ID del documento
                            LaunchedEffect(viaje?.id) {
                                viaje?.id?.let { id ->
                                    if (id.isNotBlank()) {
                                        taxiViewModel.escucharViajeActual(id)
                                    }
                                }
                            }

                            // Transición automática cuando el conductor finaliza el viaje en su teléfono
                            LaunchedEffect(viaje?.estado) {
                                if (viaje?.estado == EstadoViaje.FINALIZADO) {
                                    alCambiarPaso(PasoPanelMapa.CALIFICAR_CONDUCTOR)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = when {
                                            viaje?.estado == EstadoViaje.ACEPTADO && taxiEnPuerta -> taxiViewModel.tr("¡Tu taxi está afuera!")
                                            viaje?.estado == EstadoViaje.ACEPTADO -> taxiViewModel.tr("¡Tu taxi está en camino!")
                                            viaje?.estado == EstadoViaje.EN_CAMINO -> taxiViewModel.tr("Viaje en curso")
                                            else -> taxiViewModel.tr("Solicitando unidad...")
                                        },
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = if (viaje?.estado == EstadoViaje.ACEPTADO && taxiEnPuerta) VerdeExito else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when {
                                            viaje?.estado == EstadoViaje.ACEPTADO && taxiEnPuerta -> taxiViewModel.tr("La unidad llegó a tu ubicación • Muestra tu PIN")
                                            viaje?.estado == EstadoViaje.ACEPTADO -> "${taxiViewModel.tr("Llega en aproximadamente ")}$segundosLlegada min"
                                            viaje?.estado == EstadoViaje.EN_CAMINO -> "${taxiViewModel.tr("Rumbo a ")}${viaje.destino}"
                                            else -> taxiViewModel.tr("Buscando conductor cercano en Maravatío...")
                                        },
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = if (viaje?.estado == EstadoViaje.ACEPTADO && taxiEnPuerta) VerdeExito else AmarilloPrincipal
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    modifier = Modifier
                                        .shadow(
                                            elevation = 14.dp,
                                            shape = RoundedCornerShape(14.dp),
                                            ambientColor = AmarilloPrincipal.copy(alpha = 0.35f),
                                            spotColor = AmarilloPrincipal.copy(alpha = 0.55f)
                                        )
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            brush = Brush.verticalGradient(
                                                colors = listOf(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.surface)
                                            )
                                        )
                                        .border(
                                            width = 1.5.dp,
                                            brush = Brush.linearGradient(
                                                colors = listOf(AmarilloPrincipal, AmarilloSecundario, AmarilloPrincipal.copy(alpha = 0.4f))
                                            ),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = taxiViewModel.tr("PIN DE VIAJE"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = viaje?.pinSeguridad ?: "----",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = AmarilloPrincipal
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            if (esperandoAceptacion) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        color = AmarilloPrincipal,
                                        modifier = Modifier.size(32.dp),
                                        strokeWidth = 3.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = taxiViewModel.tr("Esperando confirmación"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = taxiViewModel.tr("Tu solicitud ya está visible para los conductores conectados."),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                val nombreMostrar = viaje?.conductorNombre?.takeIf {
                                    it.isNotBlank() && it != "ninguno" && it != "Buscando conductor..."
                                } ?: conductorDemo?.nombre ?: "Conductor Verificado"

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .clip(CircleShape)
                                            .background(AmarilloPrincipal),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = nombreMostrar,
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = conductorDemo?.modeloAuto ?: "Unidad Taxi Seguro",
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${taxiViewModel.tr("Placas: ")}${conductorDemo?.placas ?: "A-432-LBC"}  •  ★ ${conductorDemo?.calificacion ?: 4.9}",
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = AmarilloPrincipal
                                        )
                                    }
                                }
                            }

                            // 💬 MENSAJE RÁPIDO EN VIVO Y CHIPS DE 1 TOQUE
                            if (!viaje?.mensajeRapido.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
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

                            if (viaje?.estado == EstadoViaje.ACEPTADO) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Ya voy saliendo", "Estoy en la esquina", "Traigo chamarra negra").forEach { msg ->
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
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.background)
                                    .border(1.dp, VerdeExito.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = VerdeExito
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "${taxiViewModel.tr("Total del viaje: ")}$${viaje?.montoTotal?.toInt() ?: 65} MXN • ${taxiViewModel.tr(viaje?.metodoPago?.etiqueta ?: "Efectivo")}",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            // 🚨 BOTÓN DE PÁNICO SOS EN TIEMPO REAL DURANTE EL TRAYECTO
                            if (viaje?.estado == EstadoViaje.EN_CAMINO) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { taxiViewModel.activarAlertaSOS(true) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RojoError,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(imageVector = Icons.Default.Warning, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (viaje.alertaSOS) {
                                            taxiViewModel.tr("🚨 ALERTA SOS ACTIVA EN CENTRAL")
                                        } else {
                                            taxiViewModel.tr("BOTÓN DE PÁNICO SOS")
                                        },
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedButton(
                                onClick = {
                                    taxiViewModel.cancelarViajeActual()
                                    alCambiarPaso(PasoPanelMapa.COMPACTO_UBER)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                Text(
                                    text = taxiViewModel.tr("Cancelar viaje"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        PasoPanelMapa.CALIFICAR_CONDUCTOR -> {
                            val viaje = taxiViewModel.viajeActual
                            val yaCalificoConductor = taxiViewModel.conductorCalifico

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = taxiViewModel.tr("¡Viaje finalizado!"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = taxiViewModel.tr("Total pagado: ") + "$${viaje?.montoTotal?.toInt() ?: 65}.00 MXN (${taxiViewModel.tr(viaje?.metodoPago?.etiqueta ?: "")})",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = AmarilloPrincipal
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                if (!yaCalificoConductor) {
                                    // FASE 1: Esperando a que el conductor califique primero en su dispositivo
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .border(1.dp, AmarilloPrincipal.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        CircularProgressIndicator(
                                            color = AmarilloPrincipal,
                                            modifier = Modifier.size(30.dp),
                                            strokeWidth = 3.dp
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = taxiViewModel.tr("Esperando calificación del conductor..."),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = taxiViewModel.tr("En cuanto el conductor envíe su evaluación, podrás calificar tu experiencia."),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    // FASE 2: El conductor ya calificó -> Se desbloquea la calificación del pasajero
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(VerdeExito.copy(alpha = 0.16f))
                                            .border(1.dp, VerdeExito, RoundedCornerShape(50))
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "${taxiViewModel.tr("El conductor te calificó con ")}${viaje?.calificacionAlPasajero ?: 5} ★",
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = VerdeExito
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(
                                        text = taxiViewModel.tr("¿Cómo fue tu viaje con ") + "${viaje?.conductorNombre ?: taxiViewModel.tr("tu conductor")}?",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(10.dp))

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        for (i in 1..5) {
                                            IconButton(onClick = { alCambiarEstrellas(i) }) {
                                                Icon(
                                                    imageVector = if (i <= estrellas) Icons.Default.Star else Icons.Default.StarBorder,
                                                    contentDescription = "$i estrellas",
                                                    tint = AmarilloPrincipal,
                                                    modifier = Modifier.size(36.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            taxiViewModel.calificarConductor(estrellas)
                                            taxiViewModel.cerrarViajeYGuardar()
                                            alCambiarPaso(PasoPanelMapa.COMPACTO_UBER)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = AmarilloPrincipal,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    ) {
                                        Text(
                                            text = taxiViewModel.tr("Enviar calificación y terminar"),
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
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
}

@Composable
private fun VistaOpcionesUber(
    taxiViewModel: TaxiViewModel,
    alSeleccionarServicio: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 96.dp)
    ) {
        Text(
            text = taxiViewModel.tr("Opciones de servicio"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = taxiViewModel.tr("Servicios disponibles en Maravatío de Ocampo"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaOpcionServicio(
                titulo = taxiViewModel.tr("Viaje"),
                subtitulo = taxiViewModel.tr("Taxi inmediato"),
                icono = Icons.Default.LocalTaxi,
                modifier = Modifier.weight(1f),
                alClick = alSeleccionarServicio
            )
            TarjetaOpcionServicio(
                titulo = taxiViewModel.tr("Envíos"),
                subtitulo = taxiViewModel.tr("Paquetería local"),
                icono = Icons.Default.Inventory2,
                modifier = Modifier.weight(1f),
                alClick = alSeleccionarServicio
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TarjetaOpcionServicio(
                titulo = taxiViewModel.tr("Reserva"),
                subtitulo = taxiViewModel.tr("Agenda tu hora"),
                icono = Icons.Default.EventAvailable,
                modifier = Modifier.weight(1f),
                alClick = alSeleccionarServicio
            )
            TarjetaOpcionServicio(
                titulo = taxiViewModel.tr("Interurbano"),
                subtitulo = taxiViewModel.tr("A Morelia / Zitácuaro"),
                icono = Icons.Default.Commute,
                modifier = Modifier.weight(1f),
                alClick = alSeleccionarServicio
            )
        }
    }
}

@Composable
private fun TarjetaOpcionServicio(
    titulo: String,
    subtitulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    alClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp))
            .clickable { alClick() }
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = titulo,
                tint = AmarilloPrincipal,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = titulo,
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitulo,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun VistaActividadUber(taxiViewModel: TaxiViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 96.dp)
    ) {
        Text(
            text = taxiViewModel.tr("Actividad"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 24.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = taxiViewModel.tr("Historial de tus viajes y pagos"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

        if (taxiViewModel.historialViajes.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = taxiViewModel.tr("Aún no tienes viajes finalizados"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = taxiViewModel.tr("Cuando completes tu primer recorrido en Maravatío, aparecerá aquí con su recibo."),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            taxiViewModel.historialViajes.forEach { viaje ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = taxiViewModel.tr(viaje.destino),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$${viaje.montoTotal.toInt()} MXN",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = AmarilloPrincipal
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${taxiViewModel.tr("Conductor: ")}${viaje.conductorNombre} • ${taxiViewModel.tr(viaje.metodoPago.etiqueta)}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${taxiViewModel.tr("Calificación al conductor: ")}${"★".repeat(viaje.calificacionAlConductor ?: 5)}  •  ${taxiViewModel.tr("Tu calificación: ")}${viaje.calificacionAlPasajero ?: 5} ★",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = AmarilloPrincipal
                    )
                }
            }
        }
    }
}

@Composable
private fun VistaCuentaUber(
    taxiViewModel: TaxiViewModel,
    alAbrirSeguridad: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 96.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(AmarilloPrincipal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = taxiViewModel.usuarioActual?.nombre ?: taxiViewModel.tr("Pasajero Taxi Seguro"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = taxiViewModel.usuarioActualCorreo,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = taxiViewModel.tr("★ 4.95 • Pasajero Verificado"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = AmarilloPrincipal
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Selector de Tema (Apariencia)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = taxiViewModel.tr("Apariencia"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val opcionesTema = listOf(
                    ThemeMode.SYSTEM to taxiViewModel.tr("Sistema"),
                    ThemeMode.LIGHT to taxiViewModel.tr("Claro"),
                    ThemeMode.DARK to taxiViewModel.tr("Oscuro")
                )
                opcionesTema.forEach { (modo, etiqueta) ->
                    val activo = taxiViewModel.themeMode == modo
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (activo) AmarilloPrincipal else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { taxiViewModel.cambiarTema(modo) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = etiqueta,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Selector de Idioma
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Language,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = taxiViewModel.tr("Idioma"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val opcionesIdioma = listOf(
                    AppLanguage.ESPANOL to "Español",
                    AppLanguage.ENGLISH to "English"
                )
                opcionesIdioma.forEach { (lang, etiqueta) ->
                    val activo = taxiViewModel.idiomaActual == lang
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (activo) AmarilloPrincipal else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { if (!activo) taxiViewModel.cambiarIdioma() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = etiqueta,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FilaCuentaItem(
            icono = Icons.Default.Shield,
            titulo = taxiViewModel.tr("Centro de Seguridad"),
            subtitulo = taxiViewModel.tr("PIN de viaje, reportes en vivo y 911"),
            alClick = alAbrirSeguridad
        )
        FilaCuentaItem(
            icono = Icons.Default.CreditCard,
            titulo = taxiViewModel.tr("Métodos de pago"),
            subtitulo = taxiViewModel.tr("Tarjeta terminación •••• 4521, Efectivo y SPEI"),
            alClick = {}
        )
        FilaCuentaItem(
            icono = Icons.Default.HelpOutline,
            titulo = taxiViewModel.tr("Ayuda y soporte"),
            subtitulo = taxiViewModel.tr("Atención 24/7 en Maravatío, Mich."),
            alClick = alAbrirSeguridad
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = alCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RojoError.copy(alpha = 0.16f),
                contentColor = RojoError
            )
        ) {
            Icon(imageVector = Icons.Default.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = taxiViewModel.tr("Cerrar sesión"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
private fun FilaCuentaItem(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    titulo: String,
    subtitulo: String,
    alClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            .clickable { alClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = titulo,
            tint = AmarilloPrincipal,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitulo,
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
}

@Composable
private fun DialogoCentroSeguridad(
    taxiViewModel: TaxiViewModel,
    alCerrar: () -> Unit
) {
    var estadoMensaje by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = alCerrar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = taxiViewModel.tr("Centro de Seguridad"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        text = {
            Column {
                Text(
                    text = taxiViewModel.tr("Herramientas activas durante tu viaje en Maravatío:"),
                    fontFamily = Montserrat,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { estadoMensaje = taxiViewModel.tr("Ubicación en tiempo real compartida con tus contactos.") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant, contentColor = AmarilloPrincipal)
                ) {
                    Text(taxiViewModel.tr("Compartir mi viaje en tiempo real"), fontFamily = Montserrat, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        taxiViewModel.enviarReporteProblema(
                            motivo = "Incidencia reportada por pasajero",
                            conductor = taxiViewModel.viajeActual?.conductorNombre ?: "Unidad Maravatío",
                            desc = "Reporte enviado desde el Centro de Seguridad del pasajero."
                        )
                        estadoMensaje = taxiViewModel.tr("Reporte enviado en tiempo real al Administrador.")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(taxiViewModel.tr("Enviar reporte al Administrador"), fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = AmarilloPrincipal)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        taxiViewModel.activarAlertaSOS(true)
                        if (taxiViewModel.viajeActual == null) {
                            taxiViewModel.enviarReporteProblema(
                                motivo = "🚨 ALERTA SOS EN VIVO",
                                conductor = "Unidad Maravatío",
                                desc = "El pasajero activó emergencia 911 desde el Centro de Seguridad."
                            )
                        }
                        estadoMensaje = taxiViewModel.tr("Alerta SOS enviada a central 911 y Administrador.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = RojoError, contentColor = Color.White)
                ) {
                    Text(taxiViewModel.tr("🚨 Activar Alerta SOS / 911"), fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
                }
                if (estadoMensaje.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = estadoMensaje,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = VerdeExito
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = alCerrar) {
                Text(taxiViewModel.tr("Cerrar"), fontFamily = Montserrat, fontWeight = FontWeight.Bold, color = AmarilloPrincipal)
            }
        }
    )
}