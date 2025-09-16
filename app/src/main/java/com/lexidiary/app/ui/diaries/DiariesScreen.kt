package com.lexidiary.app.ui.diaries

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lexidiary.app.data.db.entities.Diary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DiariesScreen(
    onOpenDiary: (Long) -> Unit,
    vm: DiariesViewModel = viewModel()
) {
    val diaries by vm.diaries.collectAsState()
    val counts by vm.counts.collectAsState()

    var showAdd by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("Add Diary") }
    var name by remember { mutableStateOf("") }
    var color by remember { mutableStateOf(0xFF6750A4.toLong()) }
    var editingId by remember { mutableStateOf<Long?>(null) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = {
                dialogTitle = "Add Diary"
                name = ""
                color = 0xFF6750A4.toLong()
                editingId = null
                showAdd = true
            }) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("Diaries", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))

            if (diaries.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No diaries yet. Tap + to add")
                }
            } else {
                val columns = if (diaries.size >= 3) 3 else 2
                LazyVerticalGrid(columns = GridCells.Fixed(columns), verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(diaries, key = { it.id }) { diary ->
                        val entryCount = counts[diary.id] ?: 0
                        DiaryBookCard(
                            diary = diary,
                            count = entryCount,
                            onClick = { onOpenDiary(diary.id) },
                            onLongPressRename = {
                                dialogTitle = "Rename Diary"
                                name = diary.name
                                color = diary.color
                                editingId = diary.id
                                showAdd = true
                            },
                            onLongPressDelete = { vm.deleteDiary(diary.id) }
                        )
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddOrRenameDiaryDialog(
            title = dialogTitle,
            name = name,
            color = color,
            onNameChange = { name = it },
            onColorChange = { color = it },
            onDismiss = { showAdd = false },
            onConfirm = {
                if (name.isNotBlank()) {
                    if (editingId == null) vm.addDiary(name.trim(), color) else vm.renameDiary(editingId!!, name.trim())
                    vm.refreshCounts()
                    showAdd = false
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DiaryBookCard(
    diary: Diary,
    count: Int,
    onClick: () -> Unit,
    onLongPressRename: () -> Unit,
    onLongPressDelete: () -> Unit
) {
    Surface(
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .aspectRatio(0.7f)
            .combinedClickable(onClick = onClick, onLongClick = onLongPressRename, onLongClickLabel = "Rename/Delete")
    ) {
        Box(Modifier.fillMaxSize().padding(12.dp)) {
            // Book body
            val bookColor = Color(diary.color.toInt())
            Surface(
                color = bookColor,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 0.dp,
                modifier = Modifier.fillMaxSize().clip(MaterialTheme.shapes.medium)
            ) {}

            // Title and badge overlay
            Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Text(diary.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.SemiBold)
                AssistChip(onClick = {}, label = { Text("$count entries") })
            }

            // Context actions on long-press via dropdown
            var showMenu by remember { mutableStateOf(false) }
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
                AnimatedVisibility(visible = showMenu) {
                    DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                        DropdownMenuItem(text = { Text("Rename") }, onClick = { showMenu = false; onLongPressRename() })
                        DropdownMenuItem(text = { Text("Delete") }, onClick = { showMenu = false; onLongPressDelete() })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AddOrRenameDiaryDialog(
    title: String,
    name: String,
    color: Long,
    onNameChange: (String) -> Unit,
    onColorChange: (Long) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = onNameChange, label = { Text("Name") }, singleLine = true)
                // Simple color presets
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val presets = listOf(0xFF6750A4.toLong(), 0xFF1976D2.toLong(), 0xFF388E3C.toLong(), 0xFFFF9800.toLong(), 0xFF9C27B0.toLong())
                    presets.forEach { c ->
                        val selected = c == color
                        Surface(
                            color = Color(c.toInt()),
                            shape = MaterialTheme.shapes.small,
                            tonalElevation = if (selected) 4.dp else 0.dp,
                            modifier = Modifier.size(36.dp).clip(MaterialTheme.shapes.small)
                        ) {
                            Box(Modifier.fillMaxSize().combinedClickable(onClick = { onColorChange(c) }))
                        }
                    }
                }
            }
        }
    )
}
