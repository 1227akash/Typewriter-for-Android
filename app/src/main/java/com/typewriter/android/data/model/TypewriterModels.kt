package com.typewriter.android.data.model

import androidx.compose.ui.graphics.Color
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class InkStyle(val label: String, val alpha: Float, val jitterPx: Float) {
    FRESH("Fresh", 0.95f, 0.45f),
    SEASONED("Seasoned", 0.80f, 0.75f),
    WORN("Worn", 0.62f, 1.15f),
    CLEAN("Clean", 1.0f, 0.0f)
}

enum class PaperStyle(
    val label: String,
    val backgroundColor: Color,
    val inkColor: Color,
    val isCurved: Boolean,
    val isDark: Boolean
) {
    CREAM_FLAT("Cream Flat", Color(0xFFF6F1E7), Color(0xFF231F20), false, false),
    CREAM_CURVED("Cream Curved", Color(0xFFF4EFE4), Color(0xFF231F20), true, false),
    PARCHMENT("Parchment", Color(0xFFEDE2CC), Color(0xFF2B2118), true, false),
    CRISP_WHITE("Crisp White", Color(0xFFFAFAFA), Color(0xFF1A1A1A), false, false),
    NIGHT_SLATE("Night Paper", Color(0xFF1C1B1A), Color(0xFFE5DFD3), false, true)
}

enum class RailCharm(val label: String, val symbol: String) {
    NONE("None", ""),
    BRASS_CLIP("Brass Clip", "📎"),
    FOUNTAIN_NIB("Fountain Nib", "✒️"),
    BOTANICAL_LEAF("Leaf", "🌿"),
    WAX_SEAL("Wax Seal", "🏵️"),
    STAR_STAMP("Star Stamp", "✦")
}

enum class FlowerTab(val label: String, val color: Color, val symbol: String) {
    NONE("All", Color(0xFF8E8A84), "○"),
    ROSE("Rose", Color(0xFFC85A6B), "❀"),
    LAVENDER("Lavender", Color(0xFF8A75A8), "✿"),
    MARIGOLD("Marigold", Color(0xFFD49234), "❁"),
    SAGE("Sage", Color(0xFF6B8E76), "✾"),
    INDIGO("Indigo", Color(0xFF4B6B8A), "❃")
}

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val content: String = "",
    val dividerName: String = "Journal",
    val flowerTab: String = FlowerTab.NONE.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val wordCount: Int = 0
)

data class TypewriterSettings(
    val inkStyle: InkStyle = InkStyle.FRESH,
    val paperStyle: PaperStyle = PaperStyle.CREAM_CURVED,
    val textSizeSp: Float = 17f,
    val marginDp: Float = 24f,
    val soundEnabled: Boolean = true,
    val soundVolume: Float = 0.35f,
    val hapticEnabled: Boolean = true,
    val nightLampEnabled: Boolean = false,
    val lampWarmth: Float = 0.65f,
    val lampIntensity: Float = 0.75f,
    val lampBeamRadius: Float = 0.65f,
    val railCharm: RailCharm = RailCharm.FOUNTAIN_NIB,
    val showCapsule: Boolean = true
)
