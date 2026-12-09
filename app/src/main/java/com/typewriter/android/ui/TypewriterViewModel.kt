package com.typewriter.android.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.typewriter.android.audio.TypewriterSoundEngine
import com.typewriter.android.data.db.NoteDatabase
import com.typewriter.android.data.model.FlowerTab
import com.typewriter.android.data.model.InkStyle
import com.typewriter.android.data.model.NoteEntity
import com.typewriter.android.data.model.PaperStyle
import com.typewriter.android.data.model.RailCharm
import com.typewriter.android.data.model.TypewriterSettings
import com.typewriter.android.data.prefs.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TypewriterViewModel(application: Application) : AndroidViewModel(application) {

    private val noteDao = NoteDatabase.getInstance(application).noteDao()
    private val settingsRepo = SettingsRepository(application)
    val soundEngine = TypewriterSoundEngine()

    val settings: StateFlow<TypewriterSettings> = settingsRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), TypewriterSettings())

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedDivider = MutableStateFlow<String?>(null)
    val selectedDivider: StateFlow<String?> = _selectedDivider

    private val _selectedFlowerTab = MutableStateFlow(FlowerTab.NONE)
    val selectedFlowerTab: StateFlow<FlowerTab> = _selectedFlowerTab

    private val _activeNote = MutableStateFlow<NoteEntity?>(null)
    val activeNote: StateFlow<NoteEntity?> = _activeNote

    val allNotes: StateFlow<List<NoteEntity>> = noteDao.observeAllNotes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dividers: StateFlow<List<String>> = noteDao.observeDividers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), listOf("Journal", "Letters"))

    val filteredNotes: StateFlow<List<NoteEntity>> = combine(
        allNotes,
        _searchQuery,
        _selectedDivider,
        _selectedFlowerTab
    ) { notes, query, divider, flower ->
        notes.filter { note ->
            val matchesQuery = query.isBlank() ||
                note.title.contains(query, ignoreCase = true) ||
                note.content.contains(query, ignoreCase = true)
            val matchesDivider = divider == null || note.dividerName == divider
            val matchesFlower = flower == FlowerTab.NONE || note.flowerTab == flower.name
            matchesQuery && matchesDivider && matchesFlower
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val existing = noteDao.getAllNotesSnapshot()
            if (existing.isEmpty()) {
                val welcomeId = noteDao.insertNote(
                    NoteEntity(
                        title = "First Page",
                        content = "Welcome to Typewriter for Android.\n\nTap anywhere on the paper and begin typing. Adjust ink wear, paper curvature, and the night lamp from the rail above.",
                        dividerName = "Journal",
                        flowerTab = FlowerTab.SAGE.name,
                        wordCount = 26
                    )
                )
                _activeNote.value = noteDao.getNoteById(welcomeId)
            } else {
                _activeNote.value = existing.first()
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectDivider(divider: String?) {
        _selectedDivider.value = divider
    }

    fun selectFlowerTab(tab: FlowerTab) {
        _selectedFlowerTab.value = tab
    }

    fun openNote(note: NoteEntity) {
        _activeNote.value = note
    }

    fun createNewNote(dividerName: String = _selectedDivider.value ?: "Journal") {
        viewModelScope.launch {
            val newNote = NoteEntity(
                title = "",
                content = "",
                dividerName = dividerName,
                flowerTab = _selectedFlowerTab.value.name
            )
            val id = noteDao.insertNote(newNote)
            _activeNote.value = noteDao.getNoteById(id)
        }
    }

    fun updateActiveNoteContent(newContent: String, newTitle: String? = null) {
        val current = _activeNote.value ?: return
        val words = newContent.trim().split(Regex("\\s+")).count { it.isNotBlank() }
        val derivedTitle = newTitle ?: current.title.ifBlank {
            newContent.lineSequence().firstOrNull()?.take(36)?.trim() ?: ""
        }
        val updated = current.copy(
            title = derivedTitle,
            content = newContent,
            updatedAt = System.currentTimeMillis(),
            wordCount = words
        )
        _activeNote.value = updated
        viewModelScope.launch {
            noteDao.updateNote(updated)
        }
    }

    fun updateActiveNoteMetadata(dividerName: String, flowerTab: FlowerTab) {
        val current = _activeNote.value ?: return
        val updated = current.copy(
            dividerName = dividerName,
            flowerTab = flowerTab.name,
            updatedAt = System.currentTimeMillis()
        )
        _activeNote.value = updated
        viewModelScope.launch {
            noteDao.updateNote(updated)
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            noteDao.deleteNote(note)
            if (_activeNote.value?.id == note.id) {
                val remaining = noteDao.getAllNotesSnapshot()
                _activeNote.value = remaining.firstOrNull()
            }
        }
    }

    fun updateSettings(transform: (TypewriterSettings) -> TypewriterSettings) {
        viewModelScope.launch {
            settingsRepo.updateSettings(transform)
        }
    }

    fun setInkStyle(style: InkStyle) = updateSettings { it.copy(inkStyle = style) }
    fun setPaperStyle(style: PaperStyle) = updateSettings { it.copy(paperStyle = style) }
    fun setRailCharm(charm: RailCharm) = updateSettings { it.copy(railCharm = charm) }

    suspend fun exportBackupJson(): String {
        val notes = noteDao.getAllNotesSnapshot()
        val array = JSONArray()
        notes.forEach { n ->
            array.put(
                JSONObject().apply {
                    put("title", n.title)
                    put("content", n.content)
                    put("dividerName", n.dividerName)
                    put("flowerTab", n.flowerTab)
                    put("createdAt", n.createdAt)
                    put("updatedAt", n.updatedAt)
                }
            )
        }
        return JSONObject().apply {
            put("app", "Typewriter for Android")
            put("exportedAt", System.currentTimeMillis())
            put("notes", array)
        }.toString(2)
    }

    fun formatMonthHeader(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
