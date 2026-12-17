package com.example.gerakpulih.domain.exercise

import com.example.gerakpulih.domain.logic.AngleCalculator
import com.example.gerakpulih.domain.logic.Feedback
import com.example.gerakpulih.domain.logic.RepCounter
import com.example.gerakpulih.domain.logic.RepCounter.Phase
import com.example.gerakpulih.domain.model.BodyPart
import com.example.gerakpulih.domain.model.PoseResult
import com.example.gerakpulih.domain.model.Side

/** Sudut yang dikembalikan selalu "makin besar = makin jauh bergerak". */
abstract class RehabExercise(
    val id: String,
    val name: String,
    val targetAngle: Float,
    val restAngle: Float,
    val targetReps: Int,
) {
    /** Sudut sendi sisi [side], atau null bila sendi tidak terlihat. */
    abstract fun measureAngle(pose: PoseResult, side: Side): Float?

    open val upThreshold: Float get() = restAngle + (targetAngle - restAngle) * 0.8f
    open val downThreshold: Float get() = restAngle + (targetAngle - restAngle) * 0.3f

    fun newRepCounter() = RepCounter(upThreshold, downThreshold)

    open fun feedback(angle: Float, phase: Phase): Feedback = when {
        phase == Phase.NAIK -> Feedback.GOOD_LOWER
        angle >= downThreshold -> Feedback.RAISE_MORE
        else -> Feedback.START
    }

    /** Sudut di [vertex] dari tiga titik; null bila salah satu tidak terlihat. */
    protected fun PoseResult.angle(a: BodyPart, vertex: BodyPart, c: BodyPart): Float? {
        val pa = point(a) ?: return null
        val pv = point(vertex) ?: return null
        val pc = point(c) ?: return null
        return AngleCalculator.angleAt(pa, pv, pc)
    }

    protected fun Side.shoulder() = if (this == Side.LEFT) BodyPart.LEFT_SHOULDER else BodyPart.RIGHT_SHOULDER
    protected fun Side.elbow() = if (this == Side.LEFT) BodyPart.LEFT_ELBOW else BodyPart.RIGHT_ELBOW
    protected fun Side.wrist() = if (this == Side.LEFT) BodyPart.LEFT_WRIST else BodyPart.RIGHT_WRIST
    protected fun Side.hip() = if (this == Side.LEFT) BodyPart.LEFT_HIP else BodyPart.RIGHT_HIP
}

/** Tekuk siku: 0 = lengan lurus, makin ditekuk makin besar. */
class ElbowFlexionExercise(
    id: String = "elbow_flexion", name: String = "Tekuk Siku",
    targetAngle: Float = 120f, restAngle: Float = 10f, targetReps: Int = 10,
) : RehabExercise(id, name, targetAngle, restAngle, targetReps) {
    override fun measureAngle(pose: PoseResult, side: Side): Float? =
        pose.angle(side.shoulder(), side.elbow(), side.wrist())?.let { 180f - it }
}

/** Angkat lengan ke depan: sudut pinggul-bahu-siku. Taruh HP di samping pasien. */
class ShoulderFlexionExercise(
    id: String = "shoulder_flexion", name: String = "Angkat Lengan ke Depan",
    targetAngle: Float = 90f, restAngle: Float = 15f, targetReps: Int = 10,
) : RehabExercise(id, name, targetAngle, restAngle, targetReps) {
    override fun measureAngle(pose: PoseResult, side: Side): Float? =
        pose.angle(side.hip(), side.shoulder(), side.elbow())
}

/** Angkat lengan ke samping: sudut pinggul-bahu-siku, cocok untuk kamera depan. */
class LateralReachExercise(
    id: String = "lateral_reach", name: String = "Angkat Lengan ke Samping",
    targetAngle: Float = 80f, restAngle: Float = 15f, targetReps: Int = 10,
) : RehabExercise(id, name, targetAngle, restAngle, targetReps) {
    override fun measureAngle(pose: PoseResult, side: Side): Float? =
        pose.angle(side.hip(), side.shoulder(), side.elbow())
}
