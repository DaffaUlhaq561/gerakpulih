package com.example.gerakpulih.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gerakpulih.ui.AppViewModelProvider
import com.example.gerakpulih.ui.components.*
import com.example.gerakpulih.ui.theme.ForestGreen
import com.example.gerakpulih.ui.theme.LimeMint

@Composable
fun HomeScreen(
    onStartExercise: (exerciseId: String) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val progress = if (state.dailyTarget > 0) (state.todayReps.toFloat() / state.dailyTarget).coerceIn(0f, 1f) else 0f

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("GerakPulih", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = ForestGreen, modifier = Modifier.weight(1f))
                TextButton(onClick = onOpenHistory) { Text("Riwayat") }
                TextButton(onClick = onOpenSettings) { Text("Profil") }
            }
        }
        item {
            Text("Halo, ${state.patientName.ifBlank { "Pasien" }}!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }

        // Kartu hijau tua: target harian.
        item {
            GreenCard {
                Text("Target hari ini", style = MaterialTheme.typography.labelLarge, color = LimeMint)
                Text("${state.todayReps} / ${state.dailyTarget} repetisi", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp),
                    color = LimeMint,
                    trackColor = Color.White.copy(alpha = 0.2f),
                )
            }
        }

        item { Text("Pilih latihan", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        items(state.exercises, key = { it.id }) { ex ->
            WhiteCard(Modifier.fillMaxWidth(), onClick = { onStartExercise(ex.id) }) {
                Text(ex.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(ex.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "${state.affectedSide.label()} · target ${ex.targetAngle.toInt()}° · ${ex.targetReps} repetisi",
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary,
                )
            }
        }
    }
}