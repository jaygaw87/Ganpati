package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteItem(
    @PrimaryKey val id: String,
    val category: String, // aarti, mantra, chalisa, wallpaper, festival, etc.
    val title: String,
    val subtitle: String = "",
    val savedAt: Long = System.currentTimeMillis()
)
