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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.typewriter.android.data.model.TypewriterSettings

@Composable
fun PaperCanvas(
    settings: TypewriterSettings,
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
        // Subtle paper curvature & grain overlay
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

            // Night-writing desk lamp radial beam
            if (lampAlpha > 0.01f) {
                val warmColor = Color(
                    red = 1.0f,
                    green = 0.88f - (settings.lampWarmth * 0.22f),
                    blue = 0.68f - (settings.lampWarmth * 0.40f),
                    alpha = lampAlpha * 0.32f
                )
                val darkSurround = Color.Black.copy(alpha = lampAlpha * 0.72f)
                val radius = size.maxDimension * (0.38f + settings.lampBeamRadius * 0.52f)
                val center = Offset(size.width * 0.5f, size.height * 0.36f)

                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to warmColor,
                        0.55f to Color.Transparent,
                        1.0f to darkSurround,
                        center = center,
                        radius = radius
                    )
                )
            }
        }

        content()
    }
}
