package com.example.gerakpulih.domain.model

/** Profil pasien (disimpan di DataStore). */
data class UserProfile(
    val userId: Long = 1,
    val name: String = "",
    val affectedSide: Side = Side.RIGHT,
    val dailyTargetReps: Int = 20,
    val onboardingDone: Boolean = false,
    val patientId: Long = 1,
)
