package com.typewriter.android.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import com.typewriter.android.data.model.TypewriterSettings

@Composable
fun PaperCanvas(
    settings: TypewriterSettings,
    lampCenterFractionX: Float = 0.5f,
    lampCenterFractionY: Float = 0.80f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = settings.paperStyle.backgroundColor,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "paperBg"
    )
    val lampAlpha by animateFloatAsState(
        targetValue = if (settings.nightLampEnabled) settings.lampIntensity else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "lampAlpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        // Background paper curvature shading
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (settings.paperStyle.isCurved) {
                val edgeShadow = if (settings.paperStyle.isDark) {
                    Color.Black.copy(alpha = 0.35f)
                } else {
                    Color(0xFF8B7D6B).copy(alpha = 0.14f)
                }
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to edgeShadow,
                        0.06f to Color.Transparent,
                        0.94f to Color.Transparent,
                        1.0f to edgeShadow
                    )
                )
            }
        }

        content()

        // Foreground Cone-Shaped Night Lamp Spotlight (drawn ON TOP of paper & UI)
        if (lampAlpha > 0.01f) {
            val darkOverlay = Color.Black.copy(alpha = (lampAlpha * 0.84f).coerceIn(0f, 0.90f))
            val warmGlow = Color(
                red = 1.0f,
                green = 0.84f - (settings.lampWarmth * 0.22f),
                blue = 0.58f - (settings.lampWarmth * 0.38f),
                alpha = lampAlpha * 0.28f
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                // 1. Darken the whole room
                drawRect(color = darkOverlay)

                // 2. Cut out the upward cone-shaped beam from the capsule's top slit
                val originX = size.width * lampCenterFractionX.coerceIn(0.10f, 0.90f)
                val originY = size.height * lampCenterFractionY
                val beamSpread = size.width * (0.38f + settings.lampBeamRadius * 0.55f)
                val topY = 0f

                val conePath = Path().apply {
                    moveTo(originX - 18f, originY)
                    lineTo(originX - beamSpread, topY)
                    lineTo(originX + beamSpread, topY)
                    lineTo(originX + 18f, originY)
                    close()
                }

                // Clear darkness inside the cone
                drawPath(
                    path = conePath,
                    brush = Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.25f),
                        0.55f to Color.Black.copy(alpha = 0.88f),
                        1.0f to Color.Black,
                        startY = topY,
                        endY = originY
                    ),
                    blendMode = BlendMode.DstOut
                )

                // Add warm lamp tint inside the cone
                drawPath(
                    path = conePath,
                    brush = Brush.radialGradient(
                        0.0f to warmGlow,
                        0.75f to Color.Transparent,
                        center = Offset(originX, originY - 40f),
                        radius = size.height * 0.45f
                    )
                )
            }
        }
    }
}
