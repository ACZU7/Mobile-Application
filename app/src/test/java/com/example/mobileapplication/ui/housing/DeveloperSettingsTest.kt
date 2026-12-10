package com.example.mobileapplication.ui.housing

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/** Unit tests for the debug-only [DeveloperSettings]: the test reminder button is off until turned on (#66). */
class DeveloperSettingsTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val scope = CoroutineScope(UnconfinedTestDispatcher() + SupervisorJob())
    private val settings by lazy {
        DeveloperSettings(PreferenceDataStoreFactory.create(scope = scope) { folder.newFile("dev.preferences_pb").also { it.delete() } })
    }

    @After
    fun tearDown() = scope.cancel()

    @Test
    fun testReminderButton_isOffByDefault() = runTest {
        assertFalse(settings.showTestReminder.first())
    }

    @Test
    fun testReminderButton_canBeTurnedOnAndOff() = runTest {
        settings.setShowTestReminder(true)
        assertTrue(settings.showTestReminder.first())
        settings.setShowTestReminder(false)
        assertFalse(settings.showTestReminder.first())
    }
}
