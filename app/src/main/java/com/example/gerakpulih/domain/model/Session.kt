package com.example.gerakpulih.domain.model

/** Satu repetisi yang selesai dihitung RepCounter. */
data class RepResult(
    val repIndex: Int,
    val peakAngle: Float,
    val durationMs: Long,
)

/** Satu sesi latihan (disimpan di Room). */
data class ExerciseSession(
    val id: Long = 0,
    val exerciseId: String,
    val startedAt: Long,
    val durationSec: Int = 0,
    val totalReps: Int = 0,
    val maxAngle: Float = 0f,
    val side: Side = Side.RIGHT,
    val painScore: Int? = null,
    val synced: Boolean = false,
    val reps: List<RepResult> = emptyList(),
) {
    val sessionId: Long get() = id
    val maxAngleReached: Float get() = maxAngle
}

typealias Session = ExerciseSession
