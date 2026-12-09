package com.example.mobileapplication

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.example.mobileapplication.data.model.AppointmentPreference
import com.example.mobileapplication.data.model.IssueType
import com.example.mobileapplication.data.model.RepairRequest
import com.example.mobileapplication.data.model.RepairStatus
import com.example.mobileapplication.data.model.Room
import com.example.mobileapplication.ui.housing.RepairConfirmationScreen
import com.example.mobileapplication.ui.housing.RepairFormScreen
import com.example.mobileapplication.ui.housing.RepairFormState
import com.example.mobileapplication.ui.housing.RepairStep
import com.example.mobileapplication.ui.theme.MobileApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

/** Step 3 of the repair wizard (optional photos) and the photos on the confirmation screen. */
class RepairPhotosUiTest {
    @get:Rule val ui = createComposeRule()

    private fun text(id: Int, vararg args: Any) =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id, *args)

    @Test
    fun photosStep_addsUpToThree_andRemovesThem() {
        var state by mutableStateOf(RepairFormState(step = RepairStep.PHOTOS))
        var addTaps = 0
        ui.setContent {
            MobileApplicationTheme {
                RepairFormScreen(
                    state = state, onRoomSelected = {}, onIssueTypeSelected = {}, onDescriptionChanged = {},
                    onAppointmentSelected = {},
                    onAddPhoto = { addTaps++; state = state.copy(photos = state.photos + "file:///photos/$addTaps.jpg") },
                    onRemovePhoto = { uri -> state = state.copy(photos = state.photos - uri) },
                    onNext = {}, onPreviousStep = {}, onExit = null
                )
            }
        }

        // Optional: the hint says so, and the "coming soon" placeholder is gone.
        ui.onNodeWithText(text(R.string.housing_photos_skip_hint)).assertExists()
        ui.onNodeWithText("Add photos – coming soon").assertDoesNotExist()

        ui.onNodeWithText(text(R.string.street_photo_add)).performClick()
        // Once a photo is added, "continue without them" is hidden.
        ui.onNodeWithText(text(R.string.housing_photos_skip_hint)).assertDoesNotExist()
        ui.onNodeWithText(text(R.string.street_photo_add_another)).performClick()
        ui.onNodeWithText(text(R.string.street_photo_add_another)).performClick()
        assertEquals(3, state.photos.size)
        // At the limit the add tile disappears.
        ui.onNodeWithText(text(R.string.street_photo_add_another)).assertDoesNotExist()

        ui.onNodeWithContentDescription(text(R.string.street_photo_remove, 2)).performClick()
        assertEquals(listOf("file:///photos/1.jpg", "file:///photos/3.jpg"), state.photos)
        ui.onNodeWithText(text(R.string.street_photo_add_another)).assertExists()
    }

    @Test
    fun confirmation_showsTheAttachedPhotos() {
        val request = RepairRequest(
            reference = "HR-2026-0004", room = Room.KITCHEN, issueType = IssueType.LEAK,
            description = "Water is dripping under the sink.", appointmentPreference = AppointmentPreference.MORNING,
            createdDate = LocalDate.of(2026, 12, 2), status = RepairStatus.SUBMITTED,
            photoUris = listOf("file:///photos/a.jpg", "file:///photos/b.jpg")
        )
        ui.setContent { MobileApplicationTheme { RepairConfirmationScreen(request, onViewProgress = {}, onReportAnother = {}, onDone = {}) } }

        ui.onNodeWithText(text(R.string.housing_detail_photos)).assertExists()
        ui.onNodeWithContentDescription(text(R.string.housing_photo_description, 1)).assertExists()
        ui.onNodeWithContentDescription(text(R.string.housing_photo_description, 2)).assertExists()
    }
}
