package com.example

import android.app.Application
import com.example.data.MorningBibleRepository
import com.example.data.db.MorningBibleDatabase
import com.example.data.importer.BibleImporter
import com.example.data.prefs.AppPreferencesRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MorningBibleApp : Application() {

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _seedingStatus = MutableStateFlow<String?>(null)
    val seedingStatus: StateFlow<String?> = _seedingStatus.asStateFlow()

    val database: MorningBibleDatabase by lazy {
        MorningBibleDatabase.getInstance(this)
    }

    val repository: MorningBibleRepository by lazy {
        MorningBibleRepository(database.bibleDao())
    }

    val preferencesRepository: AppPreferencesRepository by lazy {
        AppPreferencesRepository(this)
    }

    val bibleImporter: BibleImporter by lazy {
        BibleImporter(this, database.bibleDao())
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            try {
                runCatching {
                    database.ensureSeeded(this@MorningBibleApp) { status ->
                        _seedingStatus.value = status
                    }
                }
            } finally {
                _seedingStatus.value = null
            }
            // Pre-generate offline ambient pad once so first worship tap plays instantaneously
            runCatching { com.example.audio.AmbientFallbackAudio.getOrCreate(this@MorningBibleApp) }
        }
    }
}
