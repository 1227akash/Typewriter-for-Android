package com.typewriter.android.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typewriter.android.audio.TypewriterSoundEngine
import com.typewriter.android.data.model.NoteEntity
import com.typewriter.android.data.model.RailCharm
import com.typewriter.android.data.model.TypewriterSettings
import kotlin.math.roundToInt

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
    val animatedCapsuleFractionX by animateFloatAsState(
        targetValue = cursorFractionX,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "capsuleX"
    )

    val scrollState = rememberScrollState()
    LaunchedEffect(textContent.length) {
        scrollState.animateScrollTo(scrollState.maxValue)
    }

    PaperCanvas(
        settings = settings,
        lampCenterFractionX = animatedCapsuleFractionX,
        lampCenterFractionY = 0.48f,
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
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = marginDp, vertical = 20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    if (textContent.isEmpty()) {
                        Text(
                            text = "Begin here...",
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
                        textStyle = TextStyle(
                            color = inkColor,
                            fontSize = settings.textSizeSp.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = (settings.textSizeSp * 1.55f).sp,
                            shadow = inkShadow
                        ),
                        cursorBrush = SolidColor(inkColor),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Mechanical Horizontal Rail + Moving Capsule + Vertical T-Bar Hammer
            if (settings.showCapsule) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    val railWidthPx = with(density) { maxWidth.toPx() }
                    val capsuleWidthDp = 64.dp
                    val capsuleWidthPx = with(density) { capsuleWidthDp.toPx() }
                    val maxTravelPx = (railWidthPx - capsuleWidthPx).coerceAtLeast(0f)
                    val capsuleOffsetPx = (animatedCapsuleFractionX * maxTravelPx).roundToInt()

                    // Dark metallic rod
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF3A3634), Color(0xFF181615), Color(0xFF2E2A28))
                                )
                            )
                    )

                    // Moving 3D Capsule + T-bar hammer pointing at active words
                    Column(
                        modifier = Modifier
                            .offset { IntOffset(capsuleOffsetPx, -4) }
                            .width(capsuleWidthDp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // T-bar hammer
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .height(3.dp)
                                .background(Color(0xFF2A2624), RoundedCornerShape(2.dp))
                        )
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(5.dp)
                                .background(Color(0xFF2A2624))
                        )
                        // Pill capsule
                        Box(
                            modifier = Modifier
                                .width(capsuleWidthDp)
                                .height(26.dp)
                                .shadow(6.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (settings.paperStyle.isDark || settings.nightLampEnabled) {
                                        Color(0xFF3A3532)
                                    } else {
                                        Color(0xFFE6DDD6)
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = Color.Black.copy(alpha = 0.28f),
                                    shape = RoundedCornerShape(50)
                                )
                                .clickable { onOpenStudio() },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .size(3.5.dp)
                                            .clip(CircleShape)
                                            .background(inkColor.copy(alpha = 0.55f))
                                    )
                                }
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
