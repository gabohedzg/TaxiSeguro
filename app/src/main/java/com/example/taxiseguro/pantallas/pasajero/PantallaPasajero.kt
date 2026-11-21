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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taxiseguro.componentes.BarraNavegacionOvalada
import com.example.taxiseguro.componentes.bordeLuminosoActivo
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.componentes.ItemBarraOvalada
import com.example.taxiseguro.componentes.MapaInteractivoTaxi
import com.example.taxiseguro.logica.TaxiViewModel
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
    val itemsNavegacion = remember {
        listOf(
            ItemBarraOvalada("inicio", "Inicio", Icons.Default.Home),
            ItemBarraOvalada("opciones", "Opciones", Icons.Default.Apps),
            ItemBarraOvalada("actividad", "Actividad", Icons.Default.ReceiptLong),
            ItemBarraOvalada("cuenta", "Cuenta", Icons.Default.Person)
        )
    }

    var pestanaActiva by remember { mutableStateOf("inicio") }
    var pasoMapa by remember { mutableStateOf(PasoPanelMapa.COMPACTO_UBER) }
    var mostrarCentroSeguridad by remember { mutableStateOf(false) }

    var textoBusqueda by remember { mutableStateOf("") }
    var destinoElegido by remember { mutableStateOf<LugarMaravatio?>(null) }

    val categoriasTaxi = remember {
        listOf(
            CategoriaUnidad("Taxi Seguro", "4 pasajeros • Más cercano", "3 min", 1.0),
            CategoriaUnidad("Comfort", "Autos recientes y amplios", "5 min", 1.35),
            CategoriaUnidad("Taxi XL", "Grupos o equipaje grande", "7 min", 1.65)
        )
    }
    var categoriaSeleccionada by remember { mutableStateOf(categoriasTaxi.first()) }
    var metodoPagoSeleccionado by remember { mutableStateOf(MetodoPago.TARJETA) }
    var estrellasCalificacion by remember { mutableIntStateOf(5) }

    // El óvalo solo se muestra cuando estás en el menú principal, no mientras cotizas o viajas
    val mostrarBarraOvalada = pestanaActiva != "inicio" || pasoMapa == PasoPanelMapa.COMPACTO_UBER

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

        // El óvalo flotante estilo Uber se oculta suavemente al abrir el buscador o confirmar viaje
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
        // 1. CABECERA SUPERIOR LIMPIA
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Taxi Seguro",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = AmarilloPrincipal,
                maxLines = 1
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(NegroSuperficie)
                    .border(1.dp, GrisBordeOscuro, RoundedCornerShape(50))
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
                    text = "Maravatío, Mich.",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = Blanco,
                    maxLines = 1
                )
            }
        }

        // 2. ZONA DEL MAPA
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (pasoMapa == PasoPanelMapa.COMPACTO_UBER) 0.45f else 0.36f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(1.5.dp, GrisBordeOscuro, RoundedCornerShape(24.dp))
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
                        .background(NegroFondo.copy(alpha = 0.92f))
                        .border(1.2.dp, AmarilloPrincipal, CircleShape)
                        .align(Alignment.TopStart)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Volver",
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
                    .background(NegroFondo.copy(alpha = 0.92f))
                    .border(1.2.dp, AmarilloPrincipal, RoundedCornerShape(50))
                    .clickable { alAbrirCentroSeguridad() }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Seguridad",
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Seguridad",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Blanco,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. PANEL INFERIOR COMPLETO (Sin huecos vacíos y sin chocar con el óvalo)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(if (pasoMapa == PasoPanelMapa.COMPACTO_UBER) 0.55f else 0.64f)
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
                .padding(
                    bottom = if (pasoMapa == PasoPanelMapa.COMPACTO_UBER) 88.dp else 24.dp
                )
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
                            .background(NegroCapsula)
                            .clickConRebote(escalaPresionado = 0.97f) { alCambiarPaso(PasoPanelMapa.BUSCADOR_DESTINO) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = AmarilloPrincipal,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "¿A dónde vas?",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = Blanco
                            )
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(NegroFondo)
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
                                text = "Ahora",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = Blanco
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    taxiViewModel.lugaresDisponibles.take(2).forEach { lugar ->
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
                                    .background(NegroCapsula),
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
                                    text = lugar.nombre,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Blanco
                                )
                                Text(
                                    text = "${lugar.direccion} • ${lugar.distanciaKm} km",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = GrisTexto
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = GrisTexto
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
                                    colors = listOf(NegroCapsula, NegroFondo)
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
                                    text = "Viaja con tranquilidad",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp,
                                    color = Blanco
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Código PIN, compartir viaje y línea de emergencia en Maravatío",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = GrisTexto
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
                                    tint = NegroFondo,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }
                }

                PasoPanelMapa.BUSCADOR_DESTINO -> {
                    Text(
                        text = "Planifica tu viaje",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Blanco
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = textoBusqueda,
                        onValueChange = alCambiarBusqueda,
                        placeholder = {
                            Text(
                                text = "¿A dónde vas en Maravatío?",
                                fontFamily = Montserrat,
                                color = GrisTexto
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
                            focusedTextColor = Blanco,
                            unfocusedTextColor = Blanco,
                            focusedContainerColor = NegroCapsula,
                            unfocusedContainerColor = NegroCapsula,
                            focusedBorderColor = AmarilloPrincipal,
                            unfocusedBorderColor = GrisBordeOscuro
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Destinos sugeridos para trazar ruta",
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
                                    .background(NegroCapsula),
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
                                    text = lugar.nombre,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Blanco
                                )
                                Text(
                                    text = lugar.direccion,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = GrisTexto
                                )
                            }
                            Text(
                                text = "${lugar.distanciaKm} km",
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

                    Text(
                        text = "Elige cómo viajar",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Blanco
                    )
                    Text(
                        text = "Ruta hacia ${destino.nombre} (${destino.distanciaKm} km)",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = GrisTexto
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    categorias.forEach { cat ->
                        val seleccionada = cat.nombre == categoriaSeleccionada.nombre
                        val precioCalculado = taxiViewModel.calcularTarifa(destino.distanciaKm, cat.factorPrecio)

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
                                            colors = listOf(Color(0xFF2B2514), NegroCapsula)
                                        )
                                    } else {
                                        Brush.horizontalGradient(
                                            colors = listOf(NegroFondo, NegroFondo)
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
                                        Brush.linearGradient(colors = listOf(GrisBordeOscuro, GrisBordeOscuro))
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
                                    color = Blanco
                                )
                                Text(
                                    text = cat.descripcion,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = GrisTexto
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
                        text = "Método de pago",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Blanco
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
                                    .background(if (activo) AmarilloPrincipal else NegroCapsula)
                                    .clickConRebote(escalaPresionado = 0.95f) { alCambiarMetodoPago(metodo) }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = metodo.etiqueta,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    color = if (activo) NegroFondo else Blanco,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val montoFinal = taxiViewModel.calcularTarifa(
                        destino.distanciaKm,
                        categoriaSeleccionada.factorPrecio
                    )

                    Button(
                        onClick = {
                            taxiViewModel.solicitarViaje(
                                origen = "Av. Leona Vicario, Maravatío",
                                destino = destino.nombre,
                                categoriaTaxi = categoriaSeleccionada.nombre,
                                distanciaKm = destino.distanciaKm,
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
                            contentColor = NegroFondo
                        )
                    ) {
                        Text(
                            text = "Confirmar ${categoriaSeleccionada.nombre} • $${montoFinal.toInt()} MXN",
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
                                    "Solicitando unidad..."
                                } else {
                                    "Tu taxi está en camino"
                                },
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = Blanco
                            )
                            Text(
                                text = "Llegada estimada en 3 minutos",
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
                                        colors = listOf(Color(0xFF2B2618), NegroCapsula)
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
                                text = "PIN DE VIAJE",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                                color = GrisTexto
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
                            .background(NegroCapsula)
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
                                tint = NegroFondo,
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
                                color = Blanco
                            )
                            Text(
                                text = conductor.modeloAuto,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = GrisTexto
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Placas: ${conductor.placas}  •  ★ ${conductor.calificacion}",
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
                            .background(NegroFondo)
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
                            text = "Pago simulado ($${viaje?.montoTotal?.toInt() ?: 65} MXN) con ${viaje?.metodoPago?.etiqueta}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = Blanco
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
                            contentColor = NegroFondo
                        )
                    ) {
                        Text(
                            text = "Simular llegada al destino y calificar",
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
                            text = "¡Viaje finalizado!",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Blanco
                        )
                        Text(
                            text = "Total pagado: $${viaje?.montoTotal?.toInt() ?: 65}.00 MXN (${viaje?.metodoPago?.etiqueta})",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = AmarilloPrincipal
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "¿Cómo fue tu viaje con ${viaje?.conductorAsignado?.nombre ?: "tu conductor"}?",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Blanco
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
                                contentColor = NegroFondo
                            )
                        ) {
                            Text(
                                text = "Enviar calificación y terminar",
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
// =========================================================================
// SEGUNDA PESTAÑA DEL ÓVALO: OPCIONES (Igual al video de Uber)
// =========================================================================
@Composable
private fun VistaOpcionesUber(alSeleccionarServicio: () -> Unit) {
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
            text = "Opciones",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = Blanco
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Obtén de todo, vayas a donde vayas en Maravatío",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = GrisTexto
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
                    .background(NegroSuperficie)
                    .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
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
                            text = etiqueta,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = NegroFondo
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = titulo,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Blanco
                    )
                    Text(
                        text = subtitulo,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = GrisTexto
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

// =========================================================================
// TERCERA PESTAÑA DEL ÓVALO: ACTIVIDAD (Historial de viajes y pagos)
// =========================================================================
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
            text = "Actividad",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = Blanco
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Tus viajes realizados y comprobantes de pago",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            color = GrisTexto
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (taxiViewModel.historialViajes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(NegroSuperficie)
                    .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Aún no tienes viajes finalizados en esta sesión.",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = GrisTexto
                )
            }
        } else {
            taxiViewModel.historialViajes.forEach { viaje ->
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
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = viaje.destino,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = Blanco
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
                        text = "${viaje.categoriaTaxi} • ${viaje.metodoPago.etiqueta}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = GrisTexto
                    )
                    Text(
                        text = "Conductor: ${viaje.conductorAsignado?.nombre ?: "Asignado"} • Calificación: ★ ${viaje.calificacionAlConductor ?: 5}",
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

// =========================================================================
// CUARTA PESTAÑA DEL ÓVALO: CUENTA (Perfil, Seguridad y Cerrar Sesión)
// =========================================================================
private enum class SubVistaCuenta {
    MENU_PRINCIPAL,
    BILLETERA,
    REPORTAR_PROBLEMA
}

// =========================================================================
// CUARTA PESTAÑA DEL ÓVALO: CUENTA (Con Sub-vistas Billetera y Reportar Problema)
// =========================================================================
@Composable
private fun VistaCuentaUber(
    taxiViewModel: TaxiViewModel,
    alAbrirSeguridad: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    var subVistaActual by remember { mutableStateOf(SubVistaCuenta.MENU_PRINCIPAL) }
    var mostrarDialogoLugares by remember { mutableStateOf(false) }
    var mostrarDialogoPerfil by remember { mutableStateOf(false) }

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
                // Cabecera del perfil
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
                            color = Blanco
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = taxiViewModel.usuarioActualCorreo,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp,
                            color = GrisTexto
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
                            tint = NegroFondo,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ÚNICO ACCESO: Los 3 botones principales (Seguridad | Billetera | Reportar)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TarjetaAccionCuenta(
                        titulo = "Seguridad",
                        icono = Icons.Default.Shield,
                        modifier = Modifier.weight(1f),
                        alClick = alAbrirSeguridad
                    )
                    TarjetaAccionCuenta(
                        titulo = "Billetera",
                        icono = Icons.Default.AccountBalanceWallet,
                        modifier = Modifier.weight(1f),
                        alClick = { subVistaActual = SubVistaCuenta.BILLETERA }
                    )
                    TarjetaAccionCuenta(
                        titulo = "Reportar",
                        icono = Icons.Default.ReportProblem,
                        modifier = Modifier.weight(1f),
                        alClick = { subVistaActual = SubVistaCuenta.REPORTAR_PROBLEMA }
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // SECCIÓN 1: LUGARES GUARDADOS (CASA Y TRABAJO - MOCKUP 02)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Lugares guardados",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp,
                        color = Blanco
                    )
                    Text(
                        text = "Editar",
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
                        .background(NegroSuperficie)
                        .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
                ) {
                    // Fila Casa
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
                                .background(NegroCapsula),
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
                                text = "Casa",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Blanco
                            )
                            Text(
                                text = taxiViewModel.direccionCasa,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = GrisTexto,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = GrisTexto
                        )
                    }

                    HorizontalDivider(color = GrisBordeOscuro, thickness = 1.dp)

                    // Fila Trabajo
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
                                .background(NegroCapsula),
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
                                text = "Trabajo",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Blanco
                            )
                            Text(
                                text = taxiViewModel.direccionTrabajo,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = GrisTexto,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = GrisTexto
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // SECCIÓN 2: CONFIGURACIÓN DE LA CUENTA
                Text(
                    text = "Configuración",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                    color = Blanco
                )

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(NegroSuperficie)
                        .border(1.dp, GrisBordeOscuro, RoundedCornerShape(18.dp))
                ) {
                    // Editar perfil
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
                                .background(NegroCapsula),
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
                                text = "Editar datos personales",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Blanco
                            )
                            Text(
                                text = "Nombre visible para los conductores",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = GrisTexto
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = GrisTexto
                        )
                    }

                    HorizontalDivider(color = GrisBordeOscuro, thickness = 1.dp)

                    // Interruptor de Notificaciones de viaje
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
                                .background(NegroCapsula),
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
                                text = "Alertas de llegada y PIN",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = Blanco
                            )
                            Text(
                                text = "Avisar cuando el taxi esté afuera",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = GrisTexto
                            )
                        }
                        Switch(
                            checked = taxiViewModel.notificacionesActivas,
                            onCheckedChange = { taxiViewModel.alternarNotificaciones(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = NegroFondo,
                                checkedTrackColor = AmarilloPrincipal,
                                uncheckedThumbColor = GrisTexto,
                                uncheckedTrackColor = NegroCapsula
                            )
                        )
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

            // Modal rápido para editar Casa y Trabajo
            if (mostrarDialogoLugares) {
                var casaTemp by remember { mutableStateOf(taxiViewModel.direccionCasa) }
                var trabajoTemp by remember { mutableStateOf(taxiViewModel.direccionTrabajo) }

                AlertDialog(
                    onDismissRequest = { mostrarDialogoLugares = false },
                    containerColor = NegroSuperficie,
                    title = {
                        Text(
                            text = "Lugares guardados",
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
                                label = { Text("Dirección de Casa", color = GrisTexto) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Blanco,
                                    unfocusedTextColor = Blanco,
                                    focusedBorderColor = AmarilloPrincipal,
                                    unfocusedBorderColor = GrisBordeOscuro
                                )
                            )
                            OutlinedTextField(
                                value = trabajoTemp,
                                onValueChange = { trabajoTemp = it },
                                label = { Text("Dirección de Trabajo", color = GrisTexto) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Blanco,
                                    unfocusedTextColor = Blanco,
                                    focusedBorderColor = AmarilloPrincipal,
                                    unfocusedBorderColor = GrisBordeOscuro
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
                                contentColor = NegroFondo
                            )
                        ) {
                            Text("Guardar", fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                )
            }

            // Modal rápido para editar nombre del perfil
            if (mostrarDialogoPerfil) {
                var nombreTemp by remember {
                    mutableStateOf(taxiViewModel.usuarioActual?.nombre ?: "Omar Soto")
                }

                AlertDialog(
                    onDismissRequest = { mostrarDialogoPerfil = false },
                    containerColor = NegroSuperficie,
                    title = {
                        Text(
                            text = "Editar perfil",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            color = AmarilloPrincipal
                        )
                    },
                    text = {
                        OutlinedTextField(
                            value = nombreTemp,
                            onValueChange = { nombreTemp = it },
                            label = { Text("Nombre completo", color = GrisTexto) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Blanco,
                                unfocusedTextColor = Blanco,
                                focusedBorderColor = AmarilloPrincipal,
                                unfocusedBorderColor = GrisBordeOscuro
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
                                contentColor = NegroFondo
                            )
                        ) {
                            Text("Actualizar", fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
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
            .background(NegroSuperficie)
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
            color = Blanco,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =========================================================================
// SUB-VISTA 1: BILLETERA (SALDO TAXI CASH + TARJETAS GUARDADAS)
// =========================================================================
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
        // Barra superior con botón volver
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = alRegresar,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NegroSuperficie)
                    .border(1.dp, AmarilloPrincipal, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = AmarilloPrincipal
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Billetera",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = Blanco
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Tarjeta Dorada Principal Taxi Cash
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TAXI CASH MARAVATÍO",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = NegroFondo
                )
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = NegroFondo
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$${taxiViewModel.saldoTaxiCash.toInt()}.00 MXN",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 34.sp,
                color = NegroFondo
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Recarga rápida de saldo:",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = NegroFondo
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(50.0, 100.0, 200.0).forEach { monto ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(NegroFondo)
                            .clickable {
                                taxiViewModel.recargarSaldoTaxiCash(monto)
                                mensajeExito = "Se recargaron +$${monto.toInt()} MXN a tu saldo Taxi Cash."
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
                    .background(NegroSuperficie)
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
                    color = Blanco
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
                text = "Tarjetas y métodos guardados",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp,
                color = Blanco
            )
            Text(
                text = if (mostrarFormularioTarjeta) "Cancelar" else "+ Agregar",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp,
                color = AmarilloPrincipal,
                modifier = Modifier.clickable { mostrarFormularioTarjeta = !mostrarFormularioTarjeta }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Formulario desplegable para agregar una nueva tarjeta
        AnimatedVisibility(visible = mostrarFormularioTarjeta) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(NegroSuperficie)
                    .border(1.dp, AmarilloPrincipal, RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Registrar nueva tarjeta",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = nuevoTitular,
                    onValueChange = { nuevoTitular = it },
                    placeholder = { Text("Nombre del titular", color = GrisTexto) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Blanco,
                        unfocusedTextColor = Blanco,
                        focusedContainerColor = NegroCapsula,
                        unfocusedContainerColor = NegroCapsula,
                        focusedBorderColor = AmarilloPrincipal,
                        unfocusedBorderColor = GrisBordeOscuro
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nuevoNumero,
                        onValueChange = { if (it.length <= 16) nuevoNumero = it },
                        placeholder = { Text("16 dígitos", color = GrisTexto) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.65f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Blanco,
                            unfocusedTextColor = Blanco,
                            focusedContainerColor = NegroCapsula,
                            unfocusedContainerColor = NegroCapsula,
                            focusedBorderColor = AmarilloPrincipal,
                            unfocusedBorderColor = GrisBordeOscuro
                        )
                    )
                    OutlinedTextField(
                        value = nuevoVencimiento,
                        onValueChange = { if (it.length <= 5) nuevoVencimiento = it },
                        placeholder = { Text("MM/AA", color = GrisTexto) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.35f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Blanco,
                            unfocusedTextColor = Blanco,
                            focusedContainerColor = NegroCapsula,
                            unfocusedContainerColor = NegroCapsula,
                            focusedBorderColor = AmarilloPrincipal,
                            unfocusedBorderColor = GrisBordeOscuro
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
                        mensajeExito = "Tarjeta guardada y establecida como predeterminada."
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmarilloPrincipal,
                        contentColor = NegroFondo
                    )
                ) {
                    Text(
                        text = "Guardar tarjeta",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Lista de tarjetas guardadas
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
                    .background(NegroSuperficie)
                    .clickConRebote(escalaPresionado = 0.97f) {
                        taxiViewModel.seleccionarTarjetaPredeterminada(tarjeta.id)
                        mensajeExito = "Tarjeta •••• ${tarjeta.ultimosCuatro} seleccionada para tus viajes."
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
                        color = Blanco
                    )
                    Text(
                        text = "${tarjeta.titular} • Vence ${tarjeta.vencimiento}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = GrisTexto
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
                            text = "Activa",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = NegroFondo
                        )
                    }
                } else if (taxiViewModel.tarjetasGuardadas.size > 1) {
                    IconButton(onClick = { taxiViewModel.eliminarTarjeta(tarjeta.id) }) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Eliminar",
                            tint = RojoError
                        )
                    }
                }
            }
        }
    }
}

// =========================================================================
// SUB-VISTA 2: REPORTAR UN PROBLEMA (CONECTADO CON EL ADMINISTRADOR)
// =========================================================================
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
        // Barra superior con botón volver
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = alRegresar,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NegroSuperficie)
                    .border(1.dp, AmarilloPrincipal, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Volver",
                    tint = AmarilloPrincipal
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Text(
                text = "Reportar problema",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 21.sp,
                color = Blanco
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Selecciona el motivo del reporte",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Blanco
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
                    .background(if (activo) NegroCapsula else NegroSuperficie)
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
                    text = motivo,
                    fontFamily = Montserrat,
                    fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Blanco
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Conductor o unidad involucrada",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Blanco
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
                        .background(if (elegido) AmarilloPrincipal else NegroSuperficie)
                        .border(1.dp, GrisBordeOscuro, RoundedCornerShape(12.dp))
                        .clickable { conductorSeleccionado = cond.nombre }
                        .padding(vertical = 10.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cond.nombre.substringBefore(" "),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        color = if (elegido) NegroFondo else Blanco,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Describe lo sucedido",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Blanco
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = descripcionProblema,
            onValueChange = { descripcionProblema = it },
            placeholder = {
                Text(
                    text = "Escribe los detalles para que el Administrador tome medidas...",
                    fontFamily = Montserrat,
                    color = GrisTexto
                )
            },
            minLines = 3,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Blanco,
                unfocusedTextColor = Blanco,
                focusedContainerColor = NegroSuperficie,
                unfocusedContainerColor = NegroSuperficie,
                focusedBorderColor = AmarilloPrincipal,
                unfocusedBorderColor = GrisBordeOscuro
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                val detalle = descripcionProblema.ifBlank {
                    "Reporte registrado desde la app por $motivoSeleccionado"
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
                contentColor = NegroFondo
            )
        ) {
            Text(
                text = "Enviar reporte al Administrador",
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
                    .background(NegroSuperficie)
                    .border(1.dp, VerdeExito, RoundedCornerShape(14.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Reporte enviado con folio $folioConfirmado",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = AmarilloPrincipal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "El Administrador ya recibió la notificación en el expediente de $conductorSeleccionado.",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = Blanco
                )
            }
        }
    }
}

@Composable
private fun DialogoCentroSeguridad(alCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCerrar,
        containerColor = NegroSuperficie,
        title = {
            Text(
                text = "Centro de Seguridad",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = AmarilloPrincipal
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "• Código PIN de 4 dígitos para verificar tu unidad antes de abordar.",
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = Blanco
                )
                Text(
                    text = "• Contactos de confianza para compartir tu ruta en tiempo real en Maravatío.",
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = Blanco
                )
                Text(
                    text = "• Asistencia de emergencia 911 directa desde la aplicación.",
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
                    color = Blanco
                )
            }
        },
        confirmButton = {
            Button(
                onClick = alCerrar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloPrincipal,
                    contentColor = NegroFondo
                )
            ) {
                Text(
                    text = "Entendido",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    )
}