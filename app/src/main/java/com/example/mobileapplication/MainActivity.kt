package com.example.mobileapplication

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mobileapplication.ui.navigation.BristolCityCompanionApp
import com.example.mobileapplication.ui.theme.MobileApplicationTheme

class MainActivity : ComponentActivity() {

    /** True after the rent reminder was tapped, until the app shell has opened Rent account. */
    private var openRentAccount by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Not again after rotation, or when reopened from Recents with the old intent.
        val reopened = savedInstanceState != null || intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        openRentAccount = !reopened && intent.action == ACTION_OPEN_RENT_ACCOUNT
        setContent {
            MobileApplicationTheme {
                BristolCityCompanionApp(
                    openRentAccount = openRentAccount,
                    onRentAccountOpened = { openRentAccount = false }
                )
            }
        }
    }

    /** The reminder was tapped while the app was already open. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == ACTION_OPEN_RENT_ACCOUNT) openRentAccount = true
    }

    companion object {
        private const val ACTION_OPEN_RENT_ACCOUNT = "com.example.mobileapplication.OPEN_RENT_ACCOUNT"

        /** Opens the app on Rent account, reusing the open activity if there is one. Used by the rent reminder. */
        fun rentAccountIntent(context: Context): Intent =
            Intent(context, MainActivity::class.java)
                .setAction(ACTION_OPEN_RENT_ACCOUNT)
                .addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
    }
}
