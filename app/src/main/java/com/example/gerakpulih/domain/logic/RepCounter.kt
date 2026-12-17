package com.example.gerakpulih.domain.logic

import com.example.gerakpulih.domain.model.RepResult

/**
 * Hitung repetisi dua fase. Sudut naik melewati upThreshold (fase NAIK),
 * lalu turun melewati downThreshold = 1 rep. Jarak dua ambang mencegah getaran ikut terhitung.
 */
class RepCounter(
    private val upThreshold: Float,
    private val downThreshold: Float,
    private val minRepDurationMs: Long = 600,
) {
    init { require(upThreshold > downThreshold) { "upThreshold harus lebih besar dari downThreshold" } }

    enum class Phase { TURUN, NAIK }

    private var phase = Phase.TURUN
    private var count = 0
    private var repStartMs = 0L
    private var peak = 0f

    val currentPhase: Phase get() = phase
    val repCount: Int get() = count

    /** Kirim sudut terbaru. Mengembalikan RepResult bila satu repetisi baru selesai. */
    fun update(angle: Float, timestampMs: Long): RepResult? {
        when (phase) {
            Phase.TURUN -> if (angle >= upThreshold) {
                phase = Phase.NAIK
                if (repStartMs == 0L) repStartMs = timestampMs
                peak = angle
            } else if (angle <= downThreshold) {
                repStartMs = timestampMs
            }
            Phase.NAIK -> {
                if (angle > peak) peak = angle
                if (angle <= downThreshold) {
                    phase = Phase.TURUN
                    val duration = timestampMs - repStartMs
                    repStartMs = timestampMs
                    if (duration >= minRepDurationMs) {
                        count++
                        return RepResult(repIndex = count, peakAngle = peak, durationMs = duration)
                    }
                }
            }
        }
        return null
    }

    fun reset() { phase = Phase.TURUN; count = 0; repStartMs = 0L; peak = 0f }
}
