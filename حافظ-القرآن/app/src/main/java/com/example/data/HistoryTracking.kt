package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_tracking")
data class HistoryTracking(
    @PrimaryKey val dateStr: String, // YYYY-MM-DD
    val dayName: String,
    val dayIndex: Int,
    val isRest: Boolean,
    val isConfigured: Boolean,
    val memSurah: String,
    val memRange: String,
    val memDone: Boolean,
    val nearSurah: String,
    val nearRange: String,
    val nearDone: Boolean,
    val farSurah: String,
    val farRange: String,
    val farDone: Boolean
)
