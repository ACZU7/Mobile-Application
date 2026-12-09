package com.example.mobileapplication.data.repository

import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.model.Session
import com.example.mobileapplication.data.model.UserProfile
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ResidentProfileTest {
    @Test fun guestsAndSignedOutUsersCannotReadSavedPersonalisation() = runTest {
        val saved = UserProfile(postcode = "BS1 5TR", vehicleRegistration = "AB12 CDE")
        for (session in listOf(null, Session(email = null, role = Role.GUEST), Session(email = "admin@example.com", role = Role.ADMIN))) {
            assertEquals(UserProfile(), residentProfile(flowOf(session), flowOf(saved)).first())
        }
    }

    @Test fun signedInResidentReceivesSavedPersonalisation() = runTest {
        val saved = UserProfile(postcode = "BS1 5TR", vehicleRegistration = "AB12 CDE")
        assertEquals(saved, residentProfile(flowOf(Session(email = "resident@example.com", role = Role.RESIDENT)), flowOf(saved)).first())
    }
}
