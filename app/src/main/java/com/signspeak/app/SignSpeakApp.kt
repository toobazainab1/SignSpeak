package com.signspeak.app

import android.app.Application
import com.signspeak.app.data.local.AppDatabase
import com.signspeak.app.data.repository.HistoryRepository

// Simple app-wide holder so every screen can reach the same database/repository.
class SignSpeakApp : Application() {
    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val historyRepository: HistoryRepository by lazy { HistoryRepository(database.historyDao()) }
}
