package com.typewriter.android.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typewriter.android.R
import com.typewriter.android.audio.TypewriterSoundEngine
import com.typewriter.android.data.model.InkStyle
import com.typewriter.android.data.model.NoteEntity
import com.typewriter.android.data.model.RailCharm
import com.typewriter.android.data.model.TypewriterSettings
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * Applies vintage typewriter ink-ribbon alpha variation per character
 * (works for both English/Latin and Hindi/Devanagari).
 */
private class TypewriterInkTransformation(
    private val baseColor: Color,
    private val inkStyle: InkStyle,
    private val englishFont: FontFamily,
    private val hindiFont: FontFamily
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (text.isEmpty()) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        val styled = buildAnnotatedString {
            append(text.text)
            var i = 0
            while (i < text.text.length) {
                val ch = text.text[i]
                val isDevanagari = ch in '\u0900'..'\u097F'
                // Keep Devanagari words/ligatures together so matras & half-letters shape properly
                var end = i + 1
                if (isDevanagari) {
                    while (end < text.text.length && text.text[end] in '\u0900'..'\u097F') {
                        end++
                    }
                }
                val charFont = if (isDevanagari) hindiFont else englishFont
                val charAlpha = if (inkStyle == InkStyle.CLEAN) {
                    1.0f
                } else {
                    val hash = ((i * 31 + ch.code) % 100) / 100f
                    val minAlpha = when (inkStyle) {
                        InkStyle.FRESH -> 0.78f
                        InkStyle.SEASONED -> 0.58f
                        InkStyle.WORN -> 0.40f
                        InkStyle.CLEAN -> 1.0f
                    }
                    (minAlpha + hash * (1.0f - minAlpha)) * inkStyle.alpha
                }
                addStyle(
                    style = SpanStyle(
                        color = baseColor.copy(alpha = charAlpha.coerceIn(0.25f, 1f)),
                        fontFamily = charFont
                    ),
                    start = i,
                    end = end
                )
                i = end
            }
        }
        return TransformedText(styled, OffsetMapping.Identity)
    }
}

