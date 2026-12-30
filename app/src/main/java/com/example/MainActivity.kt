package com.example

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.notifications.EXTRA_OPEN_ROUTE
import com.example.notifications.PiuNotificationHelper
import com.example.ui.PiuApuntsApp
import com.example.ui.PiuApuntsViewModel
import com.example.ui.theme.PiuApuntsTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    private val viewModel: PiuApuntsViewModel by viewModels()
    private var pendingOpenRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check before setContent, ViewModel access, or Firebase.ai calls.
        configureAppCheck(this, intent)
        PiuNotificationHelper.ensureChannels(this)
        pendingOpenRoute = intent?.getStringExtra(EXTRA_OPEN_ROUTE)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val isDark = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            LaunchedEffect(isDark) {
                val style = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            PiuApuntsTheme(
                themeMode = settings.themeMode,
                accentOption = settings.accentOption,
                textScale = settings.textScale,
                highContrast = settings.highContrast,
                reducedAnimations = settings.reducedAnimations,
                mascotFrame = settings.mascotFrame
            ) {
                PiuApuntsApp(
                    vm = viewModel,
                    pendingOpenRoute = pendingOpenRoute,
                    onConsumeOpenRoute = { pendingOpenRoute = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val route = intent.getStringExtra(EXTRA_OPEN_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingOpenRoute = route
        }
    }
}
