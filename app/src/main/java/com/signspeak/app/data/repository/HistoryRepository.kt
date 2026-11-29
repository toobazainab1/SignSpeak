package com.signspeak.app.data.repository

import com.signspeak.app.data.local.HistoryDao
import com.signspeak.app.data.local.HistoryEntity
import kotlinx.coroutines.flow.Flow

// The ONLY class the UI should use for history. Nobody else writes database code.
class HistoryRepository(private val dao: HistoryDao) {

    val history: Flow<List<HistoryEntity>> = dao.getAll()

    suspend fun saveTranslation(text: String) {
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            dao.insert(HistoryEntity(text = clean, timestamp = System.currentTimeMillis()))
        }
    }

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun clearAll() = dao.deleteAll()
}
