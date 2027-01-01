package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.FlashcardRepository
import com.example.data.SettingsRepository
import com.example.data.ThemeMode
import com.example.ui.FlipdeckApp
import com.example.ui.FlashcardViewModel
import com.example.ui.screens.FlipdeckSplashScreen
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.CuratedTheme
import com.example.ui.theme.FlipdeckTheme
import com.example.ui.theme.SurfaceStyle
import com.example.widgets.WidgetUpdater

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val isColdStart = savedInstanceState == null

        val database = AppDatabase.getInstance(applicationContext)
        val repository = FlashcardRepository(database)
        val settingsRepository = SettingsRepository(applicationContext)

        setContent {
            val viewModel: FlashcardViewModel = viewModel(
                factory = FlashcardViewModel.Factory(
                    repository = repository,
                    settingsRepository = settingsRepository,
                    onDataChanged = { WidgetUpdater.requestUpdate(applicationContext) }
                )
            )
            // Observe raw settings flow with null sentinel to avoid flashing onboarding before DataStore loads
            val loadedSettings by settingsRepository.settings.collectAsStateWithLifecycle(initialValue = null)
            val themeMode = loadedSettings?.themeMode ?: ThemeMode.SYSTEM
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            val accentColor = AccentColorOption.fromKey(loadedSettings?.accentColorKey)
            val surfaceStyle = SurfaceStyle.fromKey(loadedSettings?.surfaceStyleKey)
            val curatedTheme = if (loadedSettings?.advancedSettingsUnlocked == true) {
                CuratedTheme.fromKeyOrNull(loadedSettings?.curatedThemeKey)
            } else {
                null
            }
            var showSplash by remember { mutableStateOf(isColdStart) }

            FlipdeckTheme(
                darkTheme = darkTheme,
                accentColor = accentColor,
                surfaceStyle = surfaceStyle,
                curatedTheme = curatedTheme
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (loadedSettings != null) {
                        FlipdeckApp(
                            viewModel = viewModel,
                            onboardingCompleted = loadedSettings!!.onboardingCompleted
                        )
                    }

                    AnimatedVisibility(
                        visible = showSplash || loadedSettings == null,
                        exit = fadeOut(animationSpec = tween(durationMillis = 360))
                    ) {
                        FlipdeckSplashScreen(onFinished = { showSplash = false })
                    }
                }
            }
        }
    }
}
