package com.example.gerakpulih.domain

import com.example.gerakpulih.data.fake.FakePoseRepository
import com.example.gerakpulih.domain.exercise.ElbowFlexionExercise
import com.example.gerakpulih.domain.logic.AngleCalculator
import com.example.gerakpulih.domain.logic.RepCounter
import com.example.gerakpulih.domain.model.BodyPart
import com.example.gerakpulih.domain.model.Keypoint
import com.example.gerakpulih.domain.model.PoseResult
import com.example.gerakpulih.domain.model.Side
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RepCounterTest {
    private val elbow = ElbowFlexionExercise("elbow_flexion", "Tekuk Siku", 120f, 10f, 10)

    @Test
    fun sudutSikuSikuAdalah90() {
        val a = Keypoint(BodyPart.RIGHT_SHOULDER, 0f, 0f, 1f)
        val v = Keypoint(BodyPart.RIGHT_ELBOW, 0f, 1f, 1f)
        val c = Keypoint(BodyPart.RIGHT_WRIST, 1f, 1f, 1f)
        assertEquals(90f, AngleCalculator.angleAt(a, v, c)!!, 0.01f)
    }

    @Test
    fun duaGerakanPenuhDihitungDua() {
        val counter = RepCounter(upThreshold = 90f, downThreshold = 40f)
        val angles = listOf(10, 50, 95, 100, 60, 30, 10, 80, 95, 85, 35, 20)
        var t = 0L
        val reps = angles.mapNotNull { t += 200; counter.update(it.toFloat(), t) }
        assertEquals(2, counter.repCount)
        assertEquals(100f, reps[0].peakAngle)
    }

    @Test
    fun getaranDiSekitarAmbangTidakDihitung() {
        val counter = RepCounter(90f, 40f)
        var t = 0L
        listOf(10, 89, 91, 88, 92, 89, 91).forEach { t += 200; counter.update(it.toFloat(), t) }
        assertEquals(0, counter.repCount)
    }

    @Test
    fun sudutTekukSikuSesuaiPosePalsu() {
        val pose = FakePoseRepository.elbowPose(flexDeg = 90f, side = Side.RIGHT)
        assertEquals(90f, elbow.measureAngle(pose, Side.RIGHT)!!, 0.5f)
    }

    @Test
    fun lenganTidakTerlihatMenghasilkanNull() {
        val pose = PoseResult(
            100, 100, true,
            mapOf(BodyPart.RIGHT_SHOULDER to Keypoint(BodyPart.RIGHT_SHOULDER, 0f, 0f, 0.9f)),
        )
        assertNull(elbow.measureAngle(pose, Side.RIGHT))
    }
}
