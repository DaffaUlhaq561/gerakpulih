package com.example.gerakpulih.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gerakpulih.data.repository.SessionRepository
import com.example.gerakpulih.domain.exercise.DefaultExercises
import com.example.gerakpulih.domain.exercise.Exercise
import com.example.gerakpulih.domain.model.ExerciseSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class HistoryUiState(
    val sessions: List<ExerciseSession> = emptyList(),   // terbaru di atas
    val exercises: List<Exercise> = DefaultExercises.all,
    val filterExerciseId: String? = null,                // null = semua latihan
    val weekCounts: List<Int> = List(7) { 0 },           // jumlah sesi Senin..Minggu minggu ini
)

class HistoryViewModel(sessionRepository: SessionRepository) : ViewModel() {
    private val filter = MutableStateFlow<String?>(null)

    val uiState: StateFlow<HistoryUiState> =
        combine(sessionRepository.observeSessions(), filter) { sessions, f ->
            HistoryUiState(
                sessions = sessions.filter { f == null || it.exerciseId == f },
                filterExerciseId = f,
                weekCounts = countThisWeek(sessions),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setFilter(exerciseId: String?) { filter.value = exerciseId }

    private fun countThisWeek(sessions: List<ExerciseSession>): List<Int> {
        val monday = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val dayMs = 24L * 60 * 60 * 1000
        val counts = MutableList(7) { 0 }
        sessions.forEach { s ->
            val day = ((s.startedAt - monday) / dayMs).toInt()
            if (s.startedAt >= monday && day in 0..6) counts[day]++
        }
        return counts
    }
}