package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "jap_records")
data class JapRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val count: Int,
    val timestamp: Long = System.currentTimeMillis()
)
