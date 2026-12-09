package com.typewriter.android.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.typewriter.android.data.model.InkStyle
import com.typewriter.android.data.model.PaperStyle
import com.typewriter.android.data.model.RailCharm
import com.typewriter.android.data.model.TypewriterSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "typewriter_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val INK_STYLE = stringPreferencesKey("ink_style")
        val PAPER_STYLE = stringPreferencesKey("paper_style")
        val TEXT_SIZE_SP = floatPreferencesKey("text_size_sp")
        val MARGIN_DP = floatPreferencesKey("margin_dp")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val NIGHT_LAMP_ENABLED = booleanPreferencesKey("night_lamp_enabled")
        val LAMP_WARMTH = floatPreferencesKey("lamp_warmth")
        val LAMP_INTENSITY = floatPreferencesKey("lamp_intensity")
        val LAMP_BEAM_RADIUS = floatPreferencesKey("lamp_beam_radius")
        val RAIL_CHARM = stringPreferencesKey("rail_charm")
        val SHOW_CAPSULE = booleanPreferencesKey("show_capsule")
    }

    val settingsFlow: Flow<TypewriterSettings> = context.dataStore.data.map { prefs ->
        TypewriterSettings(
            inkStyle = prefs[Keys.INK_STYLE]?.let { runCatching { InkStyle.valueOf(it) }.getOrNull() }
                ?: InkStyle.FRESH,
            paperStyle = prefs[Keys.PAPER_STYLE]?.let { runCatching { PaperStyle.valueOf(it) }.getOrNull() }
                ?: PaperStyle.CREAM_CURVED,
            textSizeSp = prefs[Keys.TEXT_SIZE_SP] ?: 17f,
            marginDp = prefs[Keys.MARGIN_DP] ?: 24f,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.35f,
            hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
            nightLampEnabled = prefs[Keys.NIGHT_LAMP_ENABLED] ?: false,
            lampWarmth = prefs[Keys.LAMP_WARMTH] ?: 0.65f,
            lampIntensity = prefs[Keys.LAMP_INTENSITY] ?: 0.75f,
            lampBeamRadius = prefs[Keys.LAMP_BEAM_RADIUS] ?: 0.65f,
            railCharm = prefs[Keys.RAIL_CHARM]?.let { runCatching { RailCharm.valueOf(it) }.getOrNull() }
                ?: RailCharm.FOUNTAIN_NIB,
            showCapsule = prefs[Keys.SHOW_CAPSULE] ?: true
        )
    }

    suspend fun updateSettings(transform: (TypewriterSettings) -> TypewriterSettings) {
        context.dataStore.edit { prefs ->
            val current = TypewriterSettings(
                inkStyle = prefs[Keys.INK_STYLE]?.let { runCatching { InkStyle.valueOf(it) }.getOrNull() }
                    ?: InkStyle.FRESH,
                paperStyle = prefs[Keys.PAPER_STYLE]?.let { runCatching { PaperStyle.valueOf(it) }.getOrNull() }
                    ?: PaperStyle.CREAM_CURVED,
                textSizeSp = prefs[Keys.TEXT_SIZE_SP] ?: 17f,
                marginDp = prefs[Keys.MARGIN_DP] ?: 24f,
                soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
                soundVolume = prefs[Keys.SOUND_VOLUME] ?: 0.35f,
                hapticEnabled = prefs[Keys.HAPTIC_ENABLED] ?: true,
                nightLampEnabled = prefs[Keys.NIGHT_LAMP_ENABLED] ?: false,
                lampWarmth = prefs[Keys.LAMP_WARMTH] ?: 0.65f,
                lampIntensity = prefs[Keys.LAMP_INTENSITY] ?: 0.75f,
                lampBeamRadius = prefs[Keys.LAMP_BEAM_RADIUS] ?: 0.65f,
                railCharm = prefs[Keys.RAIL_CHARM]?.let { runCatching { RailCharm.valueOf(it) }.getOrNull() }
                    ?: RailCharm.FOUNTAIN_NIB,
                showCapsule = prefs[Keys.SHOW_CAPSULE] ?: true
            )
            val updated = transform(current)
            prefs[Keys.INK_STYLE] = updated.inkStyle.name
            prefs[Keys.PAPER_STYLE] = updated.paperStyle.name
            prefs[Keys.TEXT_SIZE_SP] = updated.textSizeSp
            prefs[Keys.MARGIN_DP] = updated.marginDp
            prefs[Keys.SOUND_ENABLED] = updated.soundEnabled
            prefs[Keys.SOUND_VOLUME] = updated.soundVolume
            prefs[Keys.HAPTIC_ENABLED] = updated.hapticEnabled
            prefs[Keys.NIGHT_LAMP_ENABLED] = updated.nightLampEnabled
            prefs[Keys.LAMP_WARMTH] = updated.lampWarmth
            prefs[Keys.LAMP_INTENSITY] = updated.lampIntensity
            prefs[Keys.LAMP_BEAM_RADIUS] = updated.lampBeamRadius
            prefs[Keys.RAIL_CHARM] = updated.railCharm.name
            prefs[Keys.SHOW_CAPSULE] = updated.showCapsule
        }
    }
}
