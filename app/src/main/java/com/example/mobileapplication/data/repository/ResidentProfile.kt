package com.example.mobileapplication.data.repository

import android.content.Context
import com.example.mobileapplication.data.model.Role
import com.example.mobileapplication.data.model.Session
import com.example.mobileapplication.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged

/** Saved personalisation is available only while the resident account is signed in. */
fun residentProfile(session: Flow<Session?>, profile: Flow<UserProfile>): Flow<UserProfile> =
    combine(session, profile) { current, saved ->
        if (current?.role == Role.RESIDENT) saved else UserProfile()
    }.distinctUntilChanged()

fun residentProfile(context: Context): Flow<UserProfile> = residentProfile(
    AuthRepository.getInstance(context).session, DataStoreProfileRepository(context).profile
)
