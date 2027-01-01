package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.MascotCatalog
import com.example.ui.theme.AccentOption
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.piuDataStore: DataStore<Preferences> by preferencesDataStore(name = "piuapunts_prefs")

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val accentOption: AccentOption = AccentOption.PIU_YELLOW,
    val mascotFrame: MascotFrameOption = MascotFrameOption.CREAM,
    val textScale: Float = 1f,
    val reducedAnimations: Boolean = false,
    val highContrast: Boolean = false,
    val notifyHomework: Boolean = true,
    val notifyExams: Boolean = true,
    val notifyDailyStudy: Boolean = true,
    val notifyAchievements: Boolean = true,
    val notifySocial: Boolean = true,
    val activeUserEmail: String? = null,
    val rememberMe: Boolean = true,
    val selectedPlanId: String = "closca",
    val aiUsageCountToday: Int = 0,
    val aiUsageDateKey: String = "",
    val showSponsorBanner: Boolean = true,
    val languageCode: String = "ca",
    val selectedMascotId: String = MascotCatalog.DEFAULT_MASCOT_ID,
    val unlockedMascotIdsCsv: String = "",
    val mascotBlendColorArgb: Long = 0xFFFFFFFFL,
    val purchasedColorHexesCsv: String = "#FFFFFF",
    val streakShields: Int = 0
)

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_option")
        val MASCOT_FRAME = stringPreferencesKey("mascot_frame")
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val REDUCED_ANIM = booleanPreferencesKey("reduced_animations")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val NOTIFY_HOMEWORK = booleanPreferencesKey("notify_homework")
        val NOTIFY_EXAMS = booleanPreferencesKey("notify_exams")
        val NOTIFY_DAILY = booleanPreferencesKey("notify_daily")
        val NOTIFY_ACHIEVE = booleanPreferencesKey("notify_achievements")
        val NOTIFY_SOCIAL = booleanPreferencesKey("notify_social")
        val ACTIVE_EMAIL = stringPreferencesKey("active_user_email")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val SELECTED_PLAN_ID = stringPreferencesKey("selected_plan_id")
        val AI_USAGE_COUNT = intPreferencesKey("ai_usage_count_today")
        val AI_USAGE_DATE = stringPreferencesKey("ai_usage_date_key")
        val SHOW_SPONSOR_BANNER = booleanPreferencesKey("show_sponsor_banner")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val SELECTED_MASCOT_ID = stringPreferencesKey("selected_mascot_id")
        val UNLOCKED_MASCOT_IDS = stringPreferencesKey("unlocked_mascot_ids_csv")
        val MASCOT_BLEND_COLOR = longPreferencesKey("mascot_blend_color_argb")
        val PURCHASED_COLOR_HEXES = stringPreferencesKey("purchased_color_hexes_csv")
        val STREAK_SHIELDS = intPreferencesKey("streak_shields")
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val settingsFlow: Flow<AppSettings> = context.piuDataStore.data.map { prefs ->
        val today = todayKey()
        val storedDate = prefs[Keys.AI_USAGE_DATE].orEmpty()
        AppSettings(
            themeMode = ThemeMode.entries.find { it.id == prefs[Keys.THEME_MODE] } ?: ThemeMode.LIGHT,
            accentOption = AccentOption.entries.find { it.id == prefs[Keys.ACCENT] } ?: AccentOption.PIU_YELLOW,
            mascotFrame = MascotFrameOption.entries.find { it.id == prefs[Keys.MASCOT_FRAME] } ?: MascotFrameOption.CREAM,
            textScale = prefs[Keys.TEXT_SCALE] ?: 1f,
            reducedAnimations = prefs[Keys.REDUCED_ANIM] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            notifyHomework = prefs[Keys.NOTIFY_HOMEWORK] ?: true,
            notifyExams = prefs[Keys.NOTIFY_EXAMS] ?: true,
            notifyDailyStudy = prefs[Keys.NOTIFY_DAILY] ?: true,
            notifyAchievements = prefs[Keys.NOTIFY_ACHIEVE] ?: true,
            notifySocial = prefs[Keys.NOTIFY_SOCIAL] ?: true,
            activeUserEmail = prefs[Keys.ACTIVE_EMAIL],
            rememberMe = prefs[Keys.REMEMBER_ME] ?: true,
            selectedPlanId = prefs[Keys.SELECTED_PLAN_ID] ?: "closca",
            aiUsageCountToday = if (storedDate == today) prefs[Keys.AI_USAGE_COUNT] ?: 0 else 0,
            aiUsageDateKey = today,
            showSponsorBanner = prefs[Keys.SHOW_SPONSOR_BANNER] ?: true,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "ca",
            selectedMascotId = MascotCatalog.normalizeId(prefs[Keys.SELECTED_MASCOT_ID]),
            unlockedMascotIdsCsv = prefs[Keys.UNLOCKED_MASCOT_IDS].orEmpty(),
            mascotBlendColorArgb = prefs[Keys.MASCOT_BLEND_COLOR] ?: 0xFFFFFFFFL,
            purchasedColorHexesCsv = prefs[Keys.PURCHASED_COLOR_HEXES] ?: "#FFFFFF",
            streakShields = prefs[Keys.STREAK_SHIELDS] ?: 0
        )
    }

    suspend fun updateTheme(mode: ThemeMode) {
        context.piuDataStore.edit { it[Keys.THEME_MODE] = mode.id }
    }

    suspend fun updateAccent(option: AccentOption) {
        context.piuDataStore.edit { it[Keys.ACCENT] = option.id }
    }

    suspend fun updateMascotFrame(option: MascotFrameOption) {
        context.piuDataStore.edit { it[Keys.MASCOT_FRAME] = option.id }
    }

    suspend fun updateTextScale(scale: Float) {
        context.piuDataStore.edit { it[Keys.TEXT_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun updateReducedAnimations(enabled: Boolean) {
        context.piuDataStore.edit { it[Keys.REDUCED_ANIM] = enabled }
    }

    suspend fun updateHighContrast(enabled: Boolean) {
        context.piuDataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun updateNotification(key: String, enabled: Boolean) {
        context.piuDataStore.edit {
            when (key) {
                "homework" -> it[Keys.NOTIFY_HOMEWORK] = enabled
                "exams" -> it[Keys.NOTIFY_EXAMS] = enabled
                "daily" -> it[Keys.NOTIFY_DAILY] = enabled
                "achievements" -> it[Keys.NOTIFY_ACHIEVE] = enabled
                "social" -> it[Keys.NOTIFY_SOCIAL] = enabled
            }
        }
    }

    suspend fun updateSelectedPlan(planId: String) {
        context.piuDataStore.edit { it[Keys.SELECTED_PLAN_ID] = planId }
    }

    suspend fun incrementAiUsageToday() {
        val today = todayKey()
        context.piuDataStore.edit { prefs ->
            val current = if (prefs[Keys.AI_USAGE_DATE] == today) prefs[Keys.AI_USAGE_COUNT] ?: 0 else 0
            prefs[Keys.AI_USAGE_DATE] = today
            prefs[Keys.AI_USAGE_COUNT] = current + 1
        }
    }

    suspend fun updateShowSponsorBanner(enabled: Boolean) {
        context.piuDataStore.edit { it[Keys.SHOW_SPONSOR_BANNER] = enabled }
    }

    suspend fun updateLanguage(languageCode: String) {
        context.piuDataStore.edit { it[Keys.LANGUAGE_CODE] = languageCode.lowercase() }
    }

    suspend fun updateSelectedMascot(mascotId: String) {
        context.piuDataStore.edit { it[Keys.SELECTED_MASCOT_ID] = MascotCatalog.normalizeId(mascotId) }
    }

    suspend fun addUnlockedMascot(mascotId: String) {
        val norm = MascotCatalog.normalizeId(mascotId)
        if (norm.isBlank()) return
        context.piuDataStore.edit { prefs ->
            val existing = MascotCatalog.parseUnlockedIds(prefs[Keys.UNLOCKED_MASCOT_IDS].orEmpty()).toMutableSet()
            existing.add(norm)
            prefs[Keys.UNLOCKED_MASCOT_IDS] = existing.joinToString(",")
        }
    }

    suspend fun addPurchasedColorHex(hex: String) {
        val normHex = MascotCatalog.normalizeHex(hex)
        context.piuDataStore.edit { prefs ->
            val list = MascotCatalog.parsePurchasedColors(prefs[Keys.PURCHASED_COLOR_HEXES] ?: "#FFFFFF").toMutableList()
            if (normHex !in list) list.add(normHex)
            prefs[Keys.PURCHASED_COLOR_HEXES] = list.joinToString(",")
        }
    }

    suspend fun updateMascotBlendColor(argb: Long) {
        context.piuDataStore.edit { it[Keys.MASCOT_BLEND_COLOR] = argb }
    }

    suspend fun updateStreakShields(count: Int) {
        context.piuDataStore.edit { it[Keys.STREAK_SHIELDS] = count.coerceIn(0, 99) }
    }

    suspend fun restoreFromCloudLook(
        equippedMascotId: String,
        unlockedMascotIdsCsv: String,
        mascotBlendHex: String,
        purchasedColorHexesCsv: String,
        streakFreezers: Int
    ) {
        context.piuDataStore.edit { prefs ->
            prefs[Keys.SELECTED_MASCOT_ID] = MascotCatalog.normalizeId(equippedMascotId)
            prefs[Keys.UNLOCKED_MASCOT_IDS] = unlockedMascotIdsCsv
            prefs[Keys.MASCOT_BLEND_COLOR] = MascotCatalog.hexToArgb(mascotBlendHex)
            prefs[Keys.PURCHASED_COLOR_HEXES] = if (purchasedColorHexesCsv.isBlank()) "#FFFFFF" else purchasedColorHexesCsv
            prefs[Keys.STREAK_SHIELDS] = streakFreezers.coerceIn(0, 99)
        }
    }

    suspend fun resetAccountCosmetics() {
        context.piuDataStore.edit { prefs ->
            prefs[Keys.SELECTED_MASCOT_ID] = MascotCatalog.DEFAULT_MASCOT_ID
            prefs[Keys.UNLOCKED_MASCOT_IDS] = ""
            prefs[Keys.MASCOT_BLEND_COLOR] = MascotCatalog.DEFAULT_BLEND_ARGB
            prefs[Keys.PURCHASED_COLOR_HEXES] = "#FFFFFF"
            prefs[Keys.STREAK_SHIELDS] = 0
        }
    }

    suspend fun setActiveSession(email: String?, remember: Boolean) {
        context.piuDataStore.edit {
            if (email != null && remember) {
                it[Keys.ACTIVE_EMAIL] = email.lowercase()
            } else {
                it.remove(Keys.ACTIVE_EMAIL)
            }
            it[Keys.REMEMBER_ME] = remember
        }
    }
}
