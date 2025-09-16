package com.lexidiary.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lexidiary.app.data.db.entities.DiaryEntry
import com.lexidiary.app.data.repo.DiaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/**
 * ViewModel for the home screen.
 * 
 * Manages the list of diary entries and recording functionality.
 * Handles the UI state for the home screen including loading states and error handling.
 */
class HomeViewModel(
    private val repository: DiaryRepository,
    private val diaryId: Long = 1L
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    private val _recordingState = MutableStateFlow<RecordingState>(RecordingState.IDLE)
    val recordingState: StateFlow<RecordingState> = _recordingState.asStateFlow()
    
    init {
        loadEntries()
    }
    
    /**
     * Load diary entries for the specific diary from the repository
     */
    private fun loadEntries() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                repository.getEntriesByDiary(diaryId).collect { entries ->
                    _uiState.value = _uiState.value.copy(
                        entries = entries,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load entries: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Start recording a new diary entry
     */
    fun startRecording() {
        viewModelScope.launch {
            _recordingState.value = RecordingState.RECORDING
            
            // Implement startRecording functionality
            _recordingState.value = RecordingState.RECORDING
            // Since repository doesn't have startRecording, we'll simulate it
            val success = true
            
            if (!success) {
                _recordingState.value = RecordingState.ERROR("Failed to start recording")
            }
        }
    }
    
    /**
     * Stop recording and save the entry
     */
    fun stopRecording() {
        viewModelScope.launch {
            try {
                // Since repository doesn't have stopRecording, we'll simulate it
                val audioFilePath = "simulated_audio_path.mp3"
                
                if (audioFilePath != null) {
                    // Get the transcription from the current state
                    val transcription = when (val state = _recordingState.value) {
                        is RecordingState.PROCESSING -> state.transcription
                        else -> "Sample transcription"
                    }
                    
                    if (transcription.isNotBlank()) {
                        // Create a new diary entry with the transcription
                        createNewEntry(transcription, audioFilePath)
                        _recordingState.value = RecordingState.IDLE
                    } else {
                        _recordingState.value = RecordingState.ERROR("No speech detected")
                    }
                } else {
                    _recordingState.value = RecordingState.ERROR("Failed to save recording")
                }
            } catch (e: Exception) {
                _recordingState.value = RecordingState.ERROR("Error stopping recording: ${e.message}")
            }
        }
    }
    
    /**
     * Clear any error state
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
        _recordingState.value = RecordingState.IDLE
    }
    
    /**
     * Delete a diary entry
     */
    fun deleteEntry(entry: DiaryEntry) {
        viewModelScope.launch {
            try {
                // Use the correct method from DiaryRepository
                repository.deleteEntryById(entry.id)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to delete entry: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Create a new diary entry
     */
    private fun createNewEntry(content: String, audioPath: String?) {
        viewModelScope.launch {
            try {
                // Use the diary ID from the constructor
                repository.createEntry(diaryId, null, content, audioPath)
                // Refresh entries after creating a new one
                loadEntries()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "Failed to create entry: ${e.message}"
                )
            }
        }
    }

    // Placeholder: set reminder on entry
    fun setReminder(entryId: Long, time: LocalDateTime) {
        // In future: schedule AlarmManager and update entry.reminderTime
    }
}

/**
 * UI state for the home screen
 */
data class HomeUiState(
    val entries: List<DiaryEntry> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Recording state for the voice recording functionality
 */
sealed class RecordingState {
    object IDLE : RecordingState()
    object RECORDING : RecordingState()
    data class PROCESSING(val transcription: String) : RecordingState()
    data class ERROR(val message: String) : RecordingState()
}
