package com.example.data

import kotlinx.coroutines.flow.Flow

class QuranRepository(private val quranDao: QuranDao) {
    val baseSchedule: Flow<List<BaseSchedule>> = quranDao.getBaseSchedule()
    val allHistory: Flow<List<HistoryTracking>> = quranDao.getAllHistory()

    suspend fun insertBaseSchedule(schedule: List<BaseSchedule>) {
        quranDao.insertBaseSchedule(schedule)
    }

    suspend fun insertBaseScheduleSingle(schedule: BaseSchedule) {
        quranDao.insertBaseScheduleSingle(schedule)
    }

    suspend fun getHistoryForDate(dateStr: String): HistoryTracking? {
        return quranDao.getHistoryForDate(dateStr)
    }

    suspend fun insertHistory(history: HistoryTracking) {
        quranDao.insertHistory(history)
    }

    suspend fun deleteHistoryForDate(dateStr: String) {
        quranDao.deleteHistoryForDate(dateStr)
    }
}
