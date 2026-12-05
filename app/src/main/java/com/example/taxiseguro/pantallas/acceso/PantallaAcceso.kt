package com.example.taxiseguro.pantallas.acceso

import android.content.Intent
import android.net.Uri
import android.util.Patterns
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.taxiseguro.R
import com.example.taxiseguro.componentes.clickConRebote
import com.example.taxiseguro.logica.TaxiViewModel
import com.example.taxiseguro.ui.theme.*
import kotlinx.coroutines.launch

enum class RolUsuario(val titulo: String, val subtitulo: String, val icono: ImageVector) {
    PASAJERO("Pasajero", "Solicitar viajes", Icons.Default.Person),
    CONDUCTOR("Conductor", "Aceptar rutas", Icons.Default.DirectionsCar),
    ADMIN("Admin", "Gestión y control", Icons.Default.AdminPanelSettings)
}

private enum class SeccionEmpresaModal {
    NOSOTROS,
    MISION_VISION,
    CONTACTO
}

private class OndaToque(
    val centro: Offset,
    val progreso: Animatable<Float, AnimationVector1D> = Animatable(0f)
)

@Composable
fun PantallaAcceso(
    taxiViewModel: TaxiViewModel,
    alIniciarSesionExitoso: (RolUsuario) -> Unit,
    alAbrirEcoApp: () -> Unit
) {
    var rolSeleccionado by remember { mutableStateOf(RolUsuario.PASAJERO) }
    var modoRegistro by remember { mutableStateOf(false) }

    val cuentaDefectoInicial = taxiViewModel.obtenerCuentaPorDefecto(RolUsuario.PASAJERO)
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf(cuentaDefectoInicial.correo) }
    var contrasena by remember { mutableStateOf(cuentaDefectoInicial.contrasena) }
    var mostrarContrasena by remember { mutableStateOf(false) }
    var mensajeError by remember { mutableStateOf<String?>(null) }

    // Menú y cuadro modal independiente para cada apartado
    var mostrarMenuEmpresa by remember { mutableStateOf(false) }
    var seccionEmpresaActiva by remember { mutableStateOf<SeccionEmpresaModal?>(null) }

    val correoValido = correo.contains("@") && correo.contains(".")

    val transicionInfinita = rememberInfiniteTransition(label = "animacionLogoNeon")

    val anguloRotacionNeon by transicionInfinita.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "anguloRotacionNeon"
    )

    val barridoArcoNeon by transicionInfinita.animateFloat(
        initialValue = 75f,
        targetValue = 235f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "barridoArcoNeon"
    )

    val pulsoResplandorNeon by transicionInfinita.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulsoResplandorNeon"
    )

    val ondasActivas = remember { mutableStateListOf<OndaToque>() }
    val coroutineScope = rememberCoroutineScope()

    val colorPistaAnillo = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val evento = awaitPointerEvent(PointerEventPass.Initial)
                        val toque = evento.changes.firstOrNull()
                        if (toque != null && toque.changedToDownIgnoreConsumed()) {
                            val nuevaOnda = OndaToque(centro = toque.position)
                            ondasActivas.add(nuevaOnda)
                            coroutineScope.launch {
                                nuevaOnda.progreso.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(
                                        durationMillis = 650,
                                        easing = FastOutSlowInEasing
                                    )
                                )
                                ondasActivas.remove(nuevaOnda)
                            }
                        }
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AmarilloPrincipal.copy(alpha = 0.22f),
                            AmarilloSecundario.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior: EcoApp a la izquierda | Menú Empresa (3 cuadros separados) e Idioma a la derecha
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, AmarilloPrincipal.copy(alpha = 0.7f), CircleShape)
                        .clickConRebote(escalaPresionado = 0.92f) {
                            alAbrirEcoApp()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "EcoApp",
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .border(1.dp, AmarilloPrincipal.copy(alpha = 0.7f), CircleShape)
                                .clickConRebote(escalaPresionado = 0.92f) {
                                    mostrarMenuEmpresa = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Business,
                                contentDescription = "Información de la empresa",
                                tint = AmarilloPrincipal,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        DropdownMenu(
                            expanded = mostrarMenuEmpresa,
                            onDismissRequest = { mostrarMenuEmpresa = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = taxiViewModel.tr("Nosotros"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.LocalTaxi,
                                        contentDescription = null,
                                        tint = AmarilloPrincipal
                                    )
                                },
                                onClick = {
                                    mostrarMenuEmpresa = false
                                    seccionEmpresaActiva = SeccionEmpresaModal.NOSOTROS
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = taxiViewModel.tr("Misión, Visión y Valores"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = AmarilloPrincipal
                                    )
                                },
                                onClick = {
                                    mostrarMenuEmpresa = false
                                    seccionEmpresaActiva = SeccionEmpresaModal.MISION_VISION
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = taxiViewModel.tr("Contacto (WhatsApp)"),
                                        fontFamily = Montserrat,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                leadingIcon = {
                                    IconoLogoWhatsApp(tamano = 22.dp)
                                },
                                onClick = {
                                    mostrarMenuEmpresa = false
                                    seccionEmpresaActiva = SeccionEmpresaModal.CONTACTO
                                }
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surface)
                            .border(1.dp, AmarilloPrincipal.copy(alpha = 0.7f), CircleShape)
                            .clickable { taxiViewModel.cambiarIdioma() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Idioma",
                            tint = AmarilloPrincipal,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Logo animado
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(156.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val grosorBase = 3.5.dp.toPx()
                    val radioAnillo = (size.minDimension / 2f) - 12.dp.toPx()
                    val diametro = radioAnillo * 2f
                    val topLeftArco = Offset(
                        x = (size.width - diametro) / 2f,
                        y = (size.height - diametro) / 2f
                    )
                    val tamanoArco = androidx.compose.ui.geometry.Size(diametro, diametro)

                    drawCircle(
                        color = colorPistaAnillo,
                        radius = radioAnillo,
                        style = Stroke(width = grosorBase)
                    )

                    drawArc(
                        color = AmarilloPrincipal.copy(alpha = 0.25f * pulsoResplandorNeon),
                        startAngle = anguloRotacionNeon,
                        sweepAngle = barridoArcoNeon,
                        useCenter = false,
                        topLeft = topLeftArco,
                        size = tamanoArco,
                        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                    )

                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                AmarilloSecundario.copy(alpha = 0.7f),
                                AmarilloPrincipal,
                                Color(0xFFFFE082)
                            )
                        ),
                        startAngle = anguloRotacionNeon,
                        sweepAngle = barridoArcoNeon,
                        useCenter = false,
                        topLeft = topLeftArco,
                        size = tamanoArco,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    val radioInterno = radioAnillo - 8.dp.toPx()
                    val diametroInterno = radioInterno * 2f
                    drawArc(
                        color = AmarilloSecundario.copy(alpha = 0.65f * pulsoResplandorNeon),
                        startAngle = -anguloRotacionNeon * 1.4f,
                        sweepAngle = 95f,
                        useCenter = false,
                        topLeft = Offset(
                            x = (size.width - diametroInterno) / 2f,
                            y = (size.height - diametroInterno) / 2f
                        ),
                        size = androidx.compose.ui.geometry.Size(diametroInterno, diametroInterno),
                        style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                var entradaIniciada by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { entradaIniciada = true }

                val escalaEntrada by animateFloatAsState(
                    targetValue = if (entradaIniciada) 1f else 0.72f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "escalaEntradaLogo"
                )
                val alfaEntrada by animateFloatAsState(
                    targetValue = if (entradaIniciada) 1f else 0f,
                    animationSpec = tween(durationMillis = 550, easing = FastOutSlowInEasing),
                    label = "alfaEntradaLogo"
                )

                Box(
                    modifier = Modifier
                        .size(108.dp)
                        .graphicsLayer {
                            scaleX = escalaEntrada
                            scaleY = escalaEntrada
                            alpha = alfaEntrada
                        }
                        .shadow(
                            elevation = 14.dp,
                            shape = CircleShape,
                            ambientColor = AmarilloPrincipal.copy(alpha = pulsoResplandorNeon),
                            spotColor = AmarilloPrincipal
                        )
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(AmarilloPrincipal, AmarilloSecundario)
                            ),
                            shape = CircleShape
                        )
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_taxi_seguro),
                        contentDescription = "Logo Taxi Seguro",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Titulo y subtitulo centrados
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (modoRegistro) taxiViewModel.tr("Crear cuenta") else taxiViewModel.tr("Inicio de sesión"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (modoRegistro) {
                        taxiViewModel.tr("Regístrate para viajar seguro en Maravatío")
                    } else {
                        taxiViewModel.tr("Ingresa con tu cuenta de Taxi Seguro")
                    },
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (modoRegistro) {
                Text(
                    text = taxiViewModel.tr("Nombre completo"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        mensajeError = null
                    },
                    textStyle = TextStyle(
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    placeholder = {
                        Text(
                            text = taxiViewModel.tr("Ej. Omar Soto"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Normal,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = AmarilloPrincipal,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        cursorColor = AmarilloPrincipal
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = taxiViewModel.tr("¿Qué tipo de cuenta deseas crear?"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val rolesDisponibles = listOf(RolUsuario.PASAJERO, RolUsuario.CONDUCTOR)
                    rolesDisponibles.forEach { rol ->
                        val isSelected = rolSeleccionado == rol
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) AmarilloPrincipal.copy(alpha = 0.2f)
                                    else MaterialTheme.colorScheme.surface
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) AmarilloPrincipal else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { rolSeleccionado = rol }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = taxiViewModel.tr(rol.titulo),
                                fontFamily = Montserrat,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp,
                                color = if (isSelected) AmarilloPrincipal else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = taxiViewModel.tr("Correo electrónico"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = correo,
                onValueChange = {
                    correo = it
                    mensajeError = null
                },
                textStyle = TextStyle(
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                placeholder = {
                    Text(
                        text = "usuario@taxiseguro.com",
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                trailingIcon = {
                    if (correoValido) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Correo válido",
                            tint = AmarilloPrincipal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = AmarilloPrincipal,
                    unfocusedBorderColor = if (correoValido) AmarilloPrincipal.copy(alpha = 0.8f) else MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = AmarilloPrincipal
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = taxiViewModel.tr("Contraseña"),
                fontFamily = Montserrat,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.Start)
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedTextField(
                value = contrasena,
                onValueChange = {
                    contrasena = it
                    mensajeError = null
                },
                textStyle = TextStyle(
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                placeholder = {
                    Text(
                        text = taxiViewModel.tr("Introduce tu contraseña"),
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                visualTransformation = if (mostrarContrasena) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
                        Icon(
                            imageVector = if (mostrarContrasena) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Mostrar contraseña",
                            tint = AmarilloPrincipal
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = AmarilloPrincipal,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    cursorColor = AmarilloPrincipal
                )
            )

            if (!modoRegistro) {
                Spacer(modifier = Modifier.height(10.dp))
                val cuentasRapidas = listOf(
                    taxiViewModel.obtenerCuentaPorDefecto(RolUsuario.PASAJERO),
                    taxiViewModel.obtenerCuentaPorDefecto(RolUsuario.CONDUCTOR),
                    taxiViewModel.obtenerCuentaPorDefecto(RolUsuario.ADMIN)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickConRebote(escalaPresionado = 0.97f) {
                            val actualIdx = cuentasRapidas.indexOfFirst {
                                it.correo.equals(correo.trim(), ignoreCase = true)
                            }
                            val siguiente = cuentasRapidas[(actualIdx + 1) % cuentasRapidas.size]
                            rolSeleccionado = siguiente.rol
                            correo = siguiente.correo
                            contrasena = siguiente.contrasena
                            mensajeError = null
                        }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Key,
                        contentDescription = null,
                        tint = AmarilloPrincipal,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = taxiViewModel.tr("Toca para alternar correo de prueba: ") + correo.ifBlank { cuentasRapidas.first().correo },
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Normal,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (mensajeError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = mensajeError!!,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = RojoError,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = {
                    if (correo.isBlank() || contrasena.isBlank()) {
                        mensajeError = taxiViewModel.tr("Por favor, llena todos los campos.")
                        return@Button
                    }

                    if (modoRegistro && nombre.isBlank()) {
                        mensajeError = taxiViewModel.tr("Por favor, ingresa tu nombre completo.")
                        return@Button
                    }

                    if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) {
                        mensajeError = taxiViewModel.tr("El correo electrónico no es válido (ej. usuario@correo.com).")
                        return@Button
                    }

                    if (contrasena.length < 6) {
                        mensajeError = taxiViewModel.tr("La contraseña debe tener al menos 6 caracteres.")
                        return@Button
                    }

                    mensajeError = null

                    if (modoRegistro) {
                        taxiViewModel.registrarCuentaPorCorreo(
                            nombre = nombre,
                            correo = correo,
                            contrasena = contrasena,
                            rol = rolSeleccionado,
                            alExito = { rolRegistrado ->
                                rolSeleccionado = rolRegistrado
                                alIniciarSesionExitoso(rolRegistrado)
                            },
                            alError = { mensaje ->
                                mensajeError = mensaje
                            }
                        )
                    } else {
                        taxiViewModel.autenticarPorCorreo(
                            correo = correo,
                            contrasena = contrasena,
                            alExito = { rolDetectado ->
                                rolSeleccionado = rolDetectado
                                alIniciarSesionExitoso(rolDetectado)
                            },
                            alError = { mensaje ->
                                mensajeError = mensaje
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(AmarilloPrincipal, AmarilloSecundario)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (modoRegistro) {
                            taxiViewModel.tr("Crear cuenta")
                        } else {
                            taxiViewModel.tr("Iniciar sesión")
                        },
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        modoRegistro = !modoRegistro
                        mensajeError = null
                        if (!modoRegistro) {
                            val cuentaDef = taxiViewModel.obtenerCuentaPorDefecto(rolSeleccionado)
                            correo = cuentaDef.correo
                            contrasena = cuentaDef.contrasena
                        } else {
                            correo = ""
                            contrasena = ""
                        }
                    }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (modoRegistro) taxiViewModel.tr("¿Ya tienes cuenta? ") else taxiViewModel.tr("¿No tienes cuenta? "),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Normal,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = if (modoRegistro) taxiViewModel.tr("Inicia sesión") else taxiViewModel.tr("Regístrate"),
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = AmarilloPrincipal
                )
            }
        }

        // 3 CUADROS CENTRADOS INDEPENDIENTES SEGÚN LA OPCIÓN ELEGIDA
        seccionEmpresaActiva?.let { seccion ->
            DialogoCuadroEmpresa(
                seccion = seccion,
                taxiViewModel = taxiViewModel,
                alCambiarSeccion = { seccionEmpresaActiva = it },
                alCerrar = { seccionEmpresaActiva = null }
            )
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            ondasActivas.forEach { onda ->
                val p = onda.progreso.value
                val opacidad = (1f - p).coerceIn(0f, 1f)
                val radioPrincipal = 6.dp.toPx() + 58.dp.toPx() * p

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AmarilloPrincipal.copy(alpha = opacidad * 0.35f),
                            AmarilloSecundario.copy(alpha = opacidad * 0.12f),
                            Color.Transparent
                        ),
                        center = onda.centro,
                        radius = radioPrincipal.coerceAtLeast(2f)
                    ),
                    center = onda.centro,
                    radius = radioPrincipal
                )

                drawCircle(
                    color = AmarilloPrincipal.copy(alpha = opacidad * 0.9f),
                    radius = radioPrincipal,
                    center = onda.centro,
                    style = Stroke(width = (3.2f * (1f - p * 0.6f)).dp.toPx())
                )

                val pSecundario = ((p - 0.15f) / 0.85f).coerceIn(0f, 1f)
                if (p > 0.15f) {
                    val opacidadSec = (1f - pSecundario).coerceIn(0f, 1f)
                    val radioSecundario = 4.dp.toPx() + 38.dp.toPx() * pSecundario
                    drawCircle(
                        color = AmarilloSecundario.copy(alpha = opacidadSec * 0.75f),
                        radius = radioSecundario,
                        center = onda.centro,
                        style = Stroke(width = (2.0f * (1f - pSecundario * 0.5f)).dp.toPx())
                    )
                }

                if (p < 0.45f) {
                    val opacidadCentro = (1f - (p / 0.45f)).coerceIn(0f, 1f)
                    drawCircle(
                        color = Color.White.copy(alpha = opacidadCentro * 0.85f),
                        radius = (6f * opacidadCentro).dp.toPx(),
                        center = onda.centro
                    )
                }
            }
        }
    }
}

// =============================================================================
// LOGO VECTORIAL ESTILO WHATSAPP (BURBUJA VERDE + AURICULAR TELEFÓNICO)
// =============================================================================
@Composable
private fun IconoLogoWhatsApp(
    tamano: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val verdeWhatsApp = Color(0xFF25D366)
    Box(
        modifier = modifier.size(tamano),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radio = size.minDimension * 0.44f
            val centro = Offset(size.width * 0.52f, size.height * 0.48f)

            // Círculo principal verde WhatsApp
            drawCircle(
                color = verdeWhatsApp,
                radius = radio,
                center = centro
            )

            // Cola inferior izquierda de la burbuja de chat
            val cola = Path().apply {
                moveTo(centro.x - radio * 0.65f, centro.y + radio * 0.55f)
                lineTo(size.width * 0.10f, size.height * 0.90f)
                lineTo(centro.x - radio * 0.15f, centro.y + radio * 0.88f)
                close()
            }
            drawPath(path = cola, color = verdeWhatsApp)
        }

        Icon(
            imageVector = Icons.Default.Phone,
            contentDescription = "WhatsApp",
            tint = Color.White,
            modifier = Modifier
                .size(tamano * 0.52f)
                .offset(x = (tamano * 0.02f), y = (-tamano * 0.02f))
        )
    }
}

// =============================================================================
// DIÁLOGO CENTRAL INDEPENDIENTE PARA CADA APARTADO
// =============================================================================
@Composable
private fun DialogoCuadroEmpresa(
    seccion: SeccionEmpresaModal,
    taxiViewModel: TaxiViewModel,
    alCambiarSeccion: (SeccionEmpresaModal) -> Unit,
    alCerrar: () -> Unit
) {
    val context = LocalContext.current
    val verdeWhatsApp = Color(0xFF25D366)

    val valores = remember(taxiViewModel.idiomaActual) {
        listOf(
            taxiViewModel.tr("Seguridad") to taxiViewModel.tr("Priorizamos la tranquilidad de pasajeros y conductores en cada trayecto mediante códigos de verificación y trazabilidad visual del viaje."),
            taxiViewModel.tr("Transparencia") to taxiViewModel.tr("Promovemos reglas claras en tarifas, rutas y ganancias, asignando el 90% del ingreso al conductor y el 10% a la operación de la plataforma."),
            taxiViewModel.tr("Compromiso local") to taxiViewModel.tr("Diseñamos pensando en el contexto, las calles y las dinámicas cotidianas de Maravatío, Michoacán."),
            taxiViewModel.tr("Usabilidad") to taxiViewModel.tr("Apostamos por interfaces intuitivas, rápidas y de alto contraste que faciliten su uso en el día a día."),
            taxiViewModel.tr("Responsabilidad") to taxiViewModel.tr("Actuamos con ética, orden y enfoque de mejora continua tanto en el desarrollo del software como en el servicio a la comunidad.")
        )
    }

    Dialog(
        onDismissRequest = alCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(24.dp),
                    ambientColor = if (seccion == SeccionEmpresaModal.CONTACTO) verdeWhatsApp.copy(alpha = 0.35f) else AmarilloPrincipal.copy(alpha = 0.35f),
                    spotColor = if (seccion == SeccionEmpresaModal.CONTACTO) verdeWhatsApp else AmarilloPrincipal
                )
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.5.dp,
                    color = if (seccion == SeccionEmpresaModal.CONTACTO) verdeWhatsApp else AmarilloPrincipal,
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cabecera del cuadro central con botón cerrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (seccion) {
                            SeccionEmpresaModal.NOSOTROS -> taxiViewModel.tr("Nosotros")
                            SeccionEmpresaModal.MISION_VISION -> taxiViewModel.tr("Identidad y Valores")
                            SeccionEmpresaModal.CONTACTO -> taxiViewModel.tr("Contacto Directo")
                        },
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = if (seccion == SeccionEmpresaModal.CONTACTO) verdeWhatsApp else AmarilloPrincipal
                    )

                    IconButton(
                        onClick = alCerrar,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = taxiViewModel.tr("Cerrar"),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                when (seccion) {
                    // CUADRO 1: NOSOTROS
                    SeccionEmpresaModal.NOSOTROS -> {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .clip(CircleShape)
                                .background(AmarilloPrincipal.copy(alpha = 0.16f))
                                .border(1.5.dp, AmarilloPrincipal, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocalTaxi,
                                contentDescription = null,
                                tint = AmarilloPrincipal,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = taxiViewModel.tr("Taxi Seguro • Maravatío"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = taxiViewModel.tr("Taxi Seguro es una aplicación móvil de transporte diseñada específicamente para modernizar y facilitar el servicio de taxis locales en Maravatío, Michoacán. La plataforma conecta de forma rápida y directa a los usuarios con conductores locales previamente registrados y verificados, ofreciendo una alternativa de movilidad segura, eficiente y confiable a través de una interfaz intuitiva y fácil de usar."),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Justify
                        )
                    }

                    // CUADRO 2: MISIÓN, VISIÓN Y VALORES
                    SeccionEmpresaModal.MISION_VISION -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = taxiViewModel.tr("Misión"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = AmarilloPrincipal
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = taxiViewModel.tr("Brindar un servicio de transporte seguro, eficiente y accesible para los habitantes de Maravatío mediante una plataforma tecnológica que conecte de manera confiable a pasajeros con taxistas locales. Buscamos mejorar la movilidad urbana, apoyar la economía de los conductores de la región y garantizar la tranquilidad de todos nuestros usuarios en cada viaje."),
                                    fontFamily = Montserrat,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = taxiViewModel.tr("Visión"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = AmarilloPrincipal
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = taxiViewModel.tr("Convertirnos en la aplicación líder de movilidad en Maravatío y sus alrededores, siendo reconocidos por nuestra innovación, compromiso con la seguridad ciudadana y la mejora continua del ecosistema de transporte local. Aspiramos a establecer un nuevo estándar de calidad en el servicio de taxis en Michoacán."),
                                    fontFamily = Montserrat,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Text(
                                text = taxiViewModel.tr("Nuestros Valores"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = AmarilloPrincipal
                            )

                            valores.forEach { (titulo, desc) ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 6.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(AmarilloPrincipal)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = titulo,
                                            fontFamily = Montserrat,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = desc,
                                            fontFamily = Montserrat,
                                            fontSize = 12.sp,
                                            lineHeight = 16.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // CUADRO 3: CONTACTO EXCLUSIVO CON LOGO GRANDE DE WHATSAPP Y MARCACIÓN
                    SeccionEmpresaModal.CONTACTO -> {
                        IconoLogoWhatsApp(tamano = 76.dp)

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = taxiViewModel.tr("Atención Oficial Taxi Seguro"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = taxiViewModel.tr("Maravatío de Ocampo, Michoacán"),
                            fontFamily = Montserrat,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Botón 1: Abrir chat de WhatsApp directo
                        Button(
                            onClick = {
                                runCatching {
                                    val urlWhatsApp = "https://wa.me/524427883500?text=Hola%20Taxi%20Seguro,%20me%20gustar%C3%ADa%20solicitar%20informaci%C3%B3n."
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(urlWhatsApp)))
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = verdeWhatsApp,
                                contentColor = Color.White
                            )
                        ) {
                            IconoLogoWhatsApp(tamano = 24.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = taxiViewModel.tr("WhatsApp: 442 788 3500"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Botón 2: Llamar / Marcar directamente al teléfono
                        OutlinedButton(
                            onClick = {
                                runCatching {
                                    val intentMarcar = Intent(Intent.ACTION_DIAL, Uri.parse("tel:4427883500"))
                                    context.startActivity(intentMarcar)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = androidx.compose.foundation.BorderStroke(1.2.dp, verdeWhatsApp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneInTalk,
                                contentDescription = taxiViewModel.tr("Llamar"),
                                tint = verdeWhatsApp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = taxiViewModel.tr("Llamar al 442 788 3500"),
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Botón 3: Correo oficial
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable {
                                    runCatching {
                                        val intentCorreo = Intent(Intent.ACTION_SENDTO).apply {
                                            data = Uri.parse("mailto:taxiSeguro@gmail.com")
                                        }
                                        context.startActivity(intentCorreo)
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = taxiViewModel.tr("Correo"),
                                tint = AmarilloPrincipal,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = taxiViewModel.tr("Correo electrónico"),
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "taxiSeguro@gmail.com",
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.OpenInNew,
                                contentDescription = null,
                                tint = AmarilloPrincipal,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Selector rápido inferior para cambiar entre los 3 cuadros sin cerrar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val pestanas = listOf(
                        SeccionEmpresaModal.NOSOTROS to taxiViewModel.tr("Nosotros"),
                        SeccionEmpresaModal.MISION_VISION to taxiViewModel.tr("Misión/Visión"),
                        SeccionEmpresaModal.CONTACTO to taxiViewModel.tr("Contacto")
                    )
                    pestanas.forEach { (item, etiqueta) ->
                        val activo = seccion == item
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (activo) {
                                        if (item == SeccionEmpresaModal.CONTACTO) verdeWhatsApp else AmarilloPrincipal
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .clickable { alCambiarSeccion(item) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = etiqueta,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (activo) {
                                    if (item == SeccionEmpresaModal.CONTACTO) Color.White else Color.Black
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}