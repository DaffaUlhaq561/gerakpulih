package com.example.gerakpulih.ui.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.ui.AppViewModelProvider
import com.example.gerakpulih.ui.components.*

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val p by viewModel.profile.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenTitle("Profil", onBack = onBack)
        GreenCard {
            Text(p.name.ifBlank { "Pasien" }, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Profil pasien")
        }

        Text("Sisi tubuh terdampak", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Side.entries.forEach { side ->
                ChoiceButton(side.label(), p.affectedSide == side, { viewModel.setSide(side) }, Modifier.weight(1f))
            }
        }

        Text("Target harian", style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ChoiceButton("−5", false, { viewModel.setDailyTarget((p.dailyTargetReps - 5).coerceAtLeast(5)) })
            Text(
                "${p.dailyTargetReps} repetisi",
                style = MaterialTheme.typography.headlineSmall, fontFamily = FontFamily.Monospace,
                modifier = Modifier.weight(1f),
            )
            ChoiceButton("+5", false, { viewModel.setDailyTarget(p.dailyTargetReps + 5) })
        }
    }
}