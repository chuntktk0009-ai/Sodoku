package com.example.core

import android.content.Context
import com.example.storage.ChiBiDatabase
import com.example.storage.ChiBiRepository
import com.example.storage.PreferencesRepository

class ChiBiAppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database by lazy { ChiBiDatabase.getInstance(appContext) }
    private val preferencesRepository by lazy { PreferencesRepository(appContext) }

    val repository: ChiBiRepository by lazy {
        ChiBiRepository(database.chiBiDao(), preferencesRepository)
    }

    val soundManager: SoundEffectManager by lazy {
        SoundEffectManager()
    }
}
