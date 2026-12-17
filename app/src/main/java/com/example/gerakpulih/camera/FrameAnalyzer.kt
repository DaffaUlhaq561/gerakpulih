package com.example.gerakpulih.camera

import android.os.SystemClock
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

class FrameAnalyzer(
    private val intervalMs: Long = 250,
    private val onJpeg: (ByteArray) -> Unit,
) : ImageAnalysis.Analyzer {

    private var lastSentAt = 0L

    override fun analyze(image: ImageProxy) {
        image.use {
            val now = SystemClock.elapsedRealtime()
            if (now - lastSentAt < intervalMs) return
            lastSentAt = now

            val jpeg = FrameEncoder.toJpeg(it)
            Log.d(TAG, "kirim frame ${jpeg.size / 1024} KB")
            onJpeg(jpeg)
        }
    }

    companion object {
        private const val TAG = "FrameAnalyzer"
    }
}