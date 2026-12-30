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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ai.configureAppCheck
import com.example.notifications.EXTRA_CONVERSATION_ID
import com.example.notifications.EXTRA_OPEN_ROUTE
import com.example.notifications.PiuNotificationHelper
import com.example.ui.PiuApuntsApp
import com.example.ui.PiuApuntsViewModel
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.theme.PiuApuntsTheme
import com.example.ui.theme.ThemeMode

class MainActivity : ComponentActivity() {
    private val viewModel: PiuApuntsViewModel by viewModels()
    private var pendingOpenRoute by mutableStateOf<String?>(null)
    private var pendingConversationId by mutableStateOf<String?>(null)
    private var pendingChallengeId by mutableStateOf<String?>(null)

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        val data = intent.data
        if (data != null) {
            val challengeFromScheme = if (data.scheme.equals("piuapunts", ignoreCase = true) &&
                data.host.equals("challenge", ignoreCase = true)
            ) {
                data.lastPathSegment?.takeIf { it.isNotBlank() } ?: data.getQueryParameter("id")
            } else {
                data.getQueryParameter("challenge")?.takeIf { it.isNotBlank() }
                    ?: data.pathSegments.let { segs ->
                        val idx = segs.indexOf("challenge")
                        if (idx >= 0 && idx + 1 < segs.size) segs[idx + 1] else null
                    }
            }
            if (!challengeFromScheme.isNullOrBlank()) {
                pendingOpenRoute = "challenge_link"
                pendingChallengeId = challengeFromScheme.trim()
                return
            }
        }
        val route = intent.getStringExtra(EXTRA_OPEN_ROUTE)
        if (!route.isNullOrBlank()) {
            pendingOpenRoute = route
            pendingConversationId = intent.getStringExtra(EXTRA_CONVERSATION_ID)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must configure Firebase App Check before setContent, ViewModel access, or Firebase.ai calls.
        configureAppCheck(this, intent)
        PiuNotificationHelper.ensureChannels(this)
        handleIncomingIntent(intent)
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
            val appLang = remember(settings.languageCode) { AppLanguage.fromCode(settings.languageCode) }
            val appStrings = remember(appLang) { stringsFor(appLang) }
            val layoutDir = if (appLang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            PiuApuntsTheme(
                themeMode = settings.themeMode,
                accentOption = settings.accentOption,
                textScale = settings.textScale,
                highContrast = settings.highContrast,
                reducedAnimations = settings.reducedAnimations,
                mascotFrame = settings.mascotFrame,
                selectedMascotId = settings.selectedMascotId,
                mascotBlendColorArgb = settings.mascotBlendColorArgb
            ) {
                CompositionLocalProvider(
                    LocalAppStrings provides appStrings,
                    LocalLayoutDirection provides layoutDir
                ) {
                    PiuApuntsApp(
                        vm = viewModel,
                        pendingOpenRoute = pendingOpenRoute,
                        pendingConversationId = pendingConversationId,
                        pendingChallengeId = pendingChallengeId,
                        onConsumeOpenRoute = {
                            pendingOpenRoute = null
                            pendingConversationId = null
                            pendingChallengeId = null
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }
}
