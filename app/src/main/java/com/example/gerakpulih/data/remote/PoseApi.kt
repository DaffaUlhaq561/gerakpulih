package com.example.gerakpulih.data.remote

import com.example.gerakpulih.BuildConfig
import com.example.gerakpulih.domain.model.BodyPart
import com.example.gerakpulih.domain.model.Keypoint
import com.example.gerakpulih.domain.model.PoseResult
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface PoseApi {
    @Multipart
    @POST("pose")
    suspend fun detect(@Part image: MultipartBody.Part): PoseResponse

    companion object {
        fun create(baseUrl: String = BuildConfig.POSE_BASE_URL): PoseApi =
            Retrofit.Builder()
                .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
                .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(PoseApi::class.java)
    }
}

@Serializable
data class KeypointDto(val name: String, val x: Float, val y: Float, val score: Float)

@Serializable
data class PoseResponse(val width: Int, val height: Int, val person: Boolean, val keypoints: List<KeypointDto>)

fun PoseResponse.toDomain() = PoseResult(
    imageWidth = width,
    imageHeight = height,
    personFound = person,
    keypoints = keypoints.mapNotNull { dto ->
        BodyPart.fromApiName(dto.name)?.let { part -> part to Keypoint(part, dto.x, dto.y, dto.score) }
    }.toMap(),
)