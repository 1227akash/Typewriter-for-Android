package com.typewriter.android

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.typewriter.android.ui.TypewriterViewModel
import com.typewriter.android.ui.components.LibrarySheet
import com.typewriter.android.ui.components.StudioSettingsSheet
import com.typewriter.android.ui.components.TypewriterEditor
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val vm: TypewriterViewModel = viewModel()
                val settings by vm.settings.collectAsState()
                val activeNote by vm.activeNote.collectAsState()
                val filteredNotes by vm.filteredNotes.collectAsState()
                val searchQuery by vm.searchQuery.collectAsState()
                val dividers by vm.dividers.collectAsState()
                val selectedDivider by vm.selectedDivider.collectAsState()
                val selectedFlowerTab by vm.selectedFlowerTab.collectAsState()

                var showLibrary by remember { mutableStateOf(false) }
                var showStudio by remember { mutableStateOf(false) }
                val scope = rememberCoroutineScope()

                TypewriterEditor(
                    note = activeNote,
                    settings = settings,
                    soundEngine = vm.soundEngine,
                    onContentChange = { vm.updateActiveNoteContent(it) },
                    onOpenLibrary = { showLibrary = true },
                    onOpenStudio = { showStudio = true },
                    onToggleLamp = {
                        vm.updateSettings { it.copy(nightLampEnabled = !it.nightLampEnabled) }
                    },
                    onNewNote = { vm.createNewNote() },
                    onShareNote = {
                        val content = activeNote?.content ?: return@TypewriterEditor
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, activeNote?.title ?: "Typewriter Page")
                            putExtra(Intent.EXTRA_TEXT, content)
                        }
                        startActivity(Intent.createChooser(intent, "Share Page"))
                    }
                )

                if (showLibrary) {
                    LibrarySheet(
                        notes = filteredNotes,
                        activeNoteId = activeNote?.id,
                        searchQuery = searchQuery,
                        dividers = dividers,
                        selectedDivider = selectedDivider,
                        selectedFlowerTab = selectedFlowerTab,
                        formatMonth = vm::formatMonthHeader,
                        onSearchChange = vm::setSearchQuery,
                        onSelectDivider = vm::selectDivider,
                        onSelectFlowerTab = vm::selectFlowerTab,
                        onSelectNote = vm::openNote,
                        onDeleteNote = vm::deleteNote,
                        onExportBackup = {
                            scope.launch {
                                val json = vm.exportBackupJson()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/json"
                                    putExtra(Intent.EXTRA_SUBJECT, "Typewriter Backup")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                startActivity(Intent.createChooser(intent, "Export Backup JSON"))
                            }
                        },
                        onDismiss = { showLibrary = false }
                    )
                }

                if (showStudio) {
                    StudioSettingsSheet(
                        settings = settings,
                        onUpdateSettings = vm::updateSettings,
                        onDismiss = { showStudio = false }
                    )
                }
            }
        }
    }
}
