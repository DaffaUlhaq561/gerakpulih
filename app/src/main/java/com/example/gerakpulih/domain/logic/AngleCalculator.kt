package com.example.gerakpulih.domain.logic

import com.example.gerakpulih.domain.model.Keypoint
import kotlin.math.acos
import kotlin.math.sqrt

object AngleCalculator {
    /** Sudut (derajat) di titik [vertex] yang dibentuk garis vertex->a dan vertex->c. */
    fun angleAt(a: Keypoint, vertex: Keypoint, c: Keypoint): Float? =
        angleAt(a.x, a.y, vertex.x, vertex.y, c.x, c.y)

    fun angleAt(ax: Float, ay: Float, vx: Float, vy: Float, cx: Float, cy: Float): Float? {
        val v1x = ax - vx; val v1y = ay - vy
        val v2x = cx - vx; val v2y = cy - vy
        val len = sqrt(v1x * v1x + v1y * v1y) * sqrt(v2x * v2x + v2y * v2y)
        if (len < 1e-6f) return null
        val cos = ((v1x * v2x + v1y * v2y) / len).coerceIn(-1f, 1f)
        return Math.toDegrees(acos(cos).toDouble()).toFloat()
    }
}

/** Haluskan sudut supaya tidak bergetar (exponential moving average). */
class AngleSmoother(private val alpha: Float = 0.5f) {
    private var last: Float? = null
    fun smooth(angle: Float): Float {
        val prev = last
        val next = if (prev == null) angle else prev + alpha * (angle - prev)
        last = next
        return next
    }
    fun reset() { last = null }
}
