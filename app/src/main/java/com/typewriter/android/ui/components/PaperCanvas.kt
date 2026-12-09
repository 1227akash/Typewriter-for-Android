package com.typewriter.android.ui.components

import android.graphics.BlurMaskFilter
import android.graphics.LinearGradient
import android.graphics.Shader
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
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.typewriter.android.data.model.TypewriterSettings

@Composable
fun PaperCanvas(
    settings: TypewriterSettings,
    lampCenterFractionX: Float = 0.5f,
    lampCenterFractionY: Float = 0.87f,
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

        // Foreground Soft-Feathered Cone Night Lamp Spotlight
        if (lampAlpha > 0.01f) {
            val darkOverlay = Color.Black.copy(alpha = (lampAlpha * 0.85f).coerceIn(0f, 0.90f))
            val warmGlow = Color(
                red = 1.0f,
                green = 0.84f - (settings.lampWarmth * 0.22f),
                blue = 0.58f - (settings.lampWarmth * 0.38f),
                alpha = lampAlpha * 0.30f
            )

            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            ) {
                // 1. Darken the room
                drawRect(color = darkOverlay)

                val originX = size.width * lampCenterFractionX.coerceIn(0.10f, 0.90f)
                val originY = size.height * lampCenterFractionY
                val beamSpread = size.width * (0.42f + settings.lampBeamRadius * 0.50f)
                val topY = size.height * 0.05f

                val conePath = Path().apply {
                    moveTo(originX - 16f, originY)
                    lineTo(originX - beamSpread, topY)
                    lineTo(originX + beamSpread, topY)
                    lineTo(originX + 16f, originY)
                    close()
                }

                // 2. Soft-feathered DstOut cutout with distance fade
                drawIntoCanvas { canvas ->
                    val cutoutPaint = android.graphics.Paint().apply {
                        isAntiAlias = true
                        xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.DST_OUT)
                        maskFilter = BlurMaskFilter(72f, BlurMaskFilter.Blur.NORMAL)
                        shader = LinearGradient(
                            originX, originY,
                            originX, topY,
                            intArrayOf(
                                Color.Black.toArgb(),
                                Color.Black.copy(alpha = 0.78f).toArgb(),
                                Color.Black.copy(alpha = 0.25f).toArgb(),
                                Color.Transparent.toArgb()
                            ),
                            floatArrayOf(0f, 0.35f, 0.72f, 1f),
                            Shader.TileMode.CLAMP
                        )
                    }
                    canvas.nativeCanvas.drawPath(conePath.asAndroidPath(), cutoutPaint)
                }

                // 3. Soft warm glow near the capsule slit fading upward
                drawRect(
                    brush = Brush.radialGradient(
                        0.0f to warmGlow,
                        0.55f to warmGlow.copy(alpha = warmGlow.alpha * 0.35f),
                        1.0f to Color.Transparent,
                        center = Offset(originX, originY - 30f),
                        radius = size.height * 0.42f
                    ),
                    blendMode = BlendMode.SrcOver
                )
            }
        }
    }
}
