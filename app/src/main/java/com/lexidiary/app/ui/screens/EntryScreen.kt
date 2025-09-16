package com.lexidiary.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lexidiary.app.R
import com.lexidiary.app.ui.AudioPlayerState
import com.lexidiary.app.ui.EntryViewModel
import com.lexidiary.app.ui.components.DeleteConfirmationDialog
import com.airbnb.lottie.compose.*
import java.time.format.DateTimeFormatter

/**
 * Entry screen for displaying and editing individual diary entries.
 * 
 * Shows the full transcription, provides audio playback controls,
 * and allows editing of the transcribed text.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(
    viewModel: EntryViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val audioPlayerState by viewModel.audioPlayerState.collectAsState()
    
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    // Handle navigation back when entry is deleted
    LaunchedEffect(uiState.shouldNavigateBack) {
        if (uiState.shouldNavigateBack) {
            viewModel.onNavigationHandled()
            onNavigateBack()
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.entry_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    // Edit button
                    if (!uiState.isEditing) {
                        IconButton(onClick = { viewModel.startEditing() }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.entry_edit)
                            )
                        }
                    }
                    
                    // Delete button
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.entry_delete)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                
                uiState.entry == null -> {
                    Text(
                        text = "Entry not found",
                        modifier = Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        // Mood animation placeholder when detected
                        val composition by rememberLottieComposition(LottieCompositionSpec.Asset("lottie/mood_emoji.json"))
                        val progress by animateLottieCompositionAsState(composition, iterations = LottieConstants.IterateForever)
                        LottieAnimation(
                            composition = composition,
                            progress = { progress },
                            modifier = Modifier.size(96.dp)
                        )
                        // Date and time
                        Text(
                            text = uiState.entry!!.createdAt.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Audio player
                        AudioPlayer(
                            audioPlayerState = audioPlayerState,
                            onPlay = { viewModel.playAudio() },
                            onPause = { viewModel.pauseAudio() },
                            onResume = { viewModel.resumeAudio() },
                            onStop = { viewModel.stopAudio() }
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Transcription content
                        if (uiState.isEditing) {
                            EditingContent(
                                text = uiState.editedText,
                                onTextChange = { viewModel.updateEditedText(it) },
                                onSave = { viewModel.saveEditing() },
                                onCancel = { viewModel.cancelEditing() }
                            )
                        } else {
                            TranscriptionContent(
                                text = uiState.entry!!.transcription ?: ""
                            )
                        }
                    }
                }
            }
            
            // Error snackbar
            uiState.error?.let { error ->
                LaunchedEffect(error) {
                    // Show error snackbar
                }
            }
        }
    }
    
    // Delete confirmation dialog
    if (showDeleteDialog) {
        DeleteConfirmationDialog(
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteEntry()
            }
        )
    }
}

/**
 * Audio player component
 */
@Composable
private fun AudioPlayer(
    audioPlayerState: AudioPlayerState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onStop: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Audio Recording",
                style = MaterialTheme.typography.titleMedium
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (audioPlayerState) {
                    is AudioPlayerState.IDLE -> {
                        Button(onClick = onPlay) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.entry_play_audio)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.entry_play_audio))
                        }
                    }
                    
                    is AudioPlayerState.PLAYING -> {
                        Button(onClick = onPause) {
                            Icon(
                                imageVector = Icons.Default.Pause,
                                contentDescription = stringResource(R.string.entry_pause_audio)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.entry_pause_audio))
                        }
                        
                        Button(onClick = onStop) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = stringResource(R.string.entry_stop_audio)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.entry_stop_audio))
                        }
                    }
                    
                    is AudioPlayerState.PAUSED -> {
                        Button(onClick = onResume) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.entry_play_audio)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Resume")
                        }
                        
                        Button(onClick = onStop) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = stringResource(R.string.entry_stop_audio)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.entry_stop_audio))
                        }
                    }
                    
                    is AudioPlayerState.ERROR -> {
                        Text(
                            text = audioPlayerState.message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

/**
 * Transcription content display
 */
@Composable
private fun TranscriptionContent(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            style = MaterialTheme.typography.bodyLarge,
            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5
        )
    }
}

/**
 * Editing content with text field
 */
@Composable
private fun EditingContent(
    text: String,
    onTextChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            label = { Text("Edit transcription") },
            textStyle = MaterialTheme.typography.bodyLarge
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onSave,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.entry_save))
            }
            
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.entry_cancel))
            }
        }
    }
}
