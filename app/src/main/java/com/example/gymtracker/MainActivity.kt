package com.example.gymtracker

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.gymtracker.data.ThemePreferences
import com.example.gymtracker.ui.theme.GymTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themePreferences = ThemePreferences(applicationContext)

        setContent {
            // Load the saved choice. If there is none yet, follow the phone's setting.
            val systemIsDark = isSystemInDarkTheme()
            var isDarkMode by remember {
                mutableStateOf(themePreferences.isDarkMode(default = systemIsDark))
            }

            // Make the status bar icons (clock, battery) follow the app's
            // dark mode switch instead of the phone's setting.
            DisposableEffect(isDarkMode) {
                val barStyle = SystemBarStyle.auto(
                    lightScrim = Color.TRANSPARENT,
                    darkScrim = Color.TRANSPARENT,
                    detectDarkMode = { isDarkMode }
                )
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                onDispose { }
            }

            GymTrackerTheme(darkTheme = isDarkMode) {
                AppShell(
                    isDarkMode = isDarkMode,
                    onDarkModeChange = { newValue ->
                        isDarkMode = newValue
                        themePreferences.setDarkMode(newValue)
                    }
                )
            }
        }
    }
}
