package com.example.cattraningapp.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "training_sessions",
    foreignKeys = [
        ForeignKey(
            entity = Cat::class,
            parentColumns = ["id"],
            childColumns = ["catId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("catId")]
)
data class TrainingSession(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val catId: Long,
    val trickId: String,
    val date: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 0,
    val notes: String = ""
)
