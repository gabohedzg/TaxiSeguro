package com.example.taxiseguro.componentes

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.taxiseguro.ui.theme.AmarilloPrincipal
import com.example.taxiseguro.ui.theme.AmarilloSecundario
import com.example.taxiseguro.ui.theme.GrisBordeOscuro

/**
 * Punto 1: Microinteracción táctil con efecto de compresión elástica al presionar.
 */
fun Modifier.clickConRebote(
    escalaPresionado: Float = 0.96f,
    habilitado: Boolean = true,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val presionado by interactionSource.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado && habilitado) escalaPresionado else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "escalaRebote"
    )

    this
        .graphicsLayer {
            scaleX = escala
            scaleY = escala
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = habilitado,
            onClick = onClick
        )
}

/**
 * Punto 4: Borde dinámico con gradiente dorado luminoso y resplandor tipo neón cuando está activo.
 */
fun Modifier.bordeLuminosoActivo(
    activo: Boolean,
    shape: Shape = RoundedCornerShape(16.dp),
    grosorActivo: Dp = 1.8.dp,
    grosorInactivo: Dp = 1.dp,
    elevacionGlow: Dp = 12.dp
): Modifier {
    return if (activo) {
        this
            .shadow(
                elevation = elevacionGlow,
                shape = shape,
                ambientColor = AmarilloPrincipal.copy(alpha = 0.30f),
                spotColor = AmarilloPrincipal.copy(alpha = 0.55f)
            )
            .border(
                width = grosorActivo,
                brush = Brush.linearGradient(
                    colors = listOf(
                        AmarilloPrincipal,
                        AmarilloSecundario,
                        AmarilloPrincipal.copy(alpha = 0.55f)
                    )
                ),
                shape = shape
            )
    } else {
        this.border(
            width = grosorInactivo,
            color = GrisBordeOscuro,
            shape = shape
        )
    }
}
