package com.typewriter.android.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typewriter.android.audio.TypewriterSoundEngine
import com.typewriter.android.data.model.FlowerTab
import com.typewriter.android.data.model.NoteEntity
import com.typewriter.android.data.model.RailCharm
import com.typewriter.android.data.model.TypewriterSettings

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
    val inkColor = settings.paperStyle.inkColor.copy(alpha = settings.inkStyle.alpha)
    val subtleColor = settings.paperStyle.inkColor.copy(alpha = 0.45f)
    val marginDp by animateDpAsState(
        targetValue = settings.marginDp.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "marginDp"
    )

    val textContent = note?.content ?: ""
    val flower = runCatching { FlowerTab.valueOf(note?.flowerTab ?: "") }.getOrDefault(FlowerTab.NONE)

    PaperCanvas(settings = settings, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // Top Mechanical Rail
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onOpenLibrary) {
                        Icon(
                            imageVector = Icons.Outlined.FolderOpen,
                            contentDescription = "Library",
                            tint = inkColor
                        )
                    }

                    if (settings.railCharm != RailCharm.NONE) {
                        Text(
                            text = settings.railCharm.symbol,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                    }

                    // Moving Capsule Indicator
                    AnimatedVisibility(
                        visible = settings.showCapsule,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(inkColor.copy(alpha = 0.08f))
                                .border(0.75.dp, subtleColor.copy(alpha = 0.35f), RoundedCornerShape(50))
                                .clickable { onOpenLibrary() }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            val dividerLabel = note?.dividerName ?: "Journal"
                            val words = note?.wordCount ?: 0
                            val flowerPrefix = if (flower != FlowerTab.NONE) "${flower.symbol} " else ""
                            Text(
                                text = "$flowerPrefix$dividerLabel · ${words}w",
                                color = inkColor.copy(alpha = 0.78f),
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleLamp) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = "Night Lamp",
                            tint = if (settings.nightLampEnabled) {
                                androidx.compose.ui.graphics.Color(0xFFD49234)
                            } else {
                                inkColor
                            }
                        )
                    }
                    IconButton(onClick = onOpenStudio) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = "Studio Settings",
                            tint = inkColor
                        )
                    }
                    IconButton(onClick = onShareNote) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Share",
                            tint = inkColor
                        )
                    }
                    IconButton(onClick = onNewNote) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "New Page",
                            tint = inkColor
                        )
                    }
                }
            }

            // Paper Writing Area
            val scrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = marginDp, vertical = 16.dp)
            ) {
                if (textContent.isEmpty()) {
                    Text(
                        text = "Begin typing on fresh paper...",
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
                                when {
                                    updated.length < textContent.length -> soundEngine.playBackspace()
                                    updated.endsWith("\n") && !textContent.endsWith("\n") -> soundEngine.playCarriageReturn()
                                    updated.endsWith(" ") && !textContent.endsWith(" ") -> soundEngine.playSpace()
                                    else -> soundEngine.playKey()
                                }
                            }
                            onContentChange(updated)
                        }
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

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
