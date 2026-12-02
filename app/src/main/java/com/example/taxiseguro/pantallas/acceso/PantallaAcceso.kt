package com.example.taxiseguro.pantallas.acceso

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
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
            // Barra superior: EcoApp a la izquierda e Idioma a la derecha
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
            Spacer(modifier = Modifier.height(12.dp))

            // Logo animado con proporcion mas ligera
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

                // Selector de Rol para el Registro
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
                    // Solo mostramos Pasajero y Conductor, el Admin no se registra solo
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

            // Alternador de correo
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

            // BOTÓN CON LAS VALIDACIONES ACTUALIZADAS
            Button(
                onClick = {
                    // 1. Validar campos vacíos
                    if (correo.isBlank() || contrasena.isBlank()) {
                        mensajeError = taxiViewModel.tr("Por favor, llena todos los campos.")
                        return@Button
                    }

                    if (modoRegistro && nombre.isBlank()) {
                        mensajeError = taxiViewModel.tr("Por favor, ingresa tu nombre completo.")
                        return@Button
                    }

                    // 2. Validar formato de correo
                    if (!Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches()) {
                        mensajeError = taxiViewModel.tr("El correo electrónico no es válido (ej. usuario@correo.com).")
                        return@Button
                    }

                    // 3. Validar longitud de contraseña (mínimo 6 para Firebase)
                    if (contrasena.length < 6) {
                        mensajeError = taxiViewModel.tr("La contraseña debe tener al menos 6 caracteres.")
                        return@Button
                    }

                    // Si todo está bien, limpiamos errores y procedemos con Firebase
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