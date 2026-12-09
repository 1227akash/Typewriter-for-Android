package com.typewriter.android.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.typewriter.android.data.model.InkStyle
import com.typewriter.android.data.model.PaperStyle
import com.typewriter.android.data.model.RailCharm
import com.typewriter.android.data.model.TypewriterSettings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSettingsSheet(
    settings: TypewriterSettings,
    onUpdateSettings: ((TypewriterSettings) -> TypewriterSettings) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Typewriter Studio",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace
            )

            // Ink Darkness
            Text("Ink Wear", fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InkStyle.entries.forEach { style ->
                    FilterChip(
                        selected = settings.inkStyle == style,
                        onClick = { onUpdateSettings { it.copy(inkStyle = style) } },
                        label = { Text(style.label) }
                    )
                }
            }

            // Paper Style
            Text("Paper Texture", fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperStyle.entries.forEach { paper ->
                    FilterChip(
                        selected = settings.paperStyle == paper,
                        onClick = { onUpdateSettings { it.copy(paperStyle = paper) } },
                        label = { Text(paper.label) }
                    )
                }
            }

            // Text Size & Margins
            Text("Text Size: ${settings.textSizeSp.toInt()} sp", fontWeight = FontWeight.Medium)
            Slider(
                value = settings.textSizeSp,
                onValueChange = { v -> onUpdateSettings { it.copy(textSizeSp = v) } },
                valueRange = 13f..26f
            )

            Text("Page Margins: ${settings.marginDp.toInt()} dp", fontWeight = FontWeight.Medium)
            Slider(
                value = settings.marginDp,
                onValueChange = { v -> onUpdateSettings { it.copy(marginDp = v) } },
                valueRange = 12f..56f
            )

            // Night Lamp
            SettingToggleRow(
                title = "Night-Writing Lamp",
                checked = settings.nightLampEnabled,
                onCheckedChange = { c -> onUpdateSettings { it.copy(nightLampEnabled = c) } }
            )
            if (settings.nightLampEnabled) {
                Text("Lamp Warmth", fontSize = 13.sp)
                Slider(
                    value = settings.lampWarmth,
                    onValueChange = { v -> onUpdateSettings { it.copy(lampWarmth = v) } }
                )
                Text("Lamp Intensity", fontSize = 13.sp)
                Slider(
                    value = settings.lampIntensity,
                    onValueChange = { v -> onUpdateSettings { it.copy(lampIntensity = v) } }
                )
                Text("Lamp Beam", fontSize = 13.sp)
                Slider(
                    value = settings.lampBeamRadius,
                    onValueChange = { v -> onUpdateSettings { it.copy(lampBeamRadius = v) } }
                )
            }

            // Rail Charm
            Text("Rail Charm", fontWeight = FontWeight.Medium)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RailCharm.entries.forEach { charm ->
                    FilterChip(
                        selected = settings.railCharm == charm,
                        onClick = { onUpdateSettings { it.copy(railCharm = charm) } },
                        label = { Text("${charm.symbol} ${charm.label}".trim()) }
                    )
                }
            }

            SettingToggleRow(
                title = "Moving Capsule",
                checked = settings.showCapsule,
                onCheckedChange = { c -> onUpdateSettings { it.copy(showCapsule = c) } }
            )
            SettingToggleRow(
                title = "Mechanical Sound",
                checked = settings.soundEnabled,
                onCheckedChange = { c -> onUpdateSettings { it.copy(soundEnabled = c) } }
            )
            if (settings.soundEnabled) {
                Text("Sound Volume: ${(settings.soundVolume * 100).toInt()}%", fontSize = 13.sp)
                Slider(
                    value = settings.soundVolume,
                    onValueChange = { v -> onUpdateSettings { it.copy(soundVolume = v) } },
                    valueRange = 0.05f..1.0f
                )
            }
            SettingToggleRow(
                title = "Haptic Keystrokes",
                checked = settings.hapticEnabled,
                onCheckedChange = { c -> onUpdateSettings { it.copy(hapticEnabled = c) } }
            )

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Medium)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
