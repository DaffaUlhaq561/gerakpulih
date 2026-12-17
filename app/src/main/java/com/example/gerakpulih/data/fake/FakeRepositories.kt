package com.example.gerakpulih.data.fake

import com.example.gerakpulih.data.repository.ExerciseRepository
import com.example.gerakpulih.data.repository.PoseRepository
import com.example.gerakpulih.data.repository.PrescriptionRepository
import com.example.gerakpulih.data.repository.SessionRepository
import com.example.gerakpulih.data.repository.UserPreferencesRepository
import com.example.gerakpulih.domain.exercise.DefaultExercises
import com.example.gerakpulih.domain.exercise.Exercise
import com.example.gerakpulih.domain.model.BodyPart
import com.example.gerakpulih.domain.model.ExerciseSession
import com.example.gerakpulih.domain.model.Keypoint
import com.example.gerakpulih.domain.model.PoseResult
import com.example.gerakpulih.domain.model.Prescription
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlin.math.cos
import kotlin.math.sin

/** Lengan kanan menekuk-lurus terus. [angles] bisa diisi untuk test: sudut tekuk siku per panggilan. */
class FakePoseRepository(private val angles: List<Float>? = null) : PoseRepository {
    private var call = 0

    override suspend fun detectPose(frame: ByteArray): Result<PoseResult> {
        val flex = angles?.getOrNull(call) ?: (65f - 60f * cos(call * 0.25f)) // 5..125 derajat
        call++
        return Result.success(elbowPose(flex, Side.RIGHT))
    }

    companion object {
        /** PoseResult dengan siku ditekuk [flexDeg] derajat (0 = lurus ke bawah). */
        fun elbowPose(flexDeg: Float, side: Side): PoseResult {
            val (sh, el, wr, hip) = if (side == Side.RIGHT)
                listOf(BodyPart.RIGHT_SHOULDER, BodyPart.RIGHT_ELBOW, BodyPart.RIGHT_WRIST, BodyPart.RIGHT_HIP)
            else listOf(BodyPart.LEFT_SHOULDER, BodyPart.LEFT_ELBOW, BodyPart.LEFT_WRIST, BodyPart.LEFT_HIP)
            val rad = Math.toRadians(flexDeg.toDouble())
            val pts = listOf(
                Keypoint(sh, 200f, 200f, 0.9f),
                Keypoint(el, 200f, 300f, 0.9f),
                Keypoint(wr, 200f + 100f * sin(rad).toFloat(), 300f + 100f * cos(rad).toFloat(), 0.9f),
                Keypoint(hip, 200f, 450f, 0.9f),
            )
            return PoseResult(480, 640, true, pts.associateBy { it.part })
        }
    }
}

class FakeExerciseRepository(
    private val items: List<Exercise> = DefaultExercises.all,
) : ExerciseRepository {
    override fun observeExercises(): Flow<List<Exercise>> = flowOf(items)
    override suspend fun getExercise(id: String): Exercise? = items.find { it.id == id }
    override suspend fun refresh(): Result<Unit> = Result.success(Unit)
}

class FakeSessionRepository : SessionRepository {
    private val sessions = MutableStateFlow<List<ExerciseSession>>(emptyList())
    private var nextId = 1L

    override fun observeSessions(): Flow<List<ExerciseSession>> = sessions
    override suspend fun getSession(sessionId: Long) = sessions.value.find { it.sessionId == sessionId }

    override suspend fun saveSession(session: ExerciseSession): Long {
        val id = nextId++
        sessions.update { listOf(session.copy(id = id)) + it }
        return id
    }

    override suspend fun updatePainScore(sessionId: Long, painScore: Int) {
        sessions.update { list -> list.map { if (it.sessionId == sessionId) it.copy(painScore = painScore) else it } }
    }

    override suspend fun syncPending(): Result<Int> = Result.success(0)
}

class FakeUserPreferencesRepository(
    initial: UserProfile = UserProfile(name = "Pak Budi", onboardingDone = true),
) : UserPreferencesRepository {
    private val state = MutableStateFlow(initial)
    override val profile: Flow<UserProfile> = state
    override suspend fun saveProfile(profile: UserProfile) { state.value = profile }
    override suspend fun setOnboardingDone(done: Boolean) { state.update { it.copy(onboardingDone = done) } }
}

/** Default tanpa resep; isi [prescription] untuk mencoba target dari terapis. */
class FakePrescriptionRepository(private val prescription: Prescription? = null) : PrescriptionRepository {
    override suspend fun getActivePrescription(patientId: Long, exerciseId: String): Prescription? =
        prescription?.takeIf { it.patientId == patientId && it.exerciseId == exerciseId }
}
