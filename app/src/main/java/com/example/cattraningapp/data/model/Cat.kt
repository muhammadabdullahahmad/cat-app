package com.example.cattraningapp.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cats")
data class Cat(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val breed: String = "",
    val ageMonths: Int = 0,
    val photoUri: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
