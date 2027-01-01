package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import com.example.ui.theme.AccountTree
import com.example.ui.theme.Logout
import com.example.ui.theme.CalendarMonth
import com.example.ui.theme.Campaign
import com.example.ui.theme.ChevronRight
import com.example.ui.theme.Description
import androidx.compose.material.icons.rounded.Edit
import com.example.ui.theme.EmojiEvents
import com.example.ui.theme.Forum
import com.example.ui.theme.Groups
import androidx.compose.material.icons.rounded.Info
import com.example.ui.theme.Language
import androidx.compose.material.icons.rounded.Lock
import com.example.ui.theme.Palette
import com.example.ui.theme.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import com.example.ui.theme.Timer
import com.example.ui.theme.Visibility
import com.example.ui.theme.VisibilityOff
import com.example.ui.theme.WorkspacePremium
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppSettings
import com.example.data.db.UserProfileEntity
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.data.model.ProjectInfo
import com.example.ui.components.MascotAvatar
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuStatusChip
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguagePickerDialog
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.AccentOption
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.PiuTurquoise
import com.example.ui.theme.ThemeMode

@Composable
fun ProfileScreen(
    user: UserProfileEntity,
    notesCount: Int,
    completedQuizzesCount: Int,
    currentPlanName: String,
    showSponsorBanner: Boolean,
    equippedMascotId: String = "",
    mascotBlendColorArgb: Long = MascotCatalog.DEFAULT_BLEND_ARGB,
    onOpenSettings: () -> Unit,
    onOpenNotes: () -> Unit,
    onOpenStudyTools: () -> Unit = {},
    onOpenCalendar: () -> Unit,
    onOpenCommunication: () -> Unit,
    onOpenChallenges: () -> Unit,
    onOpenMascotShop: () -> Unit,
    onOpenSocial: () -> Unit,
    onOpenFriendChallenge: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenSponsors: () -> Unit,
    onOpenAbout: () -> Unit,
    onLogout: () -> Unit
) {
    val extras = LocalPiuExtras.current
    val strings = LocalAppStrings.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.9f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(modifier = Modifier.clickable(onClick = onOpenMascotShop).testTag("profile_mascot_avatar")) {
                        MascotAvatar(
                            mascotId = equippedMascotId,
                            blendColorArgb = mascotBlendColorArgb,
                            size = 80.dp
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.titleLarge, color = extras.onYellowSoft)
                        Text(user.email, style = MaterialTheme.typography.bodySmall, color = extras.onYellowSoft.copy(alpha = 0.85f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.height(4.dp))
                        Text("${user.level} · ${user.school}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = extras.onYellowSoft)
                        Text(
                            if (user.schoolLocation.isNotBlank()) "${user.schoolLocation} · ${user.dailyStudyMinutes} min/dia"
                            else "${user.municipality}, ${user.comarca} · ${user.dailyStudyMinutes} min/dia",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.onYellowSoft.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(6.dp))
                        PiuStatusChip(
                            label = "Pla $currentPlanName (demo)",
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable(onClick = onOpenPlans)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    MiniStat("Punts", "${user.points}", extras.onYellowSoft)
                    MiniStat("Ratxa", "${user.streakDays} d", extras.onYellowSoft)
                    MiniStat("Apunts", "$notesCount", extras.onYellowSoft)
                    MiniStat("Tests", "$completedQuizzesCount", extras.onYellowSoft)
                }
            }
        }

        item {
            Text(strings.quickSpacesTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            PiuCard {
                ProfileRow(strings.myNotesRow, "Puja i organitza documents", Icons.Rounded.Description, onOpenNotes)
                ProfileRow("Flashcards, esquemes i mapes", "Editor visual d'estudi i generació amb IA", Icons.Rounded.AccountTree, onOpenStudyTools, testTag = "open_study_tools_row")
                ProfileRow(strings.myCalendarRow, "Exàmens, entregues i sessions", Icons.Rounded.CalendarMonth, onOpenCalendar)
                ProfileRow(strings.teacherCommRow, "Consultes per assignatura", Icons.Rounded.Forum, onOpenCommunication)
                ProfileRow(strings.socialRow, "Xat per correu (estil WhatsApp), rànquing i duels", Icons.Rounded.Groups, onOpenSocial, testTag = "open_social_row")
                ProfileRow("Mascotes i colors", "Desbloqueja PiuSavi, Borradog, Waka Paint, PlumaGrafica i GATIA", Icons.Rounded.Palette, onOpenMascotShop, testTag = "open_mascot_shop_row")
                ProfileRow(strings.challengesRow, "Reptes oberts i congeladors de ratxa", Icons.Rounded.EmojiEvents, onOpenChallenges)
                ProfileRow("Duet local (demo)", "Reptes ràpids sense connexió", Icons.Rounded.Forum, onOpenFriendChallenge, testTag = "open_friend_challenge_row")
            }
        }

        item {
            Text(strings.planAndProjectTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            PiuCard {
                ProfileRow(strings.plansRow, "Closca, Pollet, Gall, Familiar i Centres (demo)", Icons.Rounded.WorkspacePremium, onOpenPlans, testTag = "open_plans_row")
                ProfileRow(strings.sponsorsRow, "Marques fictícies de demostració", Icons.Rounded.Campaign, onOpenSponsors, testTag = "open_sponsors_row")
            }
        }

        item {
            Text(strings.accountTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            PiuCard {
                ProfileRow(strings.settingsTitle, "Idioma, mode fosc, accessibilitat i centre", Icons.Rounded.Settings, onOpenSettings, testTag = "open_settings_row")
                ProfileRow(strings.aboutRow, "Equip, ODS 4/8/9/11 i projecte inJUè", Icons.Rounded.Info, onOpenAbout, testTag = "open_about_row")
            }
        }

        if (showSponsorBanner) {
            item {
                DiscreetSponsorCard(onOpenAllSponsors = onOpenSponsors)
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("logout_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.logoutButton)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MiniStat(label: String, value: String, textColor: Color = MaterialTheme.colorScheme.onSurface) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = textColor)
        Text(label, style = MaterialTheme.typography.labelSmall, color = textColor.copy(alpha = 0.8f))
    }
}

@Composable
private fun ProfileRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .let { if (testTag != null) it.testTag(testTag) else it }
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = LocalPiuExtras.current.iconAccent)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    user: UserProfileEntity,
    settings: AppSettings,
    onBack: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onAccentChange: (AccentOption) -> Unit,
    onMascotFrameChange: (MascotFrameOption) -> Unit,
    onTextScaleChange: (Float) -> Unit,
    onReducedAnimChange: (Boolean) -> Unit,
    onHighContrastChange: (Boolean) -> Unit,
    onNotificationChange: (String, Boolean) -> Unit,
    onShowSponsorBannerChange: (Boolean) -> Unit,
    onOpenPlans: () -> Unit,
    onOpenSponsors: () -> Unit,
    hasNotificationPermission: Boolean,
    onRequestNotificationPermission: () -> Unit,
    onTestStreakNotification: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onUpdateDailyStudyMinutes: (Int) -> Unit = {},
    onUpdateProfile: (String, String, String, String, String, String, String, Set<String>) -> Unit,
    onChangePassword: (String, String, (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val currentLanguage = AppLanguage.fromCode(settings.languageCode)
    var showEditProfile by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = currentLanguage,
            onSelect = onLanguageChange,
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showEditProfile) {
        EditProfileDialog(
            user = user,
            onDismiss = { showEditProfile = false },
            onSave = { fn, ln, lv, sch, loc, muni, com, subjs ->
                onUpdateProfile(fn, ln, lv, sch, loc, muni, com, subjs)
                showEditProfile = false
            }
        )
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onConfirm = onChangePassword
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = { Icon(Icons.Rounded.PrivacyTip, contentDescription = null) },
            title = { Text("Privacitat i protecció de dades") },
            text = {
                Text("PiuApunts està dissenyat per a estudiants. Quan inicies sessió amb Google, el teu progrés, companys, reptes, historial d'Estudi IA i missatges de xat se sincronitzen de manera segura al núvol amb regles d'accés estrictes (només tu i els teus contactes hi accediu). El correu electrònic mai es mostra públicament a altres usuaris. Els anuncis i plans inclosos són demostracions fictícies sense pagaments reals.")
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("D'acord") } }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                Text(strings.settingsTitle, style = MaterialTheme.typography.titleLarge)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language selector (9 languages incl. Arabic RTL)
            item {
                PiuCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = LocalPiuExtras.current.iconAccent)
                        Text(strings.languageSectionTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        strings.languageSectionSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    ProfileRow(
                        title = currentLanguage.nativeName,
                        subtitle = if (currentLanguage.isRtl) strings.rtlBadge else "CA · ES · GL · EU · VAL · AR · EN · PT · FR · IT · DE · ZH · AR",
                        icon = Icons.Rounded.Language,
                        onClick = { showLanguageDialog = true },
                        testTag = "settings_language_row"
                    )
                }
            }

            // Appearance
            item {
                PiuCard {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, tint = LocalPiuExtras.current.iconAccent)
                        Text(strings.appearanceTitle, style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                label = { Text(mode.label) },
                                modifier = Modifier.testTag("theme_${mode.id}")
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Color d'èmfasi", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AccentOption.entries.forEach { opt ->
                            val selected = settings.accentOption == opt
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(opt.lightPrimary)
                                    .border(if (selected) 3.dp else 1.dp, if (selected) MaterialTheme.colorScheme.onSurface else LocalPiuExtras.current.cardBorder, CircleShape)
                                    .clickable { onAccentChange(opt) }
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Fons de la mascota", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        MascotFrameOption.entries.forEach { opt ->
                            val selected = settings.mascotFrame == opt
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(opt.color)
                                    .border(if (selected) 3.dp else 1.dp, if (selected) LocalPiuExtras.current.actionTeal else LocalPiuExtras.current.cardBorder, CircleShape)
                                    .clickable { onMascotFrameChange(opt) }
                            )
                        }
                    }
                }
            }

            // Personalization & Daily Study Goal
            item {
                PiuCard {
                    Text("Personalització acadèmica", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    ProfileRow(
                        title = "Editar perfil i centre",
                        subtitle = "${user.level} · ${user.school}",
                        icon = Icons.Rounded.Edit,
                        onClick = { showEditProfile = true }
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = LocalPiuExtras.current.iconAccent)
                        Text("Objectiu diari per activar ratxa (${user.dailyStudyMinutes} min)", style = MaterialTheme.typography.titleSmall)
                    }
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(10, 15, 25, 45, 60).forEach { mins ->
                            FilterChip(
                                selected = user.dailyStudyMinutes == mins,
                                onClick = { onUpdateDailyStudyMinutes(mins) },
                                label = { Text("$mins min") }
                            )
                        }
                    }
                }
            }

            // Notifications
            item {
                PiuCard {
                    Text("Notificacions", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    ToggleRow("Recordatoris de deures", settings.notifyHomework) { onNotificationChange("homework", it) }
                    ToggleRow("Avisos de pròxims exàmens", settings.notifyExams) { onNotificationChange("exams", it) }
                    ToggleRow("Recordatori d'estudi diari (ratxa)", settings.notifyDailyStudy) { onNotificationChange("daily", it) }
                    ToggleRow("Invitacions a reptes i companys", settings.notifySocial) { onNotificationChange("social", it) }
                    ToggleRow("Notificacions d'assoliments", settings.notifyAchievements) { onNotificationChange("achievements", it) }
                    ToggleRow("Mostrar patrocinadors ficticis (demo)", settings.showSponsorBanner, onShowSponsorBannerChange)
                    Spacer(Modifier.height(8.dp))
                    if (!hasNotificationPermission) {
                        Button(
                            onClick = onRequestNotificationPermission,
                            modifier = Modifier.fillMaxWidth().testTag("request_notifications_button")
                        ) {
                            Text("Permetre notificacions al dispositiu")
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    OutlinedButton(
                        onClick = onTestStreakNotification,
                        modifier = Modifier.fillMaxWidth().testTag("test_streak_notification_button")
                    ) {
                        Text("Provar recordatori de ratxa ara")
                    }
                }
            }

            // Plans & Sponsors shortcuts
            item {
                PiuCard {
                    Text("Plans i patrocinadors (demo)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    ProfileRow(
                        title = "Plans i subscripcions",
                        subtitle = "Compara Closca, Pollet, Gall, Familiar i Centres",
                        icon = Icons.Rounded.WorkspacePremium,
                        onClick = onOpenPlans
                    )
                    ProfileRow(
                        title = "Patrocinadors",
                        subtitle = "Marques fictícies i missatges de mostra",
                        icon = Icons.Rounded.Campaign,
                        onClick = onOpenSponsors
                    )
                }
            }

            // Accessibility
            item {
                PiuCard {
                    Text("Accessibilitat", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    var sliderPos by remember(settings.textScale) { mutableFloatStateOf(settings.textScale) }
                    Text("Mida del text: ${(sliderPos * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = sliderPos,
                        onValueChange = { sliderPos = it },
                        onValueChangeFinished = { onTextScaleChange(sliderPos) },
                        valueRange = 0.85f..1.2f,
                        steps = 6
                    )
                    ToggleRow("Animacions reduïdes", settings.reducedAnimations, onReducedAnimChange)
                    ToggleRow("Contrast visual elevat", settings.highContrast, onHighContrastChange)
                }
            }

            // Account
            item {
                PiuCard {
                    Text("Compte", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    ProfileRow(
                        title = "Canviar contrasenya de PiuApunts",
                        subtitle = "Actualitza o crea la teva contrasenya (núvol i dispositiu)",
                        icon = Icons.Rounded.Lock,
                        onClick = { showPasswordDialog = true }
                    )
                    ProfileRow(
                        title = "Informació de privacitat",
                        subtitle = "Protecció de dades de menors",
                        icon = Icons.Rounded.PrivacyTip,
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }

            item {
                OutlinedButton(
                    onClick = onLogout,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Tancar la sessió")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    user: UserProfileEntity,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, Set<String>) -> Unit
) {
    val strings = LocalAppStrings.current
    var firstName by remember { mutableStateOf(user.firstName) }
    var lastName by remember { mutableStateOf(user.lastName) }
    var level by remember { mutableStateOf(user.level) }
    var school by remember { mutableStateOf(user.school) }
    var schoolLocation by remember { mutableStateOf(user.schoolLocation) }
    var comarca by remember { mutableStateOf(user.comarca) }
    var municipality by remember { mutableStateOf(user.municipality) }
    var selectedSubjs by remember { mutableStateOf(user.selectedSubjects.toSet()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar perfil") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = firstName, onValueChange = { firstName = it }, label = { Text(strings.firstNameLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lastName, onValueChange = { lastName = it }, label = { Text(strings.lastNameLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                PiuDropdown(strings.courseLabel, level, EducationCatalog.levels, { level = it })
                OutlinedTextField(value = school, onValueChange = { school = it }, label = { Text(strings.schoolLabel) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = schoolLocation,
                    onValueChange = { schoolLocation = it },
                    label = { Text(strings.schoolLocationLabel) },
                    placeholder = { Text(strings.schoolLocationPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PiuDropdown(strings.comarcaLabel, comarca, EducationCatalog.comarquesByProvince[user.province].orEmpty().ifEmpty { listOf("Baix Camp") }, { c ->
                    comarca = c
                    municipality = EducationCatalog.municipalitiesFor(c).firstOrNull() ?: municipality
                })
                PiuDropdown(strings.municipalityLabel, municipality, EducationCatalog.municipalitiesFor(comarca), { municipality = it })
                Text(strings.subjectsLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EducationCatalog.allSubjectNames.forEach { s ->
                        val active = s in selectedSubjs
                        FilterChip(
                            selected = active,
                            onClick = { selectedSubjs = if (active) selectedSubjs - s else selectedSubjs + s },
                            label = { Text(s) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(firstName, lastName, level, school, schoolLocation, municipality, comarca, selectedSubjs) }) { Text(strings.saveLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancelLabel) } }
    )
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, (Boolean, String) -> Unit) -> Unit
) {
    val fbUser = remember { Firebase.auth.currentUser }
    val hasCloudPassword = remember(fbUser) {
        fbUser == null || fbUser.providerData.any { it.providerId == "password" }
    }
    var current by remember { mutableStateOf("") }
    var next by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showPasswords by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                if (hasCloudPassword) "Canviar contrasenya de PiuApunts"
                else "Crear contrasenya de PiuApunts"
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (hasCloudPassword) {
                        "Aquesta contrasenya s'actualitza a Firebase i al dispositiu (no modifica la contrasenya de Google)."
                    } else {
                        "Has entrat amb Google. Pots afegir una contrasenya pròpia de PiuApunts per entrar també amb correu i contrasenya (no canvia la de Google)."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val visual = if (showPasswords) {
                    androidx.compose.ui.text.input.VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                }
                if (hasCloudPassword) {
                    OutlinedTextField(
                        value = current,
                        onValueChange = { current = it; feedback = null },
                        label = { Text("Contrasenya actual") },
                        visualTransformation = visual,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("change_pwd_current_input")
                    )
                }
                OutlinedTextField(
                    value = next,
                    onValueChange = { next = it; feedback = null },
                    label = { Text("Nova contrasenya (mín. 6)") },
                    visualTransformation = visual,
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showPasswords = !showPasswords }) {
                            Icon(
                                imageVector = if (showPasswords) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = if (showPasswords) "Amaga" else "Mostra"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth().testTag("change_pwd_new_input")
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it; feedback = null },
                    label = { Text("Repeteix la nova contrasenya") },
                    visualTransformation = visual,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("change_pwd_confirm_input")
                )
                if (!feedback.isNullOrBlank()) {
                    Text(
                        feedback!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    when {
                        hasCloudPassword && current.isBlank() ->
                            feedback = "Introdueix la contrasenya actual."
                        next.length < 6 ->
                            feedback = "La nova contrasenya ha de tenir almenys 6 caràcters."
                        next != confirm ->
                            feedback = "Les contrasenyes no coincideixen."
                        else -> {
                            isSaving = true
                            feedback = null
                            onConfirm(current, next) { ok, msg ->
                                isSaving = false
                                if (ok) onDismiss() else feedback = msg
                            }
                        }
                    }
                },
                modifier = Modifier.testTag("change_pwd_submit_button")
            ) {
                Text(if (isSaving) "Guardant..." else "Actualitzar")
            }
        },
        dismissButton = {
            TextButton(enabled = !isSaving, onClick = onDismiss) {
                Text("Cancel·lar")
            }
        }
    )
}

@Composable
fun AboutProjectScreen(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar") }
                Text("Sobre PiuApunts", style = MaterialTheme.typography.titleLarge)
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PiuCard(containerColor = LocalPiuExtras.current.yellowSoft) {
                    Text("Estudia, avança i guanya en un piu!", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "«Menys estudi d'última hora, més aprenentatge cada dia.» Projecte empresarial educatiu creat per 4 estudiants de l'Institut Salvador Vilaseca de Reus per als Premis inJUè Emprèn.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            item {
                PiuCard {
                    Text("L'equip fundador", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    ProjectInfo.team.forEach { member ->
                        Text("• ${member.name} — ${member.role}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                PiuCard {
                    Text("Esbós original de la mascota", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Image(
                        painter = painterResource(id = R.drawable.mascot_sketch_pollibro),
                        contentDescription = "Esbós original de la mascota Pollibro fet per l'equip",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.height(6.dp))
                    Text("Font: esbossos originals aportats per l'equip de PiuApunts.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                PiuCard {
                    Text("ODS del projecte (Premis inJUè ESO)", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    ProjectInfo.sdgs.forEach { sdg -> Text("• $sdg", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            item {
                PiuCard {
                    Text("Col·laboradors potencials", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    PiuStatusChip(label = "Propostes no confirmades")
                    Spacer(Modifier.height(6.dp))
                    ProjectInfo.prospectivePartners.forEach { p -> Text("• $p", style = MaterialTheme.typography.bodyMedium) }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
