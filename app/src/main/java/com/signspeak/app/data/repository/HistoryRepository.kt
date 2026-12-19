package com.signspeak.app.data.repository

import com.signspeak.app.data.local.HistoryDao
import com.signspeak.app.data.local.HistoryEntity
import kotlinx.coroutines.flow.Flow

// The ONLY class the UI should use for history.
// All database operations are handled here.
class HistoryRepository(private val dao: HistoryDao) {

    // Observe all saved translations (newest first).
    val history: Flow<List<HistoryEntity>> = dao.getAll()

    // Save a translated sentence.
    suspend fun saveTranslation(text: String): Boolean {
        val cleanText = text.trim()

        if (cleanText.isBlank()) {
            return false
        }

        dao.insert(
            HistoryEntity(
                text = cleanText,
                timestamp = System.currentTimeMillis()
            )
        )

        return true
    }

    // Delete one translation using its ID.
    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    // Delete all saved translations.
    suspend fun clearAll() {
        dao.deleteAll()
    }
}