@Composable
fun TypewriterEditor(
    note: NoteEntity?,
    settings: TypewriterSettings,
    soundEngine: TypewriterSoundEngine,
    onContentChange: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenStudio: () -> Unit,
    onToggleLamp: () -> Unit,
    onNewNote: () -> Unit,
    onShareNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val inkColor = settings.paperStyle.inkColor.copy(alpha = settings.inkStyle.alpha)
    val subtleColor = settings.paperStyle.inkColor.copy(alpha = 0.45f)
    val marginDp by animateDpAsState(
        targetValue = settings.marginDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "marginDp"
    )

    val textContent = note?.content ?: ""
    var cursorFractionX by remember { mutableFloatStateOf(0.25f) }
    var lampOriginYPx by remember { mutableStateOf<Float?>(null) }
    val animatedCapsuleFractionX by animateFloatAsState(
        targetValue = cursorFractionX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "capsuleX"
    )

    // Key-strike hammer animation
    var isStriking by remember { mutableStateOf(false) }
    val hammerStrikeOffset by animateDpAsState(
        targetValue = if (isStriking) (-6).dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "hammerStrike"
    )
    LaunchedEffect(textContent.length) {
        if (textContent.isNotEmpty()) {
            isStriking = true
            delay(55)
            isStriking = false
        }
    }

    val scrollState = rememberScrollState()
    LaunchedEffect(textContent.length) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    val englishTypewriterFont = remember { FontFamily(Font(R.font.typewriter_en)) }
    val hindiDevanagariFont = remember { FontFamily(Font(R.font.typewriter_hi)) }
    val inkTransformation = remember(settings.paperStyle.inkColor, settings.inkStyle) {
        TypewriterInkTransformation(
            baseColor = settings.paperStyle.inkColor,
            inkStyle = settings.inkStyle,
            englishFont = englishTypewriterFont,
            hindiFont = hindiDevanagariFont
        )
    }

    PaperCanvas(
        settings = settings,
        lampCenterFractionX = animatedCapsuleFractionX,
        lampOriginYPx = lampOriginYPx,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Top Bar (Back/Archive, Unlimited Counter, Share)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onOpenLibrary) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Archive",
                        tint = inkColor
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (settings.railCharm != RailCharm.NONE) {
                        Text(
                            text = settings.railCharm.symbol,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                    Text(
                        text = "${textContent.length} / ∞",
                        color = inkColor.copy(alpha = 0.72f),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = onShareNote) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = inkColor
                        )
                    }
                }
            }

            // Curved Top Paper Sheet synced right above the mechanical bar
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp)
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(settings.paperStyle.backgroundColor)
                    .border(
                        width = 0.5.dp,
                        color = subtleColor.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
            ) {
                // Realistic paper grain, speckles, and organic fibers
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val speckleColor = if (settings.paperStyle.isDark) {
                        Color.White.copy(alpha = 0.04f)
                    } else {
                        Color(0xFF6B5B45).copy(alpha = 0.08f)
                    }
                    val fiberColor = if (settings.paperStyle.isDark) {
                        Color.White.copy(alpha = 0.025f)
                    } else {
                        Color(0xFF8C7A60).copy(alpha = 0.06f)
                    }
                    for (i in 0 until 260) {
                        val rx = ((i * 73 + 19) % 997) / 997f
                        val ry = ((i * 137 + 43) % 991) / 991f
                        val r = 0.8f + (i % 3) * 0.6f
                        drawCircle(
                            color = speckleColor,
                            radius = r,
                            center = Offset(rx * size.width, ry * size.height)
                        )
                    }
                    for (i in 0 until 60) {
                        val rx = ((i * 193 + 11) % 977) / 977f
                        val ry = ((i * 251 + 29) % 967) / 967f
                        val dx = ((i % 7) - 3) * 4f
                        val dy = ((i % 5) - 2) * 3f
                        drawLine(
                            color = fiberColor,
                            start = Offset(rx * size.width, ry * size.height),
                            end = Offset(rx * size.width + dx, ry * size.height + dy),
                            strokeWidth = 0.9f
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = marginDp, vertical = 20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    if (textContent.isEmpty()) {
                        Text(
                            text = "Begin here... / यहाँ लिखें...",
                            color = subtleColor,
                            fontSize = settings.textSizeSp.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = (settings.textSizeSp * 1.55f).sp
                        )
                    }

                    val inkShadow = if (settings.inkStyle.jitterPx > 0f) {
                        Shadow(
                            color = inkColor.copy(alpha = 0.25f),
                            offset = Offset(settings.inkStyle.jitterPx, settings.inkStyle.jitterPx),
                            blurRadius = settings.inkStyle.jitterPx * 1.4f
                        )
                    } else {
                        null
                    }

                    BasicTextField(
                        value = textContent,
                        onValueChange = { updated ->
                            if (updated != textContent) {
                                if (settings.hapticEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                if (settings.soundEnabled) {
                                    val vol = settings.soundVolume
                                    when {
                                        updated.length < textContent.length -> soundEngine.playBackspace(vol)
                                        updated.endsWith("\n") && !textContent.endsWith("\n") -> soundEngine.playCarriageReturn(vol)
                                        updated.endsWith(" ") && !textContent.endsWith(" ") -> soundEngine.playSpace(vol)
                                        else -> soundEngine.playKey(vol)
                                    }
                                }
                                onContentChange(updated)
                            }
                        },
                        onTextLayout = { layoutResult: TextLayoutResult ->
                            val endOffset = textContent.length
                            val cursorRect = layoutResult.getCursorRect(endOffset)
                            val totalWidth = layoutResult.size.width.toFloat().coerceAtLeast(1f)
                            cursorFractionX = (cursorRect.left / totalWidth).coerceIn(0.06f, 0.94f)
                        },
                        visualTransformation = inkTransformation,
                        textStyle = TextStyle(
                            color = inkColor,
                            fontSize = settings.textSizeSp.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = (settings.textSizeSp * 1.55f).sp,
                            shadow = inkShadow
                        ),
                        cursorBrush = SolidColor(Color(0xFFC85A6B)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Mechanical Horizontal Rail + End-Caps + Moving 3D Capsule + T-Bar Hammer
            if (settings.showCapsule) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val railWidthPx = with(density) { maxWidth.toPx() }
                    val capsuleWidthDp = 72.dp
                    val capsuleWidthPx = with(density) { capsuleWidthDp.toPx() }
                    val maxTravelPx = (railWidthPx - capsuleWidthPx).coerceAtLeast(0f)
                    val capsuleOffsetPx = (animatedCapsuleFractionX * maxTravelPx).roundToInt()

                    // Dark metallic rod with left & right end-caps
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF151312))
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(7.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF4A4542), Color(0xFF181615), Color(0xFF2E2A28))
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .width(10.dp)
                                .height(12.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFF151312))
                        )
                    }

                    // Moving 3D Capsule + Glowing Lamp Slit + Striking T-Bar Hammer
                    Column(
                        modifier = Modifier
                            .offset { IntOffset(capsuleOffsetPx, -5) }
                            .width(capsuleWidthDp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // T-bar hammer (snaps upward on each keystroke)
                        Column(
                            modifier = Modifier.offset(y = hammerStrikeOffset),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(3.5.dp)
                                    .background(Color(0xFF231F20), RoundedCornerShape(1.5.dp))
                            )
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(7.dp)
                                    .background(Color(0xFF231F20))
                            )
                        }

                        // Glowing orange lamp slit on top of capsule
                        Box(
                            modifier = Modifier
                                .onGloballyPositioned { coords ->
                                    lampOriginYPx = coords.positionInRoot().y
                                }
                                .width(16.dp)
                                .height(2.5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (settings.nightLampEnabled) Color(0xFFFFB26B)
                                    else Color(0xFF231F20)
                                )
                        )

                        // Glossy 3D Pill Capsule
                        Box(
                            modifier = Modifier
                                .width(capsuleWidthDp)
                                .height(28.dp)
                                .shadow(8.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.verticalGradient(
                                        if (settings.paperStyle.isDark || settings.nightLampEnabled) {
                                            listOf(Color(0xFF4A4440), Color(0xFF322E2B))
                                        } else {
                                            listOf(Color(0xFFF0E8E2), Color(0xFFD5C8BE))
                                        }
                                    )
                                )
                                .border(
                                    width = 0.8.dp,
                                    color = Color.Black.copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { onOpenStudio() },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(4.5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFF8A3D))
                                )
                                Box(
                                    modifier = Modifier
                                        .size(4.5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (settings.nightLampEnabled) Color(0xFFFF8A3D)
                                            else Color(0xFF231F20)
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .size(4.5.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF231F20).copy(alpha = 0.65f))
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Accessory Toolbar (above keyboard)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenLibrary) {
                    Icon(Icons.Outlined.FolderOpen, contentDescription = "Library", tint = inkColor)
                }
                IconButton(onClick = onToggleLamp) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = "Night Lamp",
                        tint = if (settings.nightLampEnabled) Color(0xFFD49234) else inkColor
                    )
                }
                IconButton(onClick = onOpenStudio) {
                    Icon(Icons.Outlined.Tune, contentDescription = "Studio", tint = inkColor)
                }
                IconButton(onClick = onNewNote) {
                    Icon(Icons.Outlined.Add, contentDescription = "New Page", tint = inkColor)
                }
            }
        }
    }
}
