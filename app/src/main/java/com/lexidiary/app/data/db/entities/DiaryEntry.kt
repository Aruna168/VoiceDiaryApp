package com.lexidiary.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entity representing a diary entry in the Room database.
 * 
 * Each entry belongs to a specific diary and can contain multiple blocks.
 */
@Entity(
    tableName = "diary_entries",
    foreignKeys = [
        ForeignKey(
            entity = Diary::class,
            parentColumns = ["id"],
            childColumns = ["diaryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["diaryId"])
    ]
)
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** Foreign key to the diary this entry belongs to */
    val diaryId: Long,
    
    /** Timestamp when the entry was created */
    val createdAt: Long = System.currentTimeMillis(),
    
    /** Timestamp when the entry was last updated */
    val updatedAt: Long = System.currentTimeMillis(),
    
    /** Optional timestamp when the entry should be unlocked (for encrypted entries) */
    val unlockAt: Long? = null,
    
    /** Whether this entry is encrypted */
    val isEncrypted: Boolean = false,
    
    /** Auto-detected mood tag */
    val mood: String? = null,
    
    /** Server-assigned ID after sync */
    val serverId: String? = null,
    
    /** Transcription of the audio recording */
    val transcription: String? = null,
    
    /** Path to the audio file */
    val audioFilePath: String? = null,
    
    /** Whether this entry has been successfully synced to server */
    val isSynced: Boolean = false
)
