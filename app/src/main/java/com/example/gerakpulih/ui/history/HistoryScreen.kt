package com.example.gerakpulih.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.gerakpulih.ui.theme.LimeMint
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DAYS = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

@Composable
fun HistoryScreen(
    onBack: () -> Unit,
    onSessionClick: (sessionId: Long) -> Unit,
    viewModel: HistoryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val fmt = remember { SimpleDateFormat("d MMM, HH.mm", Locale.forLanguageTag("id-ID")) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { ScreenTitle("Riwayat", onBack = onBack) }

        // Grafik batang: jumlah sesi per hari minggu ini.
        item {
            GreenCard {
                Text("Latihan minggu ini", style = MaterialTheme.typography.titleMedium)
                val max = (state.weekCounts.maxOrNull() ?: 0).coerceAtLeast(1)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    state.weekCounts.forEachIndexed { i, count ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.width(24.dp).height((80 * count / max).coerceAtLeast(6).dp)
                                    .background(if (count > 0) LimeMint else Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            )
                            Text(DAYS[i], style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Filter per latihan.
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(state.filterExerciseId == null, { viewModel.setFilter(null) }, label = { Text("Semua") })
                state.exercises.forEach { ex ->
                    FilterChip(state.filterExerciseId == ex.id, { viewModel.setFilter(ex.id) }, label = { Text(ex.name) })
                }
            }
        }

        if (state.sessions.isEmpty()) {
            item { Text("Belum ada sesi latihan.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        items(state.sessions, key = { it.id }) { s ->
            WhiteCard(Modifier.fillMaxWidth(), onClick = { onSessionClick(s.id) }) {
                Text(
                    state.exercises.find { it.id == s.exerciseId }?.name ?: s.exerciseId,
                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                )
                Text(
                    "${fmt.format(Date(s.startedAt))} · ${s.totalReps} rep · maks ${s.maxAngle.toInt()}° · ${formatTime(s.durationSec)}" +
                            (s.painScore?.let { " · nyeri $it/10" } ?: ""),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}