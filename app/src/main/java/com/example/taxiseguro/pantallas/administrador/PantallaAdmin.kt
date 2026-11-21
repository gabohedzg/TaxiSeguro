package com.example.taxiseguro.pantallas.administrador

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taxiseguro.componentes.BarraNavegacionOvalada
import com.example.taxiseguro.componentes.bordeLuminosoActivo
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.componentes.ItemBarraOvalada
import com.example.taxiseguro.componentes.MapaInteractivoTaxi
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.logica.ThemeMode // <-- IMPORT AGREGADO
import com.example.taxiseguro.modelos.Conductor
import com.example.taxiseguro.ui.theme.*

@Composable
fun PantallaAdmin(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    val itemsNavegacion = remember {
        listOf(
            ItemBarraOvalada("resumen", "Resumen", Icons.Default.Dashboard),
            ItemBarraOvalada("conductores", "Conductores", Icons.Default.DirectionsCar),
            ItemBarraOvalada("finanzas", "Finanzas", Icons.Default.InsertChart),
            ItemBarraOvalada("reportes", "Reportes", Icons.Default.AdminPanelSettings)
        )
    }

    var pestanaActiva by remember { mutableStateOf("resumen") }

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
            label = "transicionPestanaAdmin"
        ) { tabActual ->
            when (tabActual) {
                "resumen" -> {
                    VistaResumenAdmin(
                        taxiViewModel = taxiViewModel,
                        alIrAConductores = { pestanaActiva = "conductores" },
                        alIrAReportes = { pestanaActiva = "reportes" }
                    )
                }

                "conductores" -> {
                    VistaConductoresAdmin(taxiViewModel = taxiViewModel)
                }

                "finanzas" -> {
                    VistaFinanzasAdmin(taxiViewModel = taxiViewModel)
                }

                "reportes" -> {
                    VistaReportesYCuentaAdmin(
                        taxiViewModel = taxiViewModel,
                        alCerrarSesion = alCerrarSesion
                    )
                }
            }
        }

        BarraNavegacionOvalada(
            items = itemsNavegacion,
            itemSeleccionadoId = pestanaActiva,
            alSeleccionarItem = { nuevoId: String -> pestanaActiva = nuevoId },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
        )
    }
}

// =============================================================================
// PESTAÑA 1: RESUMEN OPERATIVO Y MAPA DE UNIDADES EN MARAVATÍO
// =============================================================================
@Composable
private fun VistaResumenAdmin(
    taxiViewModel: TaxiViewModel,
    alIrAConductores: () -> Unit,
    alIrAReportes: () -> Unit
) {
    val conductoresActivos = taxiViewModel.listaConductores.count { it.activo }
    val totalConductores = taxiViewModel.listaConductores.size
    val comisionTotalApp = taxiViewModel.historialViajes.sumOf { it.comisionApp }
    val reportesPendientes = taxiViewModel.listaReportes.count { !it.atendidoPorAdmin }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .padding(bottom = 95.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Panel de Control",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Operación en tiempo real • Maravatío, Mich.",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = AmarilloPrincipal
                )
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(AmarilloPrincipal),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaMetricaAdmin(
                titulo = "Unidades activas",
                valor = "$conductoresActivos / $totalConductores",
                subtitulo = "En servicio ahora",
                icono = Icons.Default.LocalTaxi,
                modifier = Modifier
                    .weight(1f)
                    .clickable { alIrAConductores() }
            )
            TarjetaMetricaAdmin(
                titulo = "Comisión App (10%)",
                valor = "$${comisionTotalApp} MXN",
                subtitulo = "${taxiViewModel.historialViajes.size} viajes cerrados",
                icono = Icons.Default.Paid,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaMetricaAdmin(
                titulo = "Viaje en curso",
                valor = if (taxiViewModel.viajeActual != null) "1 Activo" else "Sin ruta",
                subtitulo = taxiViewModel.viajeActual?.destino ?: "Esperando solicitud",
                icono = Icons.Default.Route,
                modifier = Modifier.weight(1f)
            )
            TarjetaMetricaAdmin(
                titulo = "Reportes usuarios",
                valor = "$reportesPendientes pendientes",
                subtitulo = "Toca para revisar",
                icono = Icons.Default.ReportProblem,
                modifier = Modifier
                    .weight(1f)
                    .clickable { alIrAReportes() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Monitoreo GPS de unidades activas",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(22.dp))
        ) {
            val destinoActivo = taxiViewModel.lugaresDisponibles.find {
                it.nombre == taxiViewModel.viajeActual?.destino
            }
            MapaInteractivoTaxi(
                conductores = taxiViewModel.listaConductores,
                destinoSeleccionado = destinoActivo,
                enViajeActivo = taxiViewModel.viajeActual != null
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                    .border(1.dp, AmarilloPrincipal, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "$conductoresActivos taxis visibles",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    color = AmarilloPrincipal
                )
            }
        }
    }
}

@Composable
private fun TarjetaMetricaAdmin(
    titulo: String,
    valor: String,
    subtitulo: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = titulo,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = AmarilloPrincipal,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = valor,
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitulo,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            color = AmarilloPrincipal,
            maxLines = 1
        )
    }
}

