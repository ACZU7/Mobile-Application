package com.example.mobileapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

/**
 * The owner to share a ViewModel between the screens of the nested graph [graphRoute]:
 * the graph's back-stack entry, found once per screen [entry].
 *
 * A screen can still be drawn for a moment after its graph has left the back stack,
 * for example while the app moves to Home after a guest signs in and the old back
 * stack is cleared. `getBackStackEntry` throws then, so this falls back to the
 * screen's own entry: the leaving screen gets a short-lived ViewModel of its own
 * instead of crashing the app.
 */
@Composable
fun rememberGraphEntry(navController: NavController, entry: NavBackStackEntry, graphRoute: String): ViewModelStoreOwner =
    remember(entry) { navController.findBackStackEntry(graphRoute) ?: entry }

/** The back-stack entry for [route], or null when it isn't on the back stack. */
fun NavController.findBackStackEntry(route: String): NavBackStackEntry? =
    try {
        getBackStackEntry(route)
    } catch (_: IllegalArgumentException) {
        null
    }
