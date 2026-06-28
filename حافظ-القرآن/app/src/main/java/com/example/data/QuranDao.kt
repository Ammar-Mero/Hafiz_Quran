package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM base_schedule ORDER BY dayIndex ASC")
    fun getBaseSchedule(): Flow<List<BaseSchedule>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaseSchedule(schedule: List<BaseSchedule>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBaseScheduleSingle(schedule: BaseSchedule)

    @Query("SELECT * FROM history_tracking")
    fun getAllHistory(): Flow<List<HistoryTracking>>

    @Query("SELECT * FROM history_tracking WHERE dateStr = :dateStr")
    suspend fun getHistoryForDate(dateStr: String): HistoryTracking?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: HistoryTracking)

    @Query("DELETE FROM history_tracking WHERE dateStr = :dateStr")
    suspend fun deleteHistoryForDate(dateStr: String)
}
