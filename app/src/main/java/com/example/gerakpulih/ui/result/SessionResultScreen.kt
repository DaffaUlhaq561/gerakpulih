package com.example.gerakpulih.ui.result

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
fun SessionResultScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: SessionResultViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val s = state.session
    if (s == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenTitle("Hasil sesi", onBack = onBack)
        GreenCard {
            Text("Latihan selesai!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("${state.exerciseName} · ${s.side.label()}", color = LimeMint)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Stat("${s.totalReps}/${state.targetReps}", "Repetisi", Modifier.weight(1f))
            Stat("${s.maxAngle.toInt()}°", "Sudut maks", Modifier.weight(1f))
            Stat(formatTime(s.durationSec), "Durasi", Modifier.weight(1f))
        }

        WhiteCard(Modifier.fillMaxWidth()) {
            Text("Bagaimana rasa nyerinya?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("0 = tidak nyeri, 10 = sangat nyeri", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp))
            // Bulatan 0..10, yang dipilih berwarna hijau tua.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                for (n in 0..10) {
                    val selected = n == state.painScore
                    Box(
                        Modifier.size(28.dp).clip(CircleShape)
                            .background(if (selected) ForestGreen else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { viewModel.selectPain(n) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$n", style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else ForestGreen)
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))
        PillButton("Simpan sesi", onClick = { viewModel.save(onSaved) })
    }
}