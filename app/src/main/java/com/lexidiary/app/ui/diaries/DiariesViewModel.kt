package com.lexidiary.app.ui.diaries

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lexidiary.app.data.db.AppDatabase
import com.lexidiary.app.data.db.entities.Diary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DiariesViewModel(application: Application) : AndroidViewModel(application) {
    private val database: AppDatabase = AppDatabase.getDatabase(application)
    private val diaryDao = database.diaryDao()
    private val entryDao = database.entryDao()

    val diaries: StateFlow<List<Diary>> = diaryDao
        .getAllDiaries()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _counts = MutableStateFlow<Map<Long, Int>>(emptyMap())
    val counts: StateFlow<Map<Long, Int>> = _counts.asStateFlow()

    init {
        refreshCounts()
    }

    fun refreshCounts() {
        viewModelScope.launch {
            val current = diaries.value
            val map = mutableMapOf<Long, Int>()
            for (d in current) {
                map[d.id] = diaryDao.getEntryCountForDiary(d.id)
            }
            _counts.value = map
        }
    }

    fun addDiary(name: String, color: Long) {
        viewModelScope.launch {
            diaryDao.insertDiary(Diary(name = name, color = color))
            refreshCounts()
        }
    }

    fun renameDiary(id: Long, newName: String) {
        viewModelScope.launch {
            diaryDao.renameDiary(id, newName)
            refreshCounts()
        }
    }

    fun deleteDiary(id: Long) {
        viewModelScope.launch {
            diaryDao.deleteDiaryById(id)
            refreshCounts()
        }
    }
}
