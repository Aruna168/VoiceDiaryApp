package com.lexidiary.app.network.model

import com.lexidiary.app.data.DiaryEntry
import java.time.format.DateTimeFormatter

data class EntryUploadRequest(
    val localId: Long,
    val transcription: String,
    val category: String,
    val categoryColor: String,
    val moodTag: String?,
    val people: List<String>,
    val audioFilePath: String,
    val audioAttachments: List<String>,
    val photoPaths: List<String>,
    val videoPaths: List<String>,
    val timestamp: String,
    val lastModified: String
)

data class EntryUploadResponse(
    val success: Boolean,
    val serverId: Long?
)

fun entryToUploadRequest(entry: DiaryEntry): EntryUploadRequest = EntryUploadRequest(
    localId = entry.id,
    transcription = entry.transcription,
    category = entry.category,
    categoryColor = entry.categoryColor,
    moodTag = entry.moodTag,
    people = entry.people,
    audioFilePath = entry.audioFilePath,
    audioAttachments = entry.audioAttachments,
    photoPaths = entry.photoPaths,
    videoPaths = entry.videoPaths,
    timestamp = entry.timestamp.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
    lastModified = entry.lastModified.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
)


