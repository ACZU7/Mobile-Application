package com.example.mobileapplication.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/** Remembers whether the "Demo" line on Home was dismissed. An interface so tests can use a fake. */
interface DemoNoticeSettings {
    /** True once the line has been dismissed on this phone. */
    val dismissed: Flow<Boolean>

    /** Hides the line from now on. */
    suspend fun dismiss()
}

private val Context.demoNoticeDataStore: DataStore<Preferences> by preferencesDataStore(name = "demo_notice")

/** Keeps the choice in Preferences DataStore, so the line doesn't come back every time the app opens. */
class DataStoreDemoNoticeSettings(context: Context) : DemoNoticeSettings {

    private val store = context.applicationContext.demoNoticeDataStore

    override val dismissed: Flow<Boolean> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { it[DISMISSED] ?: false }

    override suspend fun dismiss() {
        store.edit { it[DISMISSED] = true }
    }

    private companion object {
        val DISMISSED = booleanPreferencesKey("dismissed")
    }
}
