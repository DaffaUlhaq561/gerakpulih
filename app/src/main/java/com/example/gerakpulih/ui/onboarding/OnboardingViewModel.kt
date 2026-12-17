package com.example.gerakpulih.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gerakpulih.data.repository.UserPreferencesRepository
import com.example.gerakpulih.domain.model.Side
import com.example.gerakpulih.domain.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val name: String = "",
    val side: Side = Side.RIGHT,
    val targetText: String = "20",
) {
    val isValid: Boolean get() = name.isNotBlank() && (targetText.toIntOrNull() ?: 0) > 0
}

class OnboardingViewModel(private val prefs: UserPreferencesRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun onNameChange(v: String) = _uiState.update { it.copy(name = v) }
    fun onSideChange(v: Side) = _uiState.update { it.copy(side = v) }
    fun onTargetChange(v: String) = _uiState.update { it.copy(targetText = v.filter(Char::isDigit)) }

    fun save(onDone: () -> Unit) {
        val s = _uiState.value
        if (!s.isValid) return
        viewModelScope.launch {
            prefs.saveProfile(
                UserProfile(
                    name = s.name.trim(),
                    affectedSide = s.side,
                    dailyTargetReps = s.targetText.toInt(),
                    onboardingDone = true,
                )
            )
            onDone()
        }
    }
}