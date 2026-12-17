package com.example.gerakpulih

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gerakpulih.ui.exercise.ExerciseSessionScreen
import com.example.gerakpulih.ui.history.HistoryScreen
import com.example.gerakpulih.ui.home.HomeScreen
import com.example.gerakpulih.ui.onboarding.OnboardingScreen
import com.example.gerakpulih.ui.result.SessionResultScreen
import com.example.gerakpulih.ui.settings.SettingsScreen
import com.example.gerakpulih.ui.theme.GerakPulihTheme
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = (application as GerakPulihApp).container.userPreferencesRepository
        setContent {
            GerakPulihTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    // Sudah pernah isi profil? Langsung ke Beranda.
                    val start by produceState<String?>(initialValue = null) {
                        value = if (prefs.profile.first().onboardingDone) "home" else "onboarding"
                    }
                    start?.let { AppNavigation(startDestination = it) }
                }
            }
        }
    }
}

@Composable
private fun AppNavigation(startDestination: String) {
    val nav = rememberNavController()
    NavHost(nav, startDestination, Modifier.safeDrawingPadding()) {
        composable("onboarding") {
            OnboardingScreen(onDone = { nav.navigate("home") { popUpTo("onboarding") { inclusive = true } } })
        }
        composable("home") {
            HomeScreen(
                onStartExercise = { id -> nav.navigate("exercise/$id") },
                onOpenHistory = { nav.navigate("history") },
                onOpenSettings = { nav.navigate("settings") },
            )
        }
        // {exerciseId} dan {sessionId} otomatis masuk ke SavedStateHandle ViewModel.
        composable("exercise/{exerciseId}") {
            ExerciseSessionScreen(
                onBack = { nav.popBackStack() },
                onFinished = { id -> nav.navigate("result/$id") { popUpTo("home") } },
            )
        }
        composable("result/{sessionId}", arguments = listOf(navArgument("sessionId") { type = NavType.LongType })) {
            SessionResultScreen(onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
        }
        composable("history") {
            HistoryScreen(onBack = { nav.popBackStack() }, onSessionClick = { id -> nav.navigate("result/$id") })
        }
        composable("settings") { SettingsScreen(onBack = { nav.popBackStack() }) }
    }
}