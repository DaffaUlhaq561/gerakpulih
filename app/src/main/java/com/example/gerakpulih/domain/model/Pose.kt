package com.example.gerakpulih.domain.model

/** 17 titik tubuh COCO, sama dengan nama di jawaban server /pose. */
enum class BodyPart(val apiName: String) {
    NOSE("nose"), LEFT_EYE("left_eye"), RIGHT_EYE("right_eye"), LEFT_EAR("left_ear"), RIGHT_EAR("right_ear"),
    LEFT_SHOULDER("left_shoulder"), RIGHT_SHOULDER("right_shoulder"),
    LEFT_ELBOW("left_elbow"), RIGHT_ELBOW("right_elbow"),
    LEFT_WRIST("left_wrist"), RIGHT_WRIST("right_wrist"),
    LEFT_HIP("left_hip"), RIGHT_HIP("right_hip"),
    LEFT_KNEE("left_knee"), RIGHT_KNEE("right_knee"),
    LEFT_ANKLE("left_ankle"), RIGHT_ANKLE("right_ankle");

    companion object {
        private val byName = entries.associateBy { it.apiName }
        fun fromApiName(name: String): BodyPart? = byName[name]
    }
}

enum class Side { LEFT, RIGHT }

/** Satu titik tubuh dalam piksel gambar asli. score 0..1 = keyakinan model. */
data class Keypoint(val part: BodyPart, val x: Float, val y: Float, val score: Float)

/** Hasil deteksi pose satu frame (model domain, tidak tahu Retrofit/JSON). */
data class PoseResult(
    val imageWidth: Int,
    val imageHeight: Int,
    val personFound: Boolean,
    val keypoints: Map<BodyPart, Keypoint>,
    val latencyMs: Long = 0,
) {
    /** Titik yang cukup yakin, atau null bila tidak terlihat. */
    fun point(part: BodyPart, minScore: Float = MIN_SCORE): Keypoint? =
        keypoints[part]?.takeIf { it.score >= minScore }

    companion object {
        const val MIN_SCORE = 0.3f
        val EMPTY = PoseResult(0, 0, false, emptyMap())
    }
}
