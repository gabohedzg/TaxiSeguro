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
import com.example.taxiseguro.logica.AppLanguage
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.logica.ThemeMode
import com.example.taxiseguro.modelos.Conductor
import com.example.taxiseguro.ui.theme.*

@Composable
fun PantallaAdmin(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
    val itemsNavegacion = remember(taxiViewModel.idiomaActual) {
        listOf(
            ItemBarraOvalada("resumen", taxiViewModel.tr("Resumen"), Icons.Default.Dashboard),
            ItemBarraOvalada("conductores", taxiViewModel.tr("Conductores"), Icons.Default.DirectionsCar),
            ItemBarraOvalada("finanzas", taxiViewModel.tr("Finanzas"), Icons.Default.InsertChart),
            ItemBarraOvalada("reportes", taxiViewModel.tr("Reportes"), Icons.Default.AdminPanelSettings)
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

// unidades de maravatío y resumen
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
    val alertaSOSActiva = taxiViewModel.listaReportes.firstOrNull {
        !it.atendidoPorAdmin && it.motivo.contains("SOS", ignoreCase = true)
    }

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
                    text = taxiViewModel.tr("Panel de Control"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = taxiViewModel.tr("Operación en tiempo real • Maravatío, Mich."),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = AmarilloPrincipal
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🚨 BANNER DE ALERTA SOS EN TIEMPO REAL
        if (alertaSOSActiva != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(RojoError)
                    .clickable { alIrAReportes() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${alertaSOSActiva.motivo} • ${alertaSOSActiva.folio}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = "${alertaSOSActiva.conductorInvolucrado} • ${taxiViewModel.tr("Toca para atender")}",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TarjetaMetricaAdmin(
                titulo = taxiViewModel.tr("Unidades activas"),
                valor = "$conductoresActivos / $totalConductores",
                subtitulo = taxiViewModel.tr("En servicio ahora"),
                icono = Icons.Default.LocalTaxi,
                modifier = Modifier
                    .weight(1f)
                    .clickable { alIrAConductores() }
            )
            TarjetaMetricaAdmin(
                titulo = taxiViewModel.tr("Comisión App (10%)"),
                valor = "$${String.format("%.2f", comisionTotalApp)} MXN",
                subtitulo = "${taxiViewModel.historialViajes.size} ${taxiViewModel.tr("viajes cerrados")}",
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
                titulo = taxiViewModel.tr("Viaje en curso"),
                valor = if (taxiViewModel.viajeActual != null) taxiViewModel.tr("1 Activo") else taxiViewModel.tr("Sin ruta"),
                subtitulo = if (taxiViewModel.viajeActual != null) taxiViewModel.tr(taxiViewModel.viajeActual!!.destino) else taxiViewModel.tr("Esperando solicitud"),
                icono = Icons.Default.Route,
                modifier = Modifier.weight(1f)
            )
            TarjetaMetricaAdmin(
                titulo = taxiViewModel.tr("Reportes usuarios"),
                valor = "$reportesPendientes ${taxiViewModel.tr("pendientes")}",
                subtitulo = taxiViewModel.tr("Toca para revisar"),
                icono = Icons.Default.ReportProblem,
                modifier = Modifier
                    .weight(1f)
                    .clickable { alIrAReportes() }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = taxiViewModel.tr("Monitoreo GPS de unidades activas"),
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
                    text = "$conductoresActivos ${taxiViewModel.tr("taxis visibles")}",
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

// gestión de conductores y coautores en tiempo real
@Composable
private fun VistaConductoresAdmin(taxiViewModel: TaxiViewModel) {
    var mostrarFormularioAlta by remember { mutableStateOf(false) }
    var nuevoNombre by remember { mutableStateOf("") }
    var nuevoModelo by remember { mutableStateOf("") }
    var nuevasPlacas by remember { mutableStateOf("") }
    var nuevoTelefono by remember { mutableStateOf("") }
    var nuevosCoautores by remember { mutableStateOf("") }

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
                    text = taxiViewModel.tr("Conductores"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = taxiViewModel.tr("Activa, suspende o registra nuevas unidades y coautores"),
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
                    text = if (mostrarFormularioAlta) taxiViewModel.tr("Cerrar") else taxiViewModel.tr("Registrar"),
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
                    text = taxiViewModel.tr("Dar de alta nuevo conductor y coautores"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = AmarilloPrincipal
                )

                OutlinedTextField(
                    value = nuevoNombre,
                    onValueChange = { nuevoNombre = it },
                    placeholder = { Text(taxiViewModel.tr("Nombre completo del chofer"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
                    placeholder = { Text(taxiViewModel.tr("Vehículo (Ej. Nissan Versa Blanco)"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
                        placeholder = { Text(taxiViewModel.tr("Placas (A-123-BCD)"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
                        placeholder = { Text(taxiViewModel.tr("Teléfono"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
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

                OutlinedTextField(
                    value = nuevosCoautores,
                    onValueChange = { nuevosCoautores = it },
                    placeholder = { Text(taxiViewModel.tr("Coautores / Socios (separados por coma)"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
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

                Button(
                    onClick = {
                        taxiViewModel.registrarNuevoConductor(
                            nombre = nuevoNombre,
                            modeloAuto = nuevoModelo,
                            placas = nuevasPlacas,
                            telefono = nuevoTelefono,
                            coautoresTexto = nuevosCoautores
                        )
                        nuevoNombre = ""
                        nuevoModelo = ""
                        nuevasPlacas = ""
                        nuevoTelefono = ""
                        nuevosCoautores = ""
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
                        text = taxiViewModel.tr("Guardar y activar en el mapa"),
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
                            text = "${conductor.modeloAuto} • ${taxiViewModel.tr("Placas: ")}${conductor.placas}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "★ ${conductor.calificacion} (${conductor.viajesCompletados} ${taxiViewModel.tr("viajes")}) • ${taxiViewModel.tr("Tel: ")}${conductor.telefono}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = AmarilloPrincipal
                        )
                        if (conductor.coautores.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${taxiViewModel.tr("Coautores: ")}${conductor.coautores.joinToString(", ")}",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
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
                            text = taxiViewModel.tr("EXPEDIENTE / OBSERVACIONES (Toca para editar)"),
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
                    text = "${taxiViewModel.tr("Expediente de ")}${conductorEditandoNota?.nombre}",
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
                    label = { Text(taxiViewModel.tr("Observación o seguimiento"), color = MaterialTheme.colorScheme.onSurfaceVariant) },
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
                    Text(taxiViewModel.tr("Guardar nota"), fontFamily = Montserrat, fontWeight = FontWeight.ExtraBold)
                }
            }
        )
    }
}

// finanzas y comisiones en tiempo real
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
            text = taxiViewModel.tr("Finanzas"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 21.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = taxiViewModel.tr("Corte de ingresos y retención del 10% por viaje"),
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
                text = taxiViewModel.tr("RECAUDACIÓN TAXI SEGURO (COMISIÓN 10%)"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$${String.format("%.2f", comisionApp10)} MXN",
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
                    text = "${taxiViewModel.tr("Bruto: ")}$${volumenBruto.toInt()} MXN",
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
                    text = "${taxiViewModel.tr("Choferes (90%): ")}$${String.format("%.2f", pagoConductores90)} MXN",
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
            text = taxiViewModel.tr("Balance por Unidad y Coautores"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(8.dp))

        taxiViewModel.listaConductores.forEach { cond ->
            val viajesCond = taxiViewModel.historialViajes.filter {
                it.conductorNombre.equals(cond.nombre, ignoreCase = true)
            }
            val generadoBruto = viajesCond.sumOf { it.montoTotal }
            val comisionGenerada = viajesCond.sumOf { it.comisionApp }
            val netoChofer = viajesCond.sumOf { it.gananciaConductor }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${cond.nombre} (${cond.placas})",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.5.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (cond.coautores.isNotEmpty()) {
                            Text(
                                text = "${taxiViewModel.tr("Coautores: ")}${cond.coautores.joinToString(", ")}",
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = AmarilloPrincipal
                            )
                        }
                    }
                    Text(
                        text = "+$${String.format("%.2f", comisionGenerada)} MXN",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        color = VerdeExito
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${viajesCond.size} ${taxiViewModel.tr("viajes")} • ${taxiViewModel.tr("Bruto: ")}$${generadoBruto.toInt()} MXN • ${taxiViewModel.tr("Chofer: ")}$${String.format("%.2f", netoChofer)} MXN",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = taxiViewModel.tr("Auditoría de viajes y métodos de pago"),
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
                    text = taxiViewModel.tr("Aún no hay viajes liquidados en esta sesión."),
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
                            text = "${viaje.id} • ${taxiViewModel.tr(viaje.destino)}",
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
                        text = "${taxiViewModel.tr("Cobro total: ")}$${viaje.montoTotal.toInt()} MXN (${taxiViewModel.tr(viaje.metodoPago.etiqueta)}) • ${taxiViewModel.tr("Chofer (90%): ")}$${viaje.gananciaConductor} MXN",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${taxiViewModel.tr("Unidad: ")}${viaje.conductorNombre} • ${taxiViewModel.tr("Pasajero: ")}${viaje.correoPasajero}",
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

// reportes y cierre de sesión
@Composable
private fun VistaReportesYCuentaAdmin(
    taxiViewModel: TaxiViewModel,
    alCerrarSesion: () -> Unit
) {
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
            text = taxiViewModel.tr("Reportes y Cuenta"),
            fontFamily = Montserrat,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 22.sp,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = taxiViewModel.tr("Incidencias y alertas SOS en tiempo real"),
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
                    text = taxiViewModel.tr("Sin reportes pendientes"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = taxiViewModel.tr("Cuando un pasajero envíe un reporte o active el botón SOS, aparecerá aquí al instante."),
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
                            text = "${rep.folio} • ${taxiViewModel.tr(rep.motivo)}",
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = if (rep.motivo.contains("SOS", ignoreCase = true) && !rep.atendidoPorAdmin) RojoError else AmarilloPrincipal,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (rep.atendidoPorAdmin) VerdeExito else MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { taxiViewModel.marcarReporteComoAtendido(rep.folio) }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (rep.atendidoPorAdmin) taxiViewModel.tr("Atendido") else taxiViewModel.tr("Marcar atendido"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp,
                                color = if (rep.atendidoPorAdmin) Color.Black else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${taxiViewModel.tr("Unidad reportada: ")}${rep.conductorInvolucrado} • ${taxiViewModel.tr("Usuario: ")}${rep.correoPasajero}",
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

        // menu del tema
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

        Spacer(modifier = Modifier.height(14.dp))

        // menu de idioma
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(18.dp))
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