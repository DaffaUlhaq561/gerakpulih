package com.example.gerakpulih.data.repository

import com.example.gerakpulih.domain.exercise.Exercise
import com.example.gerakpulih.domain.model.ExerciseSession
import com.example.gerakpulih.domain.model.PoseResult
import com.example.gerakpulih.domain.model.Prescription
import com.example.gerakpulih.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface PoseRepository {
    suspend fun detectPose(frame: ByteArray): Result<PoseResult>
}

interface ExerciseRepository {
    fun observeExercises(): Flow<List<Exercise>>
    suspend fun getExercise(id: String): Exercise?
    /** Ambil katalog dari mock API lalu simpan ke Room. Gagal = tetap pakai data lokal. */
    suspend fun refresh(): Result<Unit>
}

interface SessionRepository {
    fun observeSessions(): Flow<List<ExerciseSession>>
    suspend fun getSession(sessionId: Long): ExerciseSession?
    /** Simpan sesi + repetisinya ke Room, kembalikan sessionId baru. */
    suspend fun saveSession(session: ExerciseSession): Long
    suspend fun updatePainScore(sessionId: Long, painScore: Int)
    /** Dipanggil SessionSyncWorker: unggah sesi yang belum tersinkron. */
    suspend fun syncPending(): Result<Int>
}

interface UserPreferencesRepository {
    val profile: Flow<UserProfile>
    suspend fun saveProfile(profile: UserProfile)
    suspend fun setOnboardingDone(done: Boolean)
}

/** Resep terapis (PRESCRIPTION) dari server. null = tidak ada resep atau sedang offline. */
interface PrescriptionRepository {
    suspend fun getActivePrescription(patientId: Long, exerciseId: String): Prescription?
}
