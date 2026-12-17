package com.example.gerakpulih.domain.exercise

data class Exercise(
    val id: String,
    val name: String,
    val description: String,
    val type: String,          // "ELBOW_FLEXION" | "SHOULDER_FLEXION" | "LATERAL_REACH"
    val measuredJoint: String, // "SIKU" | "BAHU"
    val targetAngle: Float,
    val restAngle: Float,
    val targetReps: Int,
    val imageUrl: String? = null,
)

/** Ubah data latihan menjadi objek yang tahu cara mengukur sudut. */
fun Exercise.toRehabExercise(): RehabExercise = when (type) {
    "ELBOW_FLEXION" -> ElbowFlexionExercise(id, name, targetAngle, restAngle, targetReps)
    "SHOULDER_FLEXION" -> ShoulderFlexionExercise(id, name, targetAngle, restAngle, targetReps)
    "LATERAL_REACH" -> LateralReachExercise(id, name, targetAngle, restAngle, targetReps)
    else -> ShoulderFlexionExercise(id, name, targetAngle, restAngle, targetReps)
}

object DefaultExercises {
    val all = listOf(
        Exercise("elbow_flexion", "Tekuk Siku", "Duduk tegak, tekuk siku perlahan lalu luruskan.",
            "ELBOW_FLEXION", "SIKU", targetAngle = 120f, restAngle = 10f, targetReps = 10),
        Exercise("shoulder_flexion", "Angkat Lengan ke Depan", "Angkat lengan lurus ke depan setinggi bahu.",
            "SHOULDER_FLEXION", "BAHU", targetAngle = 90f, restAngle = 15f, targetReps = 10),
    )

    fun find(id: String): Exercise? = all.find { it.id == id }
}
