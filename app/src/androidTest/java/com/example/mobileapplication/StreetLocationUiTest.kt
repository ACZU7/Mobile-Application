package com.example.mobileapplication

import android.os.ParcelFileDescriptor
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.repository.StreetReportRepository
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain

/** Requires the documented emulator GPS fixture; verifies UI-to-Room coordinate propagation. */
class StreetLocationUiTest {
    val ui = createAndroidComposeRule<MainActivity>()
    @get:Rule val signedIn: RuleChain = RuleChain.outerRule(SignedInRule(Role.RESIDENT)).around(ui)
    @Test fun currentLocationMatchesSavedReport() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val description = "GPS fixture ${java.util.UUID.randomUUID()}"
        listOf("android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION").forEach { permission ->
            ParcelFileDescriptor.AutoCloseInputStream(instrumentation.uiAutomation.executeShellCommand(
                "pm grant ${context.packageName} $permission"
            )).use { it.readBytes() }
        }
        val manager = context.getSystemService(android.location.LocationManager::class.java)
        fun shell(command: String) = ParcelFileDescriptor.AutoCloseInputStream(
            instrumentation.uiAutomation.executeShellCommand(command)).use { it.readBytes() }
        shell("appops set ${context.packageName} android:mock_location allow")
        @Suppress("DEPRECATION")
        manager.addTestProvider(android.location.LocationManager.GPS_PROVIDER, false, false, false,
            false, true, true, true, android.location.Criteria.POWER_LOW, android.location.Criteria.ACCURACY_FINE)
        try {
            manager.setTestProviderEnabled(android.location.LocationManager.GPS_PROVIDER, true)
            ui.waitUntil(10_000) { ui.onAllNodesWithText("Report a street issue").fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Report a street issue").performScrollTo().performClick()
            manager.setTestProviderLocation(android.location.LocationManager.GPS_PROVIDER,
                android.location.Location(android.location.LocationManager.GPS_PROVIDER).apply {
                    latitude = 51.4566; longitude = -2.5937; accuracy = 1f
                    time = System.currentTimeMillis(); elapsedRealtimeNanos = android.os.SystemClock.elapsedRealtimeNanos()
                })
            ui.onNodeWithText("Use my location").performScrollTo().performClick()
            ui.waitUntil(20_000) { ui.onAllNodes(hasText("Submit report") and isEnabled()).fetchSemanticsNodes().isNotEmpty() }
            ui.onNodeWithText("Pothole").performScrollTo().performClick()
            ui.onNodeWithText(context.getString(R.string.street_description)).performScrollTo().performTextInput(description)
            ui.onNodeWithText("Submit report").performScrollTo().performClick()
            ui.waitUntil(10_000) { StreetReportRepository.getInstance(context).reports.value.any { it.description == description } }
            val saved = StreetReportRepository.getInstance(context).reports.value.first { it.description == description }
            assertEquals(51.4566, saved.latitude, 0.00001)
            assertEquals(-2.5937, saved.longitude, 0.00001)
            assertTrue(saved.locationLabel.contains("Nelson", ignoreCase = true))
        } finally {
            manager.removeTestProvider(android.location.LocationManager.GPS_PROVIDER)
            shell("appops set ${context.packageName} android:mock_location default")
        }
    }
}
