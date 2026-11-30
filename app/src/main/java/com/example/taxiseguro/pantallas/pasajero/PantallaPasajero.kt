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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.imePadding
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
import com.example.taxiseguro.componentes.bordeLuminosoActivo
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.componentes.ItemBarraOvalada
import com.example.taxiseguro.componentes.MapaInteractivoTaxi
import com.example.taxiseguro.logica.AppLanguage
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.logica.ThemeMode // IMPORTANTE: Asegúrate de importar tu enum
import com.example.taxiseguro.modelos.EstadoViaje
import com.example.taxiseguro.modelos.LugarMaravatio
import com.example.taxiseguro.modelos.MetodoPago
import com.example.taxiseguro.ui.theme.*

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

            if (pasoMapa != PasoPanelMapa.COMPACTO_UBER) {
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

                            taxiViewModel.lugaresDisponibles.take(2).forEach { lugar ->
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

                            val filtrados = taxiViewModel.lugaresDisponibles.filter {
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
                            val destino = destinoElegido ?: taxiViewModel.lugaresDisponibles.first()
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
                            val conductor = viaje?.conductorAsignado ?: taxiViewModel.listaConductores.first()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (viaje?.estado == EstadoViaje.SOLICITADO) {
                                            taxiViewModel.tr("Solicitando unidad...")
                                        } else {
                                            taxiViewModel.tr("Tu taxi está en camino")
                                        },
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = taxiViewModel.tr("Llegada estimada en 3 minutos"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = AmarilloPrincipal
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
                                        text = viaje?.pinSeguridad ?: "2748",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp,
                                        color = AmarilloPrincipal
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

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
                                        text = conductor.nombre,
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = conductor.modeloAuto,
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${taxiViewModel.tr("Placas: ")}${conductor.placas}  •  ★ ${conductor.calificacion}",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = AmarilloPrincipal
                                    )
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
                                    text = "${taxiViewModel.tr("Pago simulado (")}$${viaje?.montoTotal?.toInt() ?: 65} MXN) ${taxiViewModel.tr("con")} ${taxiViewModel.tr(viaje?.metodoPago?.etiqueta ?: "Efectivo")}",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Button(
                                onClick = {
                                    taxiViewModel.finalizarViaje()
                                    alCambiarPaso(PasoPanelMapa.CALIFICAR_CONDUCTOR)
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
                                    text = taxiViewModel.tr("Simular llegada al destino y calificar"),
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

                            if (!taxiViewModel.conductorCalifico) {
                                // --- PANTALLA DE ESPERA: EL CONDUCTOR AÚN NO CALIFICA ---
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = AmarilloPrincipal)
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = taxiViewModel.tr("Esperando a que el conductor finalice el viaje..."),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign



                                            .Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = taxiViewModel.tr("Podrás calificar en cuanto el conductor cierre la ruta."),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            } else {
                                // --- PANTALLA DE CALIFICACIÓN PARA EL PASAJERO ---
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

                                    Text(
                                        text = taxiViewModel.tr("¿Cómo fue tu viaje con ") + "${viaje?.conductorAsignado?.nombre ?: taxiViewModel.tr("tu conductor")}?",
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = MaterialTheme.colorScheme.onSurface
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
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 20.dp)
            .padding(bottom = 95.dp)
    ) {
        Text(
            text = taxiViewModel.tr("Opciones"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = taxiViewModel.tr("Obtén de todo, vayas a donde vayas en Maravatío"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(22.dp))

        val servicios = listOf(
            Triple("Viaje inmediato", "Taxis verificados", "Popular"),
            Triple("Reserva programada", "Aparta tu taxi con tiempo", "Oferta"),
            Triple("Envío de paquetes", "Entregas locales seguras", "Rápido"),
            Triple("Viaje familiar XL", "Unidades para más pasajeros", "Grupos")
        )

        servicios.forEach { (titulo, subtitulo, etiqueta) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .clickable { alSeleccionarServicio() }
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AmarilloPrincipal)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = taxiViewModel.tr(etiqueta),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = taxiViewModel.tr(titulo),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = taxiViewModel.tr(subtitulo),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Default.LocalTaxi,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(38.dp)
                )
            }
        }
    }
}

@Composable
private fun VistaActividadUber(taxiViewModel: TaxiViewModel) {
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
            text = taxiViewModel.tr("Actividad"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = taxiViewModel.tr("Tus viajes realizados y comprobantes de pago"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (taxiViewModel.historialViajes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = taxiViewModel.tr("Aún no tienes viajes finalizados en esta sesión."),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            taxiViewModel.historialViajes.forEach { viaje ->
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = taxiViewModel.tr(viaje.destino),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$${viaje.montoTotal.toInt()} MXN",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = AmarilloPrincipal
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${taxiViewModel.tr(viaje.categoriaTaxi)} • ${taxiViewModel.tr(viaje.metodoPago.etiqueta)}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${taxiViewModel.tr("Conductor: ")}${viaje.conductorAsignado?.nombre ?: "Asignado"} • ${taxiViewModel.tr("Calificación: ")}★ ${viaje.calificacionAlConductor ?: 5}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = AmarilloPrincipal
                    )
                }
            }
        }
    }
}

private enum class SubVistaCuenta {
    MENU_PRINCIPAL,
    BILLETERA,
    REPORTAR_PROBLEMA
}

@Composable
private fun VistaCuentaUber(
    taxiViewModel: TaxiViewModel,
    alAbrirSeguridad: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    var subVistaActual by remember { mutableStateOf(SubVistaCuenta.MENU_PRINCIPAL) }
    var mostrarDialogoLugares by remember { mutableStateOf(false) }
    var mostrarDialogoPerfil by remember { mutableStateOf(false) }

    // NUEVA VARIABLE PARA EL MENÚ DE TEMA
    var mostrarMenuTema by remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = subVistaActual,
        transitionSpec = {
            (fadeIn(animationSpec = tween(240)) + slideInVertically { it / 12 })
                .togetherWith(fadeOut(animationSpec = tween(180)))
        },
        label = "transicionSubVistaCuenta"
    ) { vistaCuenta ->
        when (vistaCuenta) {
            SubVistaCuenta.MENU_PRINCIPAL -> {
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
                                text = taxiViewModel.usuarioActual?.nombre ?: "Omar Soto",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = taxiViewModel.usuarioActualCorreo,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(AmarilloPrincipal)
                                .clickable { mostrarDialogoPerfil = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Perfil",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TarjetaAccionCuenta(
                            titulo = taxiViewModel.tr("Seguridad"),
                            icono = Icons.Default.Shield,
                            modifier = Modifier.weight(1f),
                            alClick = alAbrirSeguridad
                        )
                        TarjetaAccionCuenta(
                            titulo = taxiViewModel.tr("Billetera"),
                            icono = Icons.Default.AccountBalanceWallet,
                            modifier = Modifier.weight(1f),
                            alClick = { subVistaActual = SubVistaCuenta.BILLETERA }
                        )
                        TarjetaAccionCuenta(
                            titulo = taxiViewModel.tr("Reportar"),
                            icono = Icons.Default.ReportProblem,
                            modifier = Modifier.weight(1f),
                            alClick = { subVistaActual = SubVistaCuenta.REPORTAR_PROBLEMA }
                        )
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = taxiViewModel.tr("Lugares guardados"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = taxiViewModel.tr("Editar"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = AmarilloPrincipal,
                            modifier = Modifier.clickable { mostrarDialogoLugares = true }
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { mostrarDialogoLugares = true }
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
                                    imageVector = Icons.Default.Home,
                                    contentDescription = "Casa",
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = taxiViewModel.tr("Casa"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = taxiViewModel.direccionCasa,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { mostrarDialogoLugares = true }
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
                                    imageVector = Icons.Default.Work,
                                    contentDescription = "Trabajo",
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = taxiViewModel.tr("Trabajo"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = taxiViewModel.direccionTrabajo,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = taxiViewModel.tr("Configuración"),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { mostrarDialogoPerfil = true }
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
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Editar datos",
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = taxiViewModel.tr("Editar datos personales"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = taxiViewModel.tr("Nombre visible para los conductores"),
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

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = "Notificaciones",
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = taxiViewModel.tr("Alertas de llegada y PIN"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = taxiViewModel.tr("Avisar cuando el taxi esté afuera"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = taxiViewModel.notificacionesActivas,
                                onCheckedChange = { taxiViewModel.alternarNotificaciones(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                                    checkedTrackColor = AmarilloPrincipal,
                                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }

                        // inicio del menu del tema
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                        Box(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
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
                        //fin del menu del tema

                        // menu de idioma
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { taxiViewModel.cambiarIdioma() }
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
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Idioma",
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = taxiViewModel.tr("Idioma"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (taxiViewModel.idiomaActual == AppLanguage.ESPANOL) "Español" else "English",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .border(1.dp, AmarilloPrincipal, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = null,
                                    tint = AmarilloPrincipal,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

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

                if (mostrarDialogoLugares) {
                    var casaTemp by remember { mutableStateOf(taxiViewModel.direccionCasa) }
                    var trabajoTemp by remember { mutableStateOf(taxiViewModel.direccionTrabajo) }

                    AlertDialog(
                        onDismissRequest = { mostrarDialogoLugares = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        title = {
                            Text(
                                text = taxiViewModel.tr("Lugares guardados"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmarilloPrincipal
                            )
                        },
                        text = {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = casaTemp,
                                    onValueChange = { casaTemp = it },
                                    label = { Text(taxiViewModel.tr("Dirección de Casa"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedBorderColor = AmarilloPrincipal,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                                OutlinedTextField(
                                    value = trabajoTemp,
                                    onValueChange = { trabajoTemp = it },
                                    label = { Text(taxiViewModel.tr("Dirección de Trabajo"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                        focusedBorderColor = AmarilloPrincipal,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                    )
                                )
                            }
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    taxiViewModel.actualizarLugaresFavoritos(casaTemp, trabajoTemp)
                                    mostrarDialogoLugares = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmarilloPrincipal,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(taxiViewModel.tr("Guardar"), fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    )
                }

                if (mostrarDialogoPerfil) {
                    var nombreTemp by remember {
                        mutableStateOf(taxiViewModel.usuarioActual?.nombre ?: "Omar Soto")
                    }

                    AlertDialog(
                        onDismissRequest = { mostrarDialogoPerfil = false },
                        containerColor = MaterialTheme.colorScheme.surface,
                        title = {
                            Text(
                                text = taxiViewModel.tr("Editar perfil"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                color = AmarilloPrincipal
                            )
                        },
                        text = {
                            OutlinedTextField(
                                value = nombreTemp,
                                onValueChange = { nombreTemp = it },
                                label = { Text(taxiViewModel.tr("Nombre completo"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                    focusedBorderColor = AmarilloPrincipal,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )
                        },
                        confirmButton = {
                            Button(
                                onClick = {
                                    taxiViewModel.actualizarNombrePerfil(nombreTemp)
                                    mostrarDialogoPerfil = false
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AmarilloPrincipal,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            ) {
                                Text(taxiViewModel.tr("Actualizar"), fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    )
                }
            }

            SubVistaCuenta.BILLETERA -> {
                SubVistaBilleteraPasajero(
                    taxiViewModel = taxiViewModel,
                    alRegresar = { subVistaActual = SubVistaCuenta.MENU_PRINCIPAL }
                )
            }

            SubVistaCuenta.REPORTAR_PROBLEMA -> {
                SubVistaReportarProblema(
                    taxiViewModel = taxiViewModel,
                    alRegresar = { subVistaActual = SubVistaCuenta.MENU_PRINCIPAL }
                )
            }
        }
    }
}

@Composable
private fun TarjetaAccionCuenta(
    titulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    alClick: () -> Unit
) {
    Column(
        modifier = modifier
            .bordeLuminosoActivo(activo = true, shape = RoundedCornerShape(16.dp), grosorActivo = 1.2.dp, elevacionGlow = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickConRebote(escalaPresionado = 0.94f) { alClick() }
            .padding(vertical = 18.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icono,
            contentDescription = titulo,
            tint = AmarilloPrincipal,
            modifier = Modifier.size(26.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = titulo,
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SubVistaBilleteraPasajero(
    taxiViewModel: TaxiViewModel,
    alRegresar: () -> Unit
) {
    var mostrarFormularioTarjeta by remember { mutableStateOf(false) }
    var nuevoTitular by remember { mutableStateOf(taxiViewModel.usuarioActual?.nombre ?: "Omar Soto") }
    var nuevoNumero by remember { mutableStateOf("") }
    var nuevoVencimiento by remember { mutableStateOf("") }
    var mensajeExito by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
            .padding(bottom = 95.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = alRegresar,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AmarilloPrincipal, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = taxiViewModel.tr("Volver"),
                    tint = AmarilloPrincipal
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = taxiViewModel.tr("Billetera"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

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
                    text = taxiViewModel.tr("TAXI CASH MARAVATÍO"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color.Black
                )
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = Color.Black
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$${taxiViewModel.saldoTaxiCash.toInt()}.00 MXN",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = taxiViewModel.tr("Recarga rápida de saldo:"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50.0, 100.0, 200.0).forEach { monto ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.Black)
                            .clickable {
                                taxiViewModel.recargarSaldoTaxiCash(monto)
                                mensajeExito = "${taxiViewModel.tr("Se recargaron ")} +$${monto.toInt()} MXN ${taxiViewModel.tr("a tu saldo Taxi Cash.")}"
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+$${monto.toInt()}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = AmarilloPrincipal
                        )
                    }
                }
            }
        }

        if (mensajeExito != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, VerdeExito, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = VerdeExito
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = mensajeExito!!,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = taxiViewModel.tr("Tarjetas y métodos guardados"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = if (mostrarFormularioTarjeta) taxiViewModel.tr("Cancelar") else taxiViewModel.tr("+ Agregar"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = AmarilloPrincipal,
                modifier = Modifier.clickable { mostrarFormularioTarjeta = !mostrarFormularioTarjeta }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedVisibility(visible = mostrarFormularioTarjeta) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AmarilloPrincipal, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = taxiViewModel.tr("Registrar nueva tarjeta"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = nuevoTitular,
                    onValueChange = { nuevoTitular = it },
                    placeholder = { Text(taxiViewModel.tr("Nombre del titular"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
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
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nuevoNumero,
                        onValueChange = { if (it.length <= 16) nuevoNumero = it },
                        placeholder = { Text(taxiViewModel.tr("16 dígitos"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.65f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = AmarilloPrincipal,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                    OutlinedTextField(
                        value = nuevoVencimiento,
                        onValueChange = { if (it.length <= 5) nuevoVencimiento = it },
                        placeholder = { Text(taxiViewModel.tr("MM/AA"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.35f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            focusedBorderColor = AmarilloPrincipal,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        taxiViewModel.agregarNuevaTarjeta(nuevoTitular, nuevoNumero, nuevoVencimiento)
                        nuevoNumero = ""
                        nuevoVencimiento = ""
                        mostrarFormularioTarjeta = false
                        mensajeExito = taxiViewModel.tr("Tarjeta guardada y establecida como predeterminada.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmarilloPrincipal,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = taxiViewModel.tr("Guardar tarjeta"),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        taxiViewModel.tarjetasGuardadas.forEach { tarjeta ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .bordeLuminosoActivo(
                        activo = tarjeta.esPredeterminada,
                        shape = RoundedCornerShape(16.dp),
                        grosorActivo = 2.dp,
                        elevacionGlow = 10.dp
                    )
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickConRebote(escalaPresionado = 0.97f) {
                        taxiViewModel.seleccionarTarjetaPredeterminada(tarjeta.id)
                        mensajeExito = "${taxiViewModel.tr("Tarjeta •••• ")}${tarjeta.ultimosCuatro} ${taxiViewModel.tr("seleccionada para tus viajes.")}"
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CreditCard,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${tarjeta.tipo} •••• ${tarjeta.ultimosCuatro}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${tarjeta.titular} • ${taxiViewModel.tr("Vence ")}${tarjeta.vencimiento}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (tarjeta.esPredeterminada) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(AmarilloPrincipal)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = taxiViewModel.tr("Activa"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                } else if (taxiViewModel.tarjetasGuardadas.size > 1) {
                    IconButton(onClick = { taxiViewModel.eliminarTarjeta(tarjeta.id) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = taxiViewModel.tr("Eliminar"),
                            tint = RojoError
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubVistaReportarProblema(
    taxiViewModel: TaxiViewModel,
    alRegresar: () -> Unit
) {
    val motivos = listOf(
        "Objeto olvidado en la unidad",
        "Cobro o tarifa incorrecta",
        "Conducta del conductor",
        "Condiciones del vehículo"
    )
    var motivoSeleccionado by remember { mutableStateOf(motivos.first()) }
    var conductorSeleccionado by remember {
        mutableStateOf(taxiViewModel.listaConductores.first().nombre)
    }
    var descripcionProblema by remember { mutableStateOf("") }
    var folioConfirmado by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 18.dp)
            .padding(bottom = 95.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = alRegresar,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AmarilloPrincipal, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = taxiViewModel.tr("Volver"),
                    tint = AmarilloPrincipal
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = taxiViewModel.tr("Reportar problema"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = taxiViewModel.tr("Selecciona el motivo del reporte"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(10.dp))

        motivos.forEach { motivo ->
            val activo = motivo == motivoSeleccionado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .bordeLuminosoActivo(
                        activo = activo,
                        shape = RoundedCornerShape(14.dp),
                        grosorActivo = 1.8.dp,
                        elevacionGlow = 8.dp
                    )
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (activo) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
                    .clickConRebote(escalaPresionado = 0.97f) {
                        motivoSeleccionado = motivo
                        folioConfirmado = null
                    }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (activo) Icons.Default.RadioButtonChecked else Icons.Default.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = taxiViewModel.tr(motivo),
                    fontFamily = Montserrat,
                    fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = taxiViewModel.tr("Conductor o unidad involucrada"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            taxiViewModel.listaConductores.forEach { cond ->
                val elegido = cond.nombre == conductorSeleccionado
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (elegido) AmarilloPrincipal else MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .clickable { conductorSeleccionado = cond.nombre }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cond.nombre.substringBefore(" "),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = if (elegido) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = taxiViewModel.tr("Describe lo sucedido"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = descripcionProblema,
            onValueChange = { descripcionProblema = it },
            placeholder = {
                Text(
                    text = taxiViewModel.tr("Escribe los detalles para que el Administrador tome medidas..."),
                    fontFamily = Montserrat,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = AmarilloPrincipal,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                val detalle = descripcionProblema.ifBlank {
                    "${taxiViewModel.tr("Reporte registrado desde la app por ")}${taxiViewModel.tr(motivoSeleccionado)}"
                }
                val reporte = taxiViewModel.enviarReporteProblema(
                    motivo = motivoSeleccionado,
                    conductorInvolucrado = conductorSeleccionado,
                    descripcion = detalle
                )
                folioConfirmado = reporte.folio
                descripcionProblema = ""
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
                text = taxiViewModel.tr("Enviar reporte al Administrador"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (folioConfirmado != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, VerdeExito, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "${taxiViewModel.tr("Reporte enviado con folio ")}$folioConfirmado",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${taxiViewModel.tr("El Administrador ya recibió la notificación en el expediente de ")}$conductorSeleccionado.",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun DialogoCentroSeguridad(taxiViewModel: TaxiViewModel, alCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = taxiViewModel.tr("Centro de Seguridad"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = AmarilloPrincipal
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = taxiViewModel.tr("• Código PIN de 4 dígitos para verificar tu unidad antes de abordar."),
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = taxiViewModel.tr("• Contactos de confianza para compartir tu ruta en tiempo real en Maravatío."),
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = taxiViewModel.tr("• Asistencia de emergencia 911 directa desde la aplicación."),
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        confirmButton = {
            Button(
                onClick = alCerrar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloPrincipal,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = taxiViewModel.tr("Entendido"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    )
}