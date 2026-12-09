package com.example.mobileapplication.ui.auth

import com.example.mobileapplication.data.model.Session
import com.example.mobileapplication.data.repository.AuthRepository
import com.example.mobileapplication.data.repository.AuthState
import com.example.mobileapplication.testutil.FakeAuthStore
import com.example.mobileapplication.testutil.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import kotlin.coroutines.EmptyCoroutineContext

/** Unit tests for [SessionViewModel]: a guest tapping "Sign in". */
class SessionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val store = FakeAuthStore(AuthState(session = Session.Guest))
    private val viewModel by lazy { SessionViewModel(AuthRepository(store, hashContext = EmptyCoroutineContext)) }

    @Test
    fun guestSignIn_asksForLogin_andKeepsTheGuestSession() = runTest {
        viewModel.onGuestSignIn()

        assertEquals(Unit, viewModel.loginRequests.first())
        assertEquals(Session.Guest, store.current.session)
        assertEquals(SessionState.SignedIn(Session.Guest), viewModel.state.value)
    }
}
