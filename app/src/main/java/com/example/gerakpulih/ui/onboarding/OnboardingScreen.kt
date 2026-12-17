package com.example.gerakpulih.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.ui.AppViewModelProvider
import com.example.gerakpulih.ui.components.*
import com.example.gerakpulih.ui.theme.ForestGreen

@Composable
fun OnboardingScreen(
    onDone: () -> Unit,
    viewModel: OnboardingViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("GerakPulih", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = ForestGreen)
        Text("Isi profil pasien untuk mulai berlatih di rumah.", color = MaterialTheme.colorScheme.onSurfaceVariant)

        OutlinedTextField(
            value = state.name, onValueChange = viewModel::onNameChange,
            label = { Text("Nama pasien") }, singleLine = true,
            shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth(),
        )

        Text("Sisi lengan terdampak", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Side.entries.forEach { side ->
                ChoiceButton(side.label(), state.side == side, { viewModel.onSideChange(side) }, Modifier.weight(1f))
            }
        }

        OutlinedTextField(
            value = state.targetText, onValueChange = viewModel::onTargetChange,
            label = { Text("Target repetisi harian") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth(),
        )

        PillButton("Simpan & lanjut", onClick = { viewModel.save(onDone) }, enabled = state.isValid)
        Text("Alat bantu latihan, bukan pengganti terapis.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}