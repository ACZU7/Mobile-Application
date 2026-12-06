package com.example.mobileapplication.ui.auth

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mobileapplication.data.model.Role

/**
 * The app shell's own [SessionViewModel], for screens that need to know who is
 * signed in. It belongs to the activity, so the session is already loaded.
 */
@Composable
fun sharedSessionViewModel(): SessionViewModel =
    viewModel(viewModelStoreOwner = LocalActivity.current as ComponentActivity, factory = SessionViewModel.Factory)

/** True only for a signed-in resident. Guests must not see repairs, rent or any other personal data. */
@Composable
fun canSeePersonalData(sessionViewModel: SessionViewModel): Boolean {
    val state by sessionViewModel.state.collectAsStateWithLifecycle()
    return (state as? SessionState.SignedIn)?.session?.role == Role.RESIDENT
}
