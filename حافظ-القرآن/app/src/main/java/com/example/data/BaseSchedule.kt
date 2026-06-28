package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "base_schedule")
data class BaseSchedule(
    @PrimaryKey val dayIndex: Int, // 0 = Saturday to 6 = Friday
    val dayName: String,
    val isRest: Boolean,
    val isConfigured: Boolean,
    val memSurah: String,
    val memRange: String,
    val nearSurah: String,
    val nearRange: String,
    val farSurah: String,
    val farRange: String
)
