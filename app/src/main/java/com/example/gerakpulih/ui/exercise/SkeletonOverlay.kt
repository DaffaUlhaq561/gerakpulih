package com.example.gerakpulih.ui.exercise

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gerakpulih.domain.model.BodyPart
import com.example.gerakpulih.domain.model.Keypoint
import com.example.gerakpulih.domain.model.PoseResult

private val BONES = listOf(
    BodyPart.LEFT_SHOULDER to BodyPart.RIGHT_SHOULDER,
    BodyPart.LEFT_SHOULDER to BodyPart.LEFT_ELBOW,
    BodyPart.LEFT_ELBOW to BodyPart.LEFT_WRIST,
    BodyPart.RIGHT_SHOULDER to BodyPart.RIGHT_ELBOW,
    BodyPart.RIGHT_ELBOW to BodyPart.RIGHT_WRIST,
    BodyPart.LEFT_SHOULDER to BodyPart.LEFT_HIP,
    BodyPart.RIGHT_SHOULDER to BodyPart.RIGHT_HIP,
    BodyPart.LEFT_HIP to BodyPart.RIGHT_HIP,
    BodyPart.LEFT_HIP to BodyPart.LEFT_KNEE,
    BodyPart.LEFT_KNEE to BodyPart.LEFT_ANKLE,
    BodyPart.RIGHT_HIP to BodyPart.RIGHT_KNEE,
    BodyPart.RIGHT_KNEE to BodyPart.RIGHT_ANKLE,
)

private val BoneColor = Color(0xFFD2F07A)
private val JointColor = Color.White

@Composable
fun SkeletonOverlay(pose: PoseResult?, mirror: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        if (pose == null || !pose.personFound || pose.imageWidth == 0 || pose.imageHeight == 0) return@Canvas

        val scale = minOf(size.width / pose.imageWidth, size.height / pose.imageHeight)
        val offsetX = (size.width - pose.imageWidth * scale) / 2f
        val offsetY = (size.height - pose.imageHeight * scale) / 2f

        fun toScreen(k: Keypoint): Offset {
            val x = if (mirror) pose.imageWidth - k.x else k.x
            return Offset(offsetX + x * scale, offsetY + k.y * scale)
        }

        BONES.forEach { (a, b) ->
            val pa = pose.point(a)
            val pb = pose.point(b)
            if (pa != null && pb != null) {
                drawLine(BoneColor, toScreen(pa), toScreen(pb), strokeWidth = 4.dp.toPx())
            }
        }
        pose.keypoints.values
            .filter { it.score >= PoseResult.MIN_SCORE }
            .forEach { drawCircle(JointColor, radius = 5.dp.toPx(), center = toScreen(it)) }
    }
}