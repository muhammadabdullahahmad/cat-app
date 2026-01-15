package com.example.cattraningapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class TrickStatus {
    NOT_STARTED,
    IN_PROGRESS,
    LEARNED
}

@Entity(
    tableName = "trick_progress",
    foreignKeys = [
        ForeignKey(
            entity = Cat::class,
            parentColumns = ["id"],
            childColumns = ["catId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("catId"), Index("catId", "trickId", unique = true)]
)
data class TrickProgress(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val catId: Long,
    val trickId: String,
    val status: TrickStatus = TrickStatus.NOT_STARTED,
    val sessionsCount: Int = 0,
    val lastPracticed: Long? = null
)
