package com.lexidiary.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Enum representing the different types of entry blocks
 */
enum class BlockType {
    TEXT,
    PHOTO,
    AUDIO,
    VIDEO
}

/**
 * Entity representing a block within a diary entry.
 * 
 * Each entry can contain multiple blocks of different types (text, photo, audio, video).
 */
@Entity(
    tableName = "entry_blocks",
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["entryId"])
    ]
)
data class EntryBlock(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** Foreign key to the entry this block belongs to */
    val entryId: Long,
    
    /** Order of this block within the entry */
    val order: Int,
    
    /** Type of block (TEXT, PHOTO, AUDIO, VIDEO) */
    val type: BlockType,
    
    /** Text content for TEXT blocks */
    val text: String? = null,
    
    /** File path for media blocks (PHOTO, AUDIO, VIDEO) */
    val mediaPath: String? = null
)
