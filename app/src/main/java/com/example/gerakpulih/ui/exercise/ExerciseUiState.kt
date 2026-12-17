package com.example.gerakpulih.ui.exercise

import com.example.gerakpulih.domain.logic.Feedback
import com.example.gerakpulih.domain.model.PoseResult
import com.example.gerakpulih.domain.model.Side

data class ExerciseUiState(
    val exerciseName: String = "",
    val side: Side = Side.RIGHT,
    val targetReps: Int = 0,
    val targetAngle: Float = 0f,
    val repCount: Int = 0,
    val currentAngle: Float? = null,   // null = lengan tidak terlihat
    val maxAngle: Float = 0f,
    val feedback: Feedback = Feedback.START,
    val pose: PoseResult? = null,      // untuk menggambar kerangka tubuh
    val elapsedSec: Int = 0,
    val isPaused: Boolean = false,
)

/** Aksi dari layar ke ViewModel. */
sealed interface ExerciseEvent {
    data object Pause : ExerciseEvent
    data object Resume : ExerciseEvent
    data object Finish : ExerciseEvent
}
