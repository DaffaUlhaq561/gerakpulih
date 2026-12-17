package com.example.gerakpulih.ui.result

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gerakpulih.data.repository.SessionRepository
import com.example.gerakpulih.domain.exercise.DefaultExercises
import com.example.gerakpulih.domain.model.ExerciseSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SessionResultUiState(
    val session: ExerciseSession? = null,   // null = masih memuat
    val exerciseName: String = "",
    val targetReps: Int = 0,
    val painScore: Int? = null,
)

class SessionResultViewModel(
    savedStateHandle: SavedStateHandle,
    private val sessionRepository: SessionRepository,
) : ViewModel() {
    private val sessionId: Long = requireNotNull(savedStateHandle["sessionId"])

    private val _uiState = MutableStateFlow(SessionResultUiState())
    val uiState: StateFlow<SessionResultUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val session = sessionRepository.getSession(sessionId) ?: return@launch
            val exercise = DefaultExercises.find(session.exerciseId)
            _uiState.value = SessionResultUiState(
                session = session,
                exerciseName = exercise?.name ?: session.exerciseId,
                targetReps = exercise?.targetReps ?: 0,
                painScore = session.painScore,
            )
        }
    }

    fun selectPain(score: Int) = _uiState.update { it.copy(painScore = score) }

    fun save(onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.value.painScore?.let { sessionRepository.updatePainScore(sessionId, it) }
            onDone()
        }
    }
}