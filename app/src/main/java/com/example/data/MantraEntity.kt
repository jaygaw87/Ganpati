package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mantras")
data class MantraEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val translation: String = "",
    val isCustom: Boolean = true,
    val isFavorite: Boolean = false,
    val lastChanted: Long = 0
)
