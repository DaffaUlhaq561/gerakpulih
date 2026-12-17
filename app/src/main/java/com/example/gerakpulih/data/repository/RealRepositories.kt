package com.example.gerakpulih.data.repository

import com.example.gerakpulih.data.local.SessionDao
import com.example.gerakpulih.data.local.toDomain
import com.example.gerakpulih.data.local.toEntity
import com.example.gerakpulih.data.remote.PoseApi
import com.example.gerakpulih.data.remote.toDomain
import com.example.gerakpulih.domain.model.ExerciseSession
import com.example.gerakpulih.domain.model.PoseResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

/** Kirim JPEG ke server pose. */
class HuggingFacePoseRepository(private val api: PoseApi) : PoseRepository {
    override suspend fun detectPose(frame: ByteArray): Result<PoseResult> = runCatching {
        val body = frame.toRequestBody("image/jpeg".toMediaType())
        api.detect(MultipartBody.Part.createFormData("image", "frame.jpg", body)).toDomain()
    }
}

/** Simpan sesi ke Room. */
class DefaultSessionRepository(private val dao: SessionDao) : SessionRepository {
    override fun observeSessions(): Flow<List<ExerciseSession>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getSession(sessionId: Long): ExerciseSession? = dao.getById(sessionId)?.toDomain()

    override suspend fun saveSession(session: ExerciseSession): Long = dao.insert(session.toEntity())

    override suspend fun updatePainScore(sessionId: Long, painScore: Int) = dao.updatePainScore(sessionId, painScore)

    override suspend fun syncPending(): Result<Int> = Result.success(0)
}