package com.example.gerakpulih.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gerakpulih.data.repository.SessionRepository
import com.example.gerakpulih.data.repository.UserPreferencesRepository
import com.example.gerakpulih.domain.exercise.DefaultExercises
import com.example.gerakpulih.domain.exercise.Exercise
import com.example.gerakpulih.domain.model.Side
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class HomeUiState(
    val patientName: String = "",
    val affectedSide: Side = Side.RIGHT,
    val todayReps: Int = 0,
    val dailyTarget: Int = 20,
    val exercises: List<Exercise> = DefaultExercises.all,
)

class HomeViewModel(
    sessionRepository: SessionRepository,
    prefs: UserPreferencesRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> =
        combine(prefs.profile, sessionRepository.observeSessions()) { profile, sessions ->
            HomeUiState(
                patientName = profile.name,
                affectedSide = profile.affectedSide,
                todayReps = sessions.filter { it.startedAt >= startOfToday() }.sumOf { it.totalReps },
                dailyTarget = profile.dailyTargetReps,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    private fun startOfToday(): Long = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}