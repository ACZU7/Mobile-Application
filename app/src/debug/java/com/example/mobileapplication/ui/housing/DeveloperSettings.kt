package com.example.mobileapplication.ui.housing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.developerDataStore: DataStore<Preferences> by preferencesDataStore(name = "developer_settings")

/**
 * DEBUG BUILDS ONLY: developer settings that are off by default, so someone using a
 * debug build (for example a marker) never sees test tools unless they turn them on.
 *
 * Turn the test reminder button on (or off) with:
 * ```
 * adb shell am broadcast -n com.example.mobileapplication/.ui.housing.DeveloperSettingsReceiver --ez show_test_reminder true
 * ```
 */
class DeveloperSettings(private val store: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.developerDataStore)

    /** True when Rent account shows "Debug: show test reminder now". False until turned on. */
    val showTestReminder: Flow<Boolean> = store.data
        .catch { error -> if (error is IOException) emit(emptyPreferences()) else throw error }
        .map { it[SHOW_TEST_REMINDER] ?: false }

    suspend fun setShowTestReminder(enabled: Boolean) {
        store.edit { it[SHOW_TEST_REMINDER] = enabled }
    }

    companion object {
        /** The broadcast extra that turns the test reminder button on or off. */
        const val EXTRA_SHOW_TEST_REMINDER = "show_test_reminder"
        private val SHOW_TEST_REMINDER = booleanPreferencesKey("show_test_reminder")
    }
}

/** DEBUG BUILDS ONLY: receives the adb broadcast above and saves the setting. */
class DeveloperSettingsReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!intent.hasExtra(DeveloperSettings.EXTRA_SHOW_TEST_REMINDER)) return
        val enabled = intent.getBooleanExtra(DeveloperSettings.EXTRA_SHOW_TEST_REMINDER, false)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                DeveloperSettings(context).setShowTestReminder(enabled)
            } finally {
                pending.finish()
            }
        }
    }
}
