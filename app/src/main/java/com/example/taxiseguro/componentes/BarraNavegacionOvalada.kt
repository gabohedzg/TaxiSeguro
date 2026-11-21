package com.example.taxiseguro.componentes

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.taxiseguro.ui.theme.*

data class ItemBarraOvalada(
    val id: String,
    val titulo: String,
    val icono: ImageVector
)

@Composable
fun BarraNavegacionOvalada(
    items: List<ItemBarraOvalada>,
    itemSeleccionadoId: String,
    alSeleccionarItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // Colores dinámicos del tema
    val colorFondoBarra = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
    val colorBordeBarra = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)
    val colorTextoNormal = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val colorFondoCapsula = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val colorTextoCapsula = MaterialTheme.colorScheme.onSurface

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(50),
                    ambientColor = Color.Black,
                    spotColor = AmarilloPrincipal.copy(alpha = 0.25f)
                )
                .clip(RoundedCornerShape(50))
                .background(colorFondoBarra)
                .border(
                    width = 1.dp,
                    color = colorBordeBarra,
                    shape = RoundedCornerShape(50)
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val seleccionado = item.id == itemSeleccionadoId

                val fondoCapsulaInterna by animateColorAsState(
                    targetValue = if (seleccionado) colorFondoCapsula else Color.Transparent,
                    animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
                    label = "fondoItemOvalado"
                )

                val colorIconoYTexto by animateColorAsState(
                    targetValue = if (seleccionado) AmarilloPrincipal else colorTextoNormal,
                    animationSpec = tween(durationMillis = 250),
                    label = "colorTextoOvalado"
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(fondoCapsulaInterna)
                        .then(
                            if (seleccionado) {
                                Modifier.border(
                                    width = 1.2.dp,
                                    brush = Brush.linearGradient(
                                        colors = listOf(AmarilloPrincipal, AmarilloSecundario.copy(alpha = 0.45f))
                                    ),
                                    shape = RoundedCornerShape(50)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clickConRebote(escalaPresionado = 0.92f) { alSeleccionarItem(item.id) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icono,
                        contentDescription = item.titulo,
                        tint = colorIconoYTexto,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = item.titulo,
                        fontFamily = Montserrat,
                        fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.Medium,
                        fontSize = 10.sp,
                        color = if (seleccionado) colorTextoCapsula else colorTextoNormal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Preview(name = "Modo Oscuro", showBackground = true, backgroundColor = 0xFF0F0F12)
@Composable
fun PreviewBarraOvaladaOscuro() {
    TaxiSeguroTheme(darkTheme = true) {
        BarraNavegacionOvalada(
            items = listOf(
                ItemBarraOvalada("inicio", "Inicio", Icons.Default.Home),
                ItemBarraOvalada("opciones", "Opciones", Icons.Default.Menu),
                ItemBarraOvalada("actividad", "Actividad", Icons.Default.List),
                ItemBarraOvalada("cuenta", "Cuenta", Icons.Default.Person)
            ),
            itemSeleccionadoId = "inicio",
            alSeleccionarItem = {}
        )
    }
}

@Preview(name = "Modo Claro", showBackground = true, backgroundColor = 0xFFF5F5F5)
@Composable
fun PreviewBarraOvaladaClaro() {
    TaxiSeguroTheme(darkTheme = false) {
        BarraNavegacionOvalada(
            items = listOf(
                ItemBarraOvalada("inicio", "Inicio", Icons.Default.Home),
                ItemBarraOvalada("opciones", "Opciones", Icons.Default.Menu),
                ItemBarraOvalada("actividad", "Actividad", Icons.Default.List),
                ItemBarraOvalada("cuenta", "Cuenta", Icons.Default.Person)
            ),
            itemSeleccionadoId = "inicio",
            alSeleccionarItem = {}
        )
    }
}