package com.lexidiary.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDateTime

/**
 * Entity representing a diary entry in the Room database.
 * 
 * This class stores both the transcribed text and the path to the audio file.
 * All data is stored locally on the device for privacy.
 */
@Entity(tableName = "diary_entries")
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** The transcribed text from the voice recording */
    val transcription: String,
    
    /** File path to the primary audio recording (stored locally) */
    val audioFilePath: String,
    
    /** Optional additional audio notes paths */
    val audioAttachments: List<String> = emptyList(),
    
    /** Photo file paths stored locally before sync */
    val photoPaths: List<String> = emptyList(),
    
    /** Video file paths stored locally before sync */
    val videoPaths: List<String> = emptyList(),
    
    /** Category: Personal, Work, or custom */
    val category: String = "Personal",
    
    /** Hex color or named palette key for custom category */
    val categoryColor: String = "#6750A4",
    
    /** Auto-detected mood tag */
    val moodTag: String? = null,
    
    /** People/pets mentioned */
    val people: List<String> = emptyList(),
    
    /** Optional reminder time linked to this entry */
    val reminderTime: LocalDateTime? = null,
    
    /** Server-assigned ID after sync (XAMPP/MySQL) */
    val serverId: Long? = null,
    
    /** Whether this entry has been successfully synced to server */
    val isSynced: Boolean = false,
    
    /** Timestamp when the entry was created */
    val timestamp: LocalDateTime = LocalDateTime.now(),
    
    /** Timestamp when the entry was last modified (for editing) */
    val lastModified: LocalDateTime = LocalDateTime.now()
)
