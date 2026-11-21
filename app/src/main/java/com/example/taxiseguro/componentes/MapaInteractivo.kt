package com.example.taxiseguro.componentes

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme // <-- IMPORT CORREGIDO
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalTaxi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color // <-- IMPORT AGREGADO
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.taxiseguro.R
import com.example.taxiseguro.modelos.Conductor
import com.example.taxiseguro.modelos.LugarMaravatio
import com.example.taxiseguro.ui.theme.*

@Composable
fun MapaInteractivoTaxi(
    conductores: List<Conductor>,
    destinoSeleccionado: LugarMaravatio?,
    enViajeActivo: Boolean = false,
    modifier: Modifier = Modifier
) {
    MapaInteractivoMaravatio(
        conductoresActivos = conductores,
        destinoSeleccionado = destinoSeleccionado,
        enViajeActivo = enViajeActivo,
        modifier = modifier
    )
}

@Composable
fun MapaInteractivoMaravatio(
    conductoresActivos: List<Conductor>,
    destinoSeleccionado: LugarMaravatio?,
    enViajeActivo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val esModoOscuro = isSystemInDarkTheme()

    // Colores extraídos para usarlos dentro del Canvas (que no acepta MaterialTheme directo)
    val colorContraste = if (esModoOscuro) Color.Black else Color.White
    val colorFondoEtiquetas = MaterialTheme.colorScheme.surface
    val colorTextoEtiquetas = MaterialTheme.colorScheme.onSurface

    val transicion = rememberInfiniteTransition(label = "mapaAnimacion")

    val derivaTaxi by transicion.animateFloat(
        initialValue = -0.022f,
        targetValue = 0.022f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "derivaTaxi"
    )

    val pulsoPin by transicion.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulsoPin"
    )

    val faseGuiones by transicion.animateFloat(
        initialValue = 40f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "faseGuiones"
    )

    val origenX = 0.50f
    val origenY = 0.58f

    val zonasTaxis = listOf(
        Pair(0.20f, 0.28f),
        Pair(0.80f, 0.34f),
        Pair(0.22f, 0.78f),
        Pair(0.78f, 0.76f)
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val anchoTotal = maxWidth
        val altoTotal = maxHeight

        // 1. Imagen de fondo del mapa
        Image(
            painter = painterResource(id = R.drawable.mapa_base),
            contentDescription = "Mapa de Maravatío",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Capa sutil para dar contraste
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (esModoOscuro) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.1f)
                )
        )

        // 2. Ruta animada y pines en Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val puntoOrigen = Offset(size.width * origenX, size.height * origenY)

            drawCircle(
                color = AmarilloPrincipal.copy(alpha = (1f - pulsoPin) * 0.45f),
                radius = 40.dp.toPx() * pulsoPin,
                center = puntoOrigen
            )

            destinoSeleccionado?.let { destino ->
                val puntoDestino = Offset(
                    x = size.width * destino.coordX,
                    y = size.height * destino.coordY
                )
                val puntoControl = Offset(
                    x = (puntoOrigen.x + puntoDestino.x) / 2f,
                    y = minOf(puntoOrigen.y, puntoDestino.y) - 55.dp.toPx()
                )

                val rutaPath = Path().apply {
                    moveTo(puntoOrigen.x, puntoOrigen.y)
                    quadraticTo(
                        puntoControl.x,
                        puntoControl.y,
                        puntoDestino.x,
                        puntoDestino.y
                    )
                }

                // Usamos colorContraste en lugar de NegroFondo
                drawPath(
                    path = rutaPath,
                    color = colorContraste,
                    style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round)
                )

                drawPath(
                    path = rutaPath,
                    color = AmarilloPrincipal,
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(20f, 12f),
                            phase = faseGuiones
                        )
                    )
                )

                drawCircle(
                    color = colorContraste,
                    radius = 9.dp.toPx(),
                    center = puntoDestino
                )
                drawCircle(
                    color = AmarilloPrincipal,
                    radius = 5.dp.toPx(),
                    center = puntoDestino
                )
            }

            drawCircle(
                color = colorContraste,
                radius = 9.dp.toPx(),
                center = puntoOrigen
            )
            drawCircle(
                color = AmarilloPrincipal,
                radius = 5.dp.toPx(),
                center = puntoOrigen
            )
        }

        // 3. Taxis compactos distribuidos en las esquinas
        conductoresActivos.filter { it.activo }.forEachIndexed { index, conductor ->
            val zonaBase = zonasTaxis[index % zonasTaxis.size]
            val direccion = if (index % 2 == 0) 1f else -1f
            val xActual = (zonaBase.first + derivaTaxi * direccion).coerceIn(0.10f, 0.90f)
            val yActual = (zonaBase.second - derivaTaxi * direccion * 0.8f).coerceIn(0.18f, 0.85f)

            Box(
                modifier = Modifier
                    .zIndex(1f)
                    .offset(
                        x = anchoTotal * xActual - 17.dp,
                        y = altoTotal * yActual - 17.dp
                    )
                    .size(34.dp)
                    .shadow(6.dp, CircleShape)
                    .clip(CircleShape)
                    .background(colorFondoEtiquetas) // <-- Adaptable al tema
                    .border(1.8.dp, AmarilloPrincipal, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.LocalTaxi,
                    contentDescription = conductor.nombre,
                    tint = AmarilloPrincipal,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // 4. Etiqueta compacta de ubicación actual
        Row(
            modifier = Modifier
                .zIndex(2f)
                .offset(
                    x = (anchoTotal * origenX - 78.dp).coerceIn(10.dp, anchoTotal - 165.dp),
                    y = altoTotal * origenY - 40.dp
                )
                .shadow(6.dp, RoundedCornerShape(50))
                .clip(RoundedCornerShape(50))
                .background(colorFondoEtiquetas.copy(alpha = 0.94f)) // <-- Adaptable
                .border(1.2.dp, AmarilloPrincipal, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(AmarilloPrincipal)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (enViajeActivo) "Taxi en camino" else "Av. Leona Vicario",
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                color = colorTextoEtiquetas, // <-- Adaptable
                maxLines = 1
            )
        }

        // 5. Etiqueta compacta del destino seleccionado
        destinoSeleccionado?.let { destino ->
            Box(
                modifier = Modifier
                    .zIndex(2f)
                    .offset(
                        x = (anchoTotal * destino.coordX - 75.dp).coerceIn(10.dp, anchoTotal - 165.dp),
                        y = (altoTotal * destino.coordY - 38.dp).coerceIn(48.dp, altoTotal - 42.dp)
                    )
                    .shadow(6.dp, RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .background(AmarilloPrincipal)
                    .border(1.dp, colorContraste, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${destino.nombre.take(18)} • ${destino.distanciaKm} km",
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 10.sp,
                    color = Color.Black, // El texto va sobre amarillo, siempre debe ser negro
                    maxLines = 1
                )
            }
        }
    }
}