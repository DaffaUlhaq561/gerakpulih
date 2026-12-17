package com.example.gerakpulih.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gerakpulih.GerakPulihApp
import com.example.gerakpulih.di.AppContainer
import com.example.gerakpulih.ui.exercise.ExerciseSessionViewModel
import com.example.gerakpulih.ui.history.HistoryViewModel
import com.example.gerakpulih.ui.home.HomeViewModel
import com.example.gerakpulih.ui.onboarding.OnboardingViewModel
import com.example.gerakpulih.ui.result.SessionResultViewModel
import com.example.gerakpulih.ui.settings.SettingsViewModel

object AppViewModelProvider {
    val Factory: ViewModelProvider.Factory = viewModelFactory {
        initializer { OnboardingViewModel(container().userPreferencesRepository) }
        initializer { HomeViewModel(container().sessionRepository, container().userPreferencesRepository) }
        initializer {
            ExerciseSessionViewModel(
                createSavedStateHandle(), container().poseRepository,
                container().sessionRepository, container().userPreferencesRepository,
            )
        }
        initializer { SessionResultViewModel(createSavedStateHandle(), container().sessionRepository) }
        initializer { HistoryViewModel(container().sessionRepository) }
        initializer { SettingsViewModel(container().userPreferencesRepository) }
    }

    private fun CreationExtras.container(): AppContainer =
        (this[APPLICATION_KEY] as GerakPulihApp).container
}