// =============================================================================
// PESTAÑA 2: GESTIÓN DE CONDUCTORES + ALTA DE NUEVAS UNIDADES
// =============================================================================
@Composable
private fun VistaConductoresAdmin(taxiViewModel: TaxiViewModel) {
    var mostrarFormularioAlta by remember { mutableStateOf(false) }
    var nuevoNombre by remember { mutableStateOf("") }
    var nuevoModelo by remember { mutableStateOf("") }
    var nuevasPlacas by remember { mutableStateOf("") }
    var nuevoTelefono by remember { mutableStateOf("") }

    var conductorEditandoNota by remember { mutableStateOf<Conductor?>(null) }
    var textoNotaTemp by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 95.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Conductores",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Activa, suspende o registra nuevas unidades",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { mostrarFormularioAlta = !mostrarFormularioAlta },
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AmarilloPrincipal,
                    contentColor = Color.Black
                )
            ) {
                Icon(
                    imageVector = if (mostrarFormularioAlta) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (mostrarFormularioAlta) "Cerrar" else "Registrar",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        AnimatedVisibility(visible = mostrarFormularioAlta) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.5.dp, AmarilloPrincipal, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Dar de alta nuevo conductor y unidad",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = AmarilloPrincipal
                )

                OutlinedTextField(
                    value = nuevoNombre,
                    onValueChange = { nuevoNombre = it },
                    placeholder = { Text("Nombre completo del chofer", color = MaterialTheme.colorScheme.onSurfaceVariant) },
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

                OutlinedTextField(
                    value = nuevoModelo,
                    onValueChange = { nuevoModelo = it },
                    placeholder = { Text("Vehículo (Ej. Nissan Versa Blanco)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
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

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nuevasPlacas,
                        onValueChange = { nuevasPlacas = it },
                        placeholder = { Text("Placas (A-123-BCD)", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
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
                        value = nuevoTelefono,
                        onValueChange = { nuevoTelefono = it },
                        placeholder = { Text("Teléfono", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f),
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

                Button(
                    onClick = {
                        taxiViewModel.registrarNuevoConductor(
                            nombre = nuevoNombre,
                            modeloAuto = nuevoModelo,
                            placas = nuevasPlacas,
                            telefono = nuevoTelefono
                        )
                        nuevoNombre = ""
                        nuevoModelo = ""
                        nuevasPlacas = ""
                        nuevoTelefono = ""
                        mostrarFormularioAlta = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmarilloPrincipal,
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        text = "Guardar y activar en el mapa",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        taxiViewModel.listaConductores.forEach { conductor ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .bordeLuminosoActivo(
                        activo = conductor.activo,
                        shape = RoundedCornerShape(18.dp),
                        grosorActivo = 1.5.dp,
                        elevacionGlow = 8.dp
                    )
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = conductor.nombre,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${conductor.modeloAuto} • Placas: ${conductor.placas}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "★ ${conductor.calificacion} (${conductor.viajesCompletados} viajes) • Tel: ${conductor.telefono}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmarilloPrincipal
                        )
                    }

                    Switch(
                        checked = conductor.activo,
                        onCheckedChange = {
                            taxiViewModel.alternarEstadoConductor(conductor.id)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = AmarilloPrincipal,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable {
                            conductorEditandoNota = conductor
                            textoNotaTemp = conductor.observacionesAdmin
                        }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "EXPEDIENTE / OBSERVACIONES (Toca para editar)",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = AmarilloPrincipal
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = conductor.observacionesAdmin,
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar nota",
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    if (conductorEditandoNota != null) {
        AlertDialog(
            onDismissRequest = { conductorEditandoNota = null },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "Expediente de ${conductorEditandoNota?.nombre}",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = AmarilloPrincipal
                )
            },
            text = {
                OutlinedTextField(
                    value = textoNotaTemp,
                    onValueChange = { textoNotaTemp = it },
                    label = { Text("Observación o seguimiento", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    minLines = 3,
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
                        conductorEditandoNota?.let {
                            taxiViewModel.actualizarObservacionConductor(it.id, textoNotaTemp)
                        }
                        conductorEditandoNota = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmarilloPrincipal,
                        contentColor = Color.Black
                    )
                ) {
                    Text("Guardar nota", fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

// =============================================================================
// PESTAÑA 3: FINANZAS Y CORTE DE COMISIÓN (10% APP / 90% CONDUCTORES)
// =============================================================================
@Composable
private fun VistaFinanzasAdmin(taxiViewModel: TaxiViewModel) {
    val volumenBruto = taxiViewModel.historialViajes.sumOf { it.montoTotal }
    val comisionApp10 = taxiViewModel.historialViajes.sumOf { it.comisionApp }
    val pagoConductores90 = taxiViewModel.historialViajes.sumOf { it.gananciaConductor }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 95.dp)
    ) {
        Text(
            text = "Finanzas",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 21.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Corte de ingresos y retención del 10% por viaje",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(18.dp))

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
            Text(
                text = "RECAUDACIÓN TAXI SEGURO (COMISIÓN 10%)",
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$${comisionApp10} MXN",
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
                    text = "Bruto: $${volumenBruto.toInt()} MXN",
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
                    text = "Choferes (90%): $${pagoConductores90} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp,
                    color = Color.Black,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Auditoría de viajes y métodos de pago",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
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
                    text = "Aún no hay viajes liquidados en esta sesión.",
                    fontFamily = Montserrat,
                    fontSize = 14.sp,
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
                            text = "${viaje.id} • ${viaje.destino}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "+$${viaje.comisionApp} MXN (10%)",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = AmarilloPrincipal,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cobro total: $${viaje.montoTotal.toInt()} MXN (${viaje.metodoPago.etiqueta}) • Chofer (90%): $${viaje.gananciaConductor} MXN",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Unidad: ${viaje.conductorAsignado?.nombre ?: "Asignado"} • Pasajero: ${viaje.correoPasajero}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// =============================================================================
// PESTAÑA 4: REPORTES DE PASAJEROS Y CIERRE DE SESIÓN
// =============================================================================
@Composable
private fun VistaReportesYCuentaAdmin(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    // NUEVA VARIABLE PARA EL MENÚ DE TEMA
    var mostrarMenuTema by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .padding(bottom = 95.dp)
    ) {
        Text(
            text = "Reportes y Cuenta",
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Incidencias enviadas por los pasajeros desde la app",
            fontFamily = Montserrat,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (taxiViewModel.listaReportes.isEmpty()) {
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
                    imageVector = Icons.Default.Verified,
                    contentDescription = null,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Sin reportes pendientes",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Cuando un pasajero envíe un reporte desde su pestaña Cuenta, aparecerá aquí con su folio.",
                    fontFamily = Montserrat,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            taxiViewModel.listaReportes.forEach { rep ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .bordeLuminosoActivo(
                            activo = !rep.atendidoPorAdmin,
                            shape = RoundedCornerShape(16.dp),
                            grosorActivo = 1.6.dp,
                            elevacionGlow = 8.dp
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .then(
                            if (rep.atendidoPorAdmin) {
                                Modifier.border(1.2.dp, VerdeExito, RoundedCornerShape(16.dp))
                            } else Modifier
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${rep.folio} • ${rep.motivo}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = AmarilloPrincipal
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (rep.atendidoPorAdmin) VerdeExito else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { taxiViewModel.marcarReporteComoAtendido(rep.folio) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (rep.atendidoPorAdmin) "Atendido" else "Marcar atendido",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = if (rep.atendidoPorAdmin) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Unidad reportada: ${rep.conductorInvolucrado} • Usuario: ${rep.correoPasajero}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = rep.descripcion,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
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
                        text = "Apariencia",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = taxiViewModel.themeMode.label,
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
                                text = modo.label,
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