package com.example.gerakpulih.ui

import androidx.lifecycle.SavedStateHandle
import com.example.gerakpulih.data.fake.FakePoseRepository
import com.example.gerakpulih.data.fake.FakeSessionRepository
import com.example.gerakpulih.data.fake.FakeUserPreferencesRepository
import com.example.gerakpulih.ui.exercise.ExerciseEvent
import com.example.gerakpulih.ui.exercise.ExerciseSessionViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExerciseSessionViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun duaRepetisiTerhitungLaluTersimpan() = runTest(dispatcher) {
        // Sudut tekuk siku per frame: 2 gerakan penuh.
        val angles = listOf(5f, 5f, 60f, 110f, 120f, 120f, 60f, 10f, 5f, 5f, 60f, 115f, 120f, 120f, 50f, 10f, 5f, 5f)
        var now = 1_000L
        val sessions = FakeSessionRepository()
        val vm = ExerciseSessionViewModel(
            SavedStateHandle(mapOf("exerciseId" to "elbow_flexion")),
            FakePoseRepository(angles), sessions, FakeUserPreferencesRepository(),
            clock = { now },
        )

        repeat(angles.size) { now += 300; vm.onFrame(ByteArray(0)) }
        assertEquals(2, vm.uiState.value.repCount)

        vm.onEvent(ExerciseEvent.Finish)
        assertEquals(2, sessions.observeSessions().first().single().totalReps)
    }
}
