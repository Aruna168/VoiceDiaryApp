package com.lexidiary.app.ui

import android.media.MediaPlayer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lexidiary.app.data.db.entities.DiaryEntry
import com.lexidiary.app.data.repo.EntryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

/**
 * ViewModel for individual diary entry screen.
 * 
 * Manages the display and editing of a single diary entry.
 * Handles audio playback and text editing functionality.
 */
class EntryViewModel(
    private val repository: EntryRepository,
    private val entryId: Long
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(EntryUiState())
    val uiState: StateFlow<EntryUiState> = _uiState.asStateFlow()
    
    private val _audioPlayerState = MutableStateFlow<AudioPlayerState>(AudioPlayerState.IDLE)
    val audioPlayerState: StateFlow<AudioPlayerState> = _audioPlayerState.asStateFlow()
    
    private var mediaPlayer: MediaPlayer? = null
    
    init {
        loadEntry()
    }
    
    /**
     * Load the diary entry by ID
     */
    private fun loadEntry() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val entry = repository.getEntryById(entryId)
                if (entry != null) {
                    _uiState.value = _uiState.value.copy(
                        entry = entry,
                        isLoading = false,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Entry not found"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Failed to load entry: ${e.message}"
                )
            }
        }
    }
    
    /**
     * Start editing the entry
     */
    fun startEditing() {
        val currentEntry = _uiState.value.entry
        if (currentEntry != null) {
            _uiState.value = _uiState.value.copy(
                isEditing = true,
                editedText = currentEntry.transcription ?: ""
            )
        }
    }
    
    /**
     * Cancel editing and revert to original text
     */
    fun cancelEditing() {
        val currentEntry = _uiState.value.entry
        _uiState.value = _uiState.value.copy(
            isEditing = false,
            editedText = currentEntry?.transcription ?: ""
        )
    }
    
    /**
     * Save the edited text
     */
    fun saveEditing() {
        viewModelScope.launch {
            val editedText = _uiState.value.editedText
            if (editedText.isNotBlank()) {
                try {
                    repository.updateEntryTranscription(entryId, editedText)
                    _uiState.value = _uiState.value.copy(
                        isEditing = false,
                        entry = _uiState.value.entry?.copy(
                            transcription = editedText
                        )
                    )
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to save changes: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Update the edited text
     */
    fun updateEditedText(text: String) {
        _uiState.value = _uiState.value.copy(editedText = text)
    }
    
    /**
     * Play the audio recording
     */
    fun playAudio() {
        val entry = _uiState.value.entry
        val audioPath = entry?.audioFilePath
        if (entry != null && audioPath != null && File(audioPath).exists()) {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(audioPath)
                    prepare()
                    start()
                }
                
                _audioPlayerState.value = AudioPlayerState.PLAYING
                
                mediaPlayer?.setOnCompletionListener {
                    _audioPlayerState.value = AudioPlayerState.IDLE
                }
                
                mediaPlayer?.setOnErrorListener { _, _, _ ->
                    _audioPlayerState.value = AudioPlayerState.ERROR("Failed to play audio")
                    true
                }
            } catch (e: Exception) {
                _audioPlayerState.value = AudioPlayerState.ERROR("Error playing audio: ${e.message}")
            }
        } else {
            _audioPlayerState.value = AudioPlayerState.ERROR("Audio file not found")
        }
    }
    
    /**
     * Pause the audio playback
     */
    fun pauseAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _audioPlayerState.value = AudioPlayerState.PAUSED
            }
        }
    }
    
    /**
     * Stop the audio playback
     */
    fun stopAudio() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.stop()
            }
            it.release()
        }
        mediaPlayer = null
        _audioPlayerState.value = AudioPlayerState.IDLE
    }
    
    /**
     * Resume audio playback
     */
    fun resumeAudio() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.start()
                _audioPlayerState.value = AudioPlayerState.PLAYING
            }
        }
    }
    
    /**
     * Delete the current entry
     */
    fun deleteEntry() {
        viewModelScope.launch {
            val entry = _uiState.value.entry
            if (entry != null) {
                try {
                    repository.deleteEntryById(entry.id)
                    _uiState.value = _uiState.value.copy(shouldNavigateBack = true)
                } catch (e: Exception) {
                    _uiState.value = _uiState.value.copy(
                        error = "Failed to delete entry: ${e.message}"
                    )
                }
            }
        }
    }
    
    /**
     * Clear any error state
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
        _audioPlayerState.value = AudioPlayerState.IDLE
    }
    
    /**
     * Mark navigation as handled
     */
    fun onNavigationHandled() {
        _uiState.value = _uiState.value.copy(shouldNavigateBack = false)
    }
    
    override fun onCleared() {
        super.onCleared()
        stopAudio()
    }
}

/**
 * UI state for the entry screen
 */
data class EntryUiState(
    val entry: DiaryEntry? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isEditing: Boolean = false,
    val editedText: String = "",
    val shouldNavigateBack: Boolean = false
)

/**
 * Audio player state
 */
sealed class AudioPlayerState {
    object IDLE : AudioPlayerState()
    object PLAYING : AudioPlayerState()
    object PAUSED : AudioPlayerState()
    data class ERROR(val message: String) : AudioPlayerState()
}
