package com.example.gerakpulih.ui.exercise

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gerakpulih.BuildConfig
import com.example.gerakpulih.domain.logic.Feedback
import com.example.gerakpulih.ui.AppViewModelProvider
import com.example.gerakpulih.ui.components.*
import com.example.gerakpulih.ui.theme.ForestGreen
import com.example.gerakpulih.ui.theme.LimeMint
import com.example.gerakpulih.ui.theme.Mint

@Composable
fun ExerciseSessionScreen(
    onBack: () -> Unit,
    onFinished: (sessionId: Long) -> Unit,
    viewModel: ExerciseSessionViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var useFront by rememberSaveable { mutableStateOf(true) }

    // Setelah sesi tersimpan, pindah ke layar Hasil.
    LaunchedEffect(Unit) { viewModel.savedSessionId.collect { onFinished(it) } }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ScreenTitle("Sesi latihan", onBack = onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "${state.exerciseName} · ${state.side.label()}",
                style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f),
            )
            Text(
                formatTime(state.elapsedSec), fontFamily = FontFamily.Monospace, color = ForestGreen,
                modifier = Modifier.background(Mint, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
        if (BuildConfig.USE_FAKE_POSE) {
            Text("Mode demo: kerangka palsu", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }

        // Kamera + kerangka (komponen role kamera) di kotak hijau tua, rasio 3:4.
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
            CameraPermissionGate {
                Box(
                    Modifier.aspectRatio(3f / 4f, matchHeightConstraintsFirst = true)
                        .clip(MaterialTheme.shapes.large)
                        .background(ForestGreen),
                ) {
                    CameraPreview(useFrontCamera = useFront, onFrame = viewModel::onFrame, modifier = Modifier.fillMaxSize())
                    SkeletonOverlay(pose = state.pose, mirror = useFront, modifier = Modifier.fillMaxSize())
                }
            }
        }
        TextButton(onClick = { useFront = !useFront }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(if (useFront) "Ganti ke kamera belakang" else "Ganti ke kamera depan")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Stat("${state.repCount}/${state.targetReps}", "Repetisi", Modifier.weight(1f))
            Stat(state.currentAngle?.let { "${it.toInt()}°" } ?: "–", "Sudut · target ${state.targetAngle.toInt()}°", Modifier.weight(1f))
        }

        // Umpan balik: lime kalau gerakan bagus, mint untuk arahan lain.
        Text(
            state.feedback.message,
            style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ForestGreen,
            modifier = Modifier.fillMaxWidth()
                .background(if (state.feedback == Feedback.GOOD_LOWER) LimeMint else Mint, MaterialTheme.shapes.medium)
                .padding(16.dp),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ChoiceButton(
                text = if (state.isPaused) "Lanjut" else "Jeda",
                selected = false,
                onClick = { viewModel.onEvent(if (state.isPaused) ExerciseEvent.Resume else ExerciseEvent.Pause) },
                modifier = Modifier.weight(1f).height(56.dp),
            )
            PillButton("Selesai", onClick = { viewModel.onEvent(ExerciseEvent.Finish) }, modifier = Modifier.weight(1f))
        }
    }
}