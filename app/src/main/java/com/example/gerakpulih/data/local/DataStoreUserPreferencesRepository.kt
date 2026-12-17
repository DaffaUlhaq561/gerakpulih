package com.example.gerakpulih.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.gerakpulih.data.repository.UserPreferencesRepository
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

class DataStoreUserPreferencesRepository(private val context: Context) : UserPreferencesRepository {
    private val userIdKey = longPreferencesKey("user_id")
    private val nameKey = stringPreferencesKey("name")
    private val sideKey = stringPreferencesKey("affected_side")
    private val targetKey = intPreferencesKey("daily_target")
    private val onboardingDoneKey = booleanPreferencesKey("onboarding_done")
    private val patientIdKey = longPreferencesKey("patient_id")

    override val profile: Flow<UserProfile> = context.dataStore.data.map { p ->
        UserProfile(
            userId = p[userIdKey] ?: 1L,
            name = p[nameKey] ?: "",
            affectedSide = if (p[sideKey] == Side.LEFT.name) Side.LEFT else Side.RIGHT,
            dailyTargetReps = p[targetKey] ?: 20,
            onboardingDone = p[onboardingDoneKey] ?: false,
            patientId = p[patientIdKey] ?: 1L,
        )
    }

    override suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { p ->
            p[userIdKey] = profile.userId
            p[nameKey] = profile.name
            p[sideKey] = profile.affectedSide.name
            p[targetKey] = profile.dailyTargetReps
            p[onboardingDoneKey] = profile.onboardingDone
            p[patientIdKey] = profile.patientId
        }
    }

    override suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { p ->
            p[onboardingDoneKey] = done
        }
    }
}