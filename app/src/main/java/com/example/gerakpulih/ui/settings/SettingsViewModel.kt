package com.example.gerakpulih.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gerakpulih.data.repository.UserPreferencesRepository
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.domain.model.UserProfile
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val prefs: UserPreferencesRepository) : ViewModel() {

    val profile: StateFlow<UserProfile> =
        prefs.profile.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserProfile())

    fun setSide(side: Side) = update { it.copy(affectedSide = side) }
    fun setDailyTarget(reps: Int) = update { it.copy(dailyTargetReps = reps.coerceIn(1, 500)) }

    private fun update(change: (UserProfile) -> UserProfile) {
        viewModelScope.launch { prefs.saveProfile(change(prefs.profile.first())) }
    }
}