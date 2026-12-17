package com.example.gerakpulih.ui.exercise

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gerakpulih.data.repository.PoseRepository
import com.example.gerakpulih.data.repository.SessionRepository
import com.example.gerakpulih.data.repository.UserPreferencesRepository
import com.example.gerakpulih.domain.exercise.DefaultExercises
import com.example.gerakpulih.domain.exercise.toRehabExercise
import com.example.gerakpulih.domain.logic.AngleSmoother
import com.example.gerakpulih.domain.logic.Feedback
import com.example.gerakpulih.domain.model.ExerciseSession
import com.example.gerakpulih.domain.model.PoseResult
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ExerciseSessionViewModel(
    savedStateHandle: SavedStateHandle,
    private val poseRepository: PoseRepository,
    private val sessionRepository: SessionRepository,
    private val prefs: UserPreferencesRepository,
    private val clock: () -> Long = System::currentTimeMillis, // bisa diganti di unit test
) : ViewModel() {

    private val exerciseId: String = requireNotNull(savedStateHandle["exerciseId"])
    private val exercise = requireNotNull(DefaultExercises.find(exerciseId)).toRehabExercise()
    private val repCounter = exercise.newRepCounter()
    private val smoother = AngleSmoother()
    private val startedAt = clock()
    private var isBusy = false

    private val _uiState = MutableStateFlow(
        ExerciseUiState(exerciseName = exercise.name, targetReps = exercise.targetReps, targetAngle = exercise.targetAngle)
    )
    val uiState: StateFlow<ExerciseUiState> = _uiState.asStateFlow()

    /** Berisi id sesi setelah disimpan; layar lalu pindah ke Hasil. */
    private val _savedSessionId = Channel<Long>(Channel.BUFFERED)
    val savedSessionId: Flow<Long> = _savedSessionId.receiveAsFlow()

    init {
        viewModelScope.launch {
            val side = prefs.profile.first().affectedSide
            _uiState.update { it.copy(side = side) }
        }
    }

    /** Dipanggil kamera tiap frame JPEG. Frame dibuang kalau frame sebelumnya masih diproses. */
    fun onFrame(jpeg: ByteArray) {
        if (isBusy || _uiState.value.isPaused) return
        isBusy = true
        viewModelScope.launch {
            poseRepository.detectPose(jpeg)
                .onSuccess { pose -> handlePose(pose) }
                .onFailure { _uiState.update { it.copy(feedback = Feedback.CONNECTION) } }
            isBusy = false
        }
    }

    fun onEvent(event: ExerciseEvent) {
        when (event) {
            ExerciseEvent.Pause -> _uiState.update { it.copy(isPaused = true, feedback = Feedback.PAUSED) }
            ExerciseEvent.Resume -> _uiState.update { it.copy(isPaused = false, feedback = Feedback.START) }
            ExerciseEvent.Finish -> finish()
        }
    }

    private fun handlePose(pose: PoseResult) {
        val elapsed = ((clock() - startedAt) / 1000).toInt()
        // Sendi bisa tidak terlihat: tampilkan pesan, jangan crash.
        val angle = exercise.measureAngle(pose, _uiState.value.side)?.let { smoother.smooth(it) }
        if (angle == null) {
            val msg = if (pose.personFound) Feedback.NOT_VISIBLE else Feedback.NO_PERSON
            _uiState.update { it.copy(pose = pose, currentAngle = null, feedback = msg, elapsedSec = elapsed) }
            return
        }
        repCounter.update(angle, clock())
        _uiState.update {
            it.copy(
                pose = pose,
                currentAngle = angle,
                maxAngle = maxOf(it.maxAngle, angle),
                repCount = repCounter.repCount,
                feedback = exercise.feedback(angle, repCounter.currentPhase),
                elapsedSec = elapsed,
            )
        }
    }

    private fun finish() {
        val s = _uiState.value
        _uiState.update { it.copy(isPaused = true) }
        viewModelScope.launch {
            val id = sessionRepository.saveSession(
                ExerciseSession(
                    exerciseId = exerciseId,
                    startedAt = startedAt,
                    durationSec = ((clock() - startedAt) / 1000).toInt(),
                    totalReps = s.repCount,
                    maxAngle = s.maxAngle,
                    side = s.side,
                )
            )
            _savedSessionId.send(id)
        }
    }
}