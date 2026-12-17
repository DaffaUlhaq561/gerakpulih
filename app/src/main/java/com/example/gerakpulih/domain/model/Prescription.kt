package com.example.gerakpulih.domain.model

import com.example.gerakpulih.domain.exercise.Exercise

/** PRESCRIPTION di ERD: resep latihan dari terapis (tinggal di server, diambil lewat API). */
data class Prescription(
    val prescriptionId: Long,
    val patientId: Long,
    val therapistId: Long,
    val exerciseId: String,
    val targetAngle: Float,
    val targetReps: Int,
    val timesPerDay: Int,
    val startDate: Long,
    val endDate: Long? = null,
    val active: Boolean = true,
) {
    /** Resep berlaku bila aktif dan [now] ada di antara startDate dan endDate. */
    fun isValidAt(now: Long): Boolean =
        active && now >= startDate && (endDate == null || now <= endDate)
}

/** Target dari resep terapis menggantikan target bawaan latihan, kalau resepnya berlaku. */
fun Exercise.withPrescription(prescription: Prescription?, now: Long): Exercise =
    prescription
        ?.takeIf { it.exerciseId == id && it.isValidAt(now) }
        ?.let { copy(targetAngle = it.targetAngle, targetReps = it.targetReps) }
        ?: this
