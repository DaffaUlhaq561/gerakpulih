package com.example.gerakpulih.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import java.io.ByteArrayOutputStream

object FrameEncoder {
    const val MAX_SIDE = 480
    const val JPEG_QUALITY = 70

    fun toJpeg(image: ImageProxy): ByteArray {
        val src = image.toBitmap()
        val rotation = image.imageInfo.rotationDegrees
        val scale = minOf(1f, MAX_SIDE.toFloat() / maxOf(src.width, src.height))

        val matrix = Matrix().apply {
            postRotate(rotation.toFloat())
            postScale(scale, scale)
        }
        val upright = Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)

        val out = ByteArrayOutputStream()
        upright.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)

        if (upright !== src) upright.recycle()
        src.recycle()
        return out.toByteArray()
    }
}