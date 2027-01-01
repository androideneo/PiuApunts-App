package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import com.example.ui.theme.School
import com.example.ui.theme.Visibility
import com.example.ui.theme.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.EducationCatalog
import com.example.ui.RegistrationDraft
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuBrandIcon
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuProgressBar
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.LanguagePickerDialog
import com.example.ui.i18n.LanguageQuickChip
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuTurquoise

@Composable
fun LoginScreen(
    authError: String?,
    isGoogleLoading: Boolean,
    isEmailLoading: Boolean = false,
    firstPasswordEmail: String?,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onGoogleSignIn: () -> Unit,
    onLogin: (String, String, Boolean) -> Unit,
    onSendPasswordReset: (String) -> Unit = {},
    onSetFirstPassword: (String, String, Boolean) -> Unit,
    onDismissFirstPassword: () -> Unit,
    onClearError: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val extras = LocalPiuExtras.current
    val strings = LocalAppStrings.current

    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguage = currentLanguage,
            onSelect = onSelectLanguage,
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (firstPasswordEmail != null) {
        FirstTimePasswordDialog(
            email = firstPasswordEmail,
            error = authError,
            onConfirm = { newPwd -> onSetFirstPassword(firstPasswordEmail, newPwd, rememberMe) },
            onDismiss = onDismissFirstPassword
        )
    }

    if (showForgotDialog) {
        var resetEmail by remember(email) { mutableStateOf(email) }
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            icon = { Icon(Icons.Rounded.Info, contentDescription = null) },
            title = { Text("Recuperar contrasenya") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "T'enviarem un enllaç de Firebase al teu correu per restablir la contrasenya de PiuApunts (no canvia la contrasenya de Google)."
                    )
                    OutlinedTextField(
                        value = resetEmail,
                        onValueChange = { resetEmail = it },
                        label = { Text(strings.emailLabel) },
                        placeholder = { Text("el-teu@correu.cat") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSendPasswordReset(resetEmail)
                        showForgotDialog = false
                    },
                    enabled = resetEmail.contains("@")
                ) {
                    Text("Envia l'enllaç")
                }
            },
            dismissButton = {
                TextButton(onClick = { showForgotDialog = false }) { Text("Cancel·la") }
            }
        )
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWide = maxWidth >= 700.dp

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LanguageQuickChip(
                        currentLanguage = currentLanguage,
                        onClick = { showLanguageDialog = true }
                    )
                    Spacer(Modifier.height(14.dp))
                    LoginBrandHeader(centered = true)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    LoginFormCard(
                        email = email,
                        password = password,
                        rememberMe = rememberMe,
                        passwordVisible = passwordVisible,
                        isGoogleLoading = isGoogleLoading,
                        isEmailLoading = isEmailLoading,
                        authError = authError,
                        onGoogleSignIn = onGoogleSignIn,
                        onEmailChange = { email = it; onClearError() },
                        onPasswordChange = { password = it; onClearError() },
                        onRememberChange = { rememberMe = it },
                        onTogglePassword = { passwordVisible = !passwordVisible },
                        onForgotClick = { showForgotDialog = true },
                        onLoginClick = { onLogin(email, password, rememberMe) },
                        onRegisterClick = onNavigateToRegister,
                        modifier = Modifier.widthIn(max = 460.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    LanguageQuickChip(
                        currentLanguage = currentLanguage,
                        onClick = { showLanguageDialog = true }
                    )
                }
                Spacer(Modifier.height(8.dp))
                LoginBrandHeader(centered = true)
                Spacer(Modifier.height(22.dp))
                LoginFormCard(
                    email = email,
                    password = password,
                    rememberMe = rememberMe,
                    passwordVisible = passwordVisible,
                    isGoogleLoading = isGoogleLoading,
                    isEmailLoading = isEmailLoading,
                    authError = authError,
                    onGoogleSignIn = onGoogleSignIn,
                    onEmailChange = { email = it; onClearError() },
                    onPasswordChange = { password = it; onClearError() },
                    onRememberChange = { rememberMe = it },
                    onTogglePassword = { passwordVisible = !passwordVisible },
                    onForgotClick = { showForgotDialog = true },
                    onLoginClick = { onLogin(email, password, rememberMe) },
                    onRegisterClick = onNavigateToRegister,
                    modifier = Modifier.widthIn(max = 480.dp)
                )
                Spacer(Modifier.height(18.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extras.skySoft
                ) {
                    Text(
                        text = "Pots iniciar sessió al núvol amb Google o amb el correu i la contrasenya de PiuApunts que creïs a «Registra't» (sincronitzat amb la web). No escriguis mai la contrasenya real de Google aquí.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.onSkySoft,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun LoginBrandHeader(centered: Boolean) {
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    Column(horizontalAlignment = alignment) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PiuBrandIcon(size = 44.dp)
            Text(
                text = "PiuApunts",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
        Spacer(Modifier.height(18.dp))
        PiuMascot(mood = MascotMood.HAPPY, size = 112.dp, overrideMascotId = "piusavi")
        Spacer(Modifier.height(18.dp))
        val strings = LocalAppStrings.current
        Text(
            text = strings.loginHeroHeadline,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = strings.loginHeroSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = if (centered) TextAlign.Center else TextAlign.Start,
            modifier = Modifier.widthIn(max = 380.dp)
        )
    }
}

@Composable
private fun LoginFormCard(
    email: String,
    password: String,
    rememberMe: Boolean,
    passwordVisible: Boolean,
    isGoogleLoading: Boolean,
    isEmailLoading: Boolean,
    authError: String?,
    onGoogleSignIn: () -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onRememberChange: (Boolean) -> Unit,
    onTogglePassword: () -> Unit,
    onForgotClick: () -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalPiuExtras.current
    val strings = LocalAppStrings.current
    PiuCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = strings.welcomeTitle,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = strings.welcomeSubtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(14.dp))

        Button(
            onClick = onGoogleSignIn,
            enabled = !isGoogleLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = extras.actionTeal,
                contentColor = extras.onActionTeal
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("google_sign_in_button")
        ) {
            if (isGoogleLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = extras.onActionTeal
                )
                Spacer(Modifier.width(8.dp))
                Text(strings.connectingGoogle)
            } else {
                Icon(
                    imageVector = Icons.Rounded.AccountCircle,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(strings.continueWithGoogle, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.googleSignInHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
            Text(strings.orLocalLogin, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = strings.localNoGooglePwdHint,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text(strings.emailLabel) },
            placeholder = { Text("el-teu@correu.cat") },
            leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_email_input")
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text(strings.passwordLabel) },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = if (passwordVisible) "Amaga la contrasenya" else "Mostra la contrasenya"
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("login_password_input")
        )
        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onRememberChange(!rememberMe) }
                    .padding(end = 8.dp)
            ) {
                Checkbox(checked = rememberMe, onCheckedChange = onRememberChange)
                Text(strings.rememberMe, style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onForgotClick) {
                Text(
                    strings.forgotPassword,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!authError.isNullOrBlank()) {
            val isGoogleAddress = email.trim().lowercase().let {
                it.endsWith("@gmail.com") || it.endsWith("@googlemail.com")
            }
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = authError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    if (isGoogleAddress && !isGoogleLoading) {
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onGoogleSignIn,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.actionTeal,
                                contentColor = extras.onActionTeal
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("error_google_sign_in_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountCircle,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(strings.continueWithGoogle, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = onLoginClick,
            enabled = !isEmailLoading && !isGoogleLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("login_button"),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (isEmailLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(Modifier.width(8.dp))
                Text("Verificant...", style = MaterialTheme.typography.labelLarge)
            } else {
                Text(strings.signInButton, style = MaterialTheme.typography.labelLarge)
            }
        }

        Spacer(Modifier.height(10.dp))
        TextButton(
            onClick = onRegisterClick,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("go_register_button")
        ) {
            Text(
                strings.createAccountCta,
                style = MaterialTheme.typography.labelLarge,
                color = PiuTurquoise
            )
        }
    }
}

@Composable
private fun FirstTimePasswordDialog(
    email: String,
    error: String?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var pwd by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var localErr by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Activa el teu compte") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Hem trobat el perfil preconfigurat per a $email. Per seguretat, tria la teva contrasenya personal (no es desa en text pla).",
                    style = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = pwd,
                    onValueChange = { pwd = it; localErr = null },
                    label = { Text("Nova contrasenya") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it; localErr = null },
                    label = { Text("Confirma la contrasenya") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                val shownError = localErr ?: error
                if (!shownError.isNullOrBlank()) {
                    Text(shownError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (pwd != confirm) {
                    localErr = "Les contrasenyes no coincideixen."
                } else {
                    onConfirm(pwd)
                }
            }) {
                Text("Desar i entrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel·lar") }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RegisterScreen(
    draft: RegistrationDraft,
    authError: String?,
    isLoading: Boolean = false,
    onUpdateDraft: ((RegistrationDraft) -> RegistrationDraft) -> Unit,
    onValidateStep: (Int) -> Boolean,
    onSendVerificationCode: () -> Unit = {},
    onCompleteRegistration: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val totalSteps = 6
    val stepTitles = listOf(
        "Dades personals",
        "Informació educativa",
        "Ubicació",
        "Assignatures",
        "Temps d'estudi i ratxa",
        "Confirmació de correu"
    )

    BackHandler {
        if (draft.step > 0) {
            onUpdateDraft { it.copy(step = it.step - 1) }
        } else {
            onBackToLogin()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (draft.step > 0) onUpdateDraft { it.copy(step = it.step - 1) } else onBackToLogin()
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                }
                Spacer(Modifier.width(4.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Crea el teu compte", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Pas ${draft.step + 1} de $totalSteps · ${stepTitles[draft.step]}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PiuMascot(mood = MascotMood.NEUTRAL, size = 48.dp, overrideMascotId = "piusavi")
            }
            Spacer(Modifier.height(10.dp))
            PiuProgressBar(progress = (draft.step + 1).toFloat() / totalSteps.toFloat(), color = PiuTurquoise)
            Spacer(Modifier.height(18.dp))

            PiuCard(modifier = Modifier.fillMaxWidth()) {
                AnimatedContent(targetState = draft.step, label = "regStep") { step ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        when (step) {
                            0 -> {
                                OutlinedTextField(
                                    value = draft.firstName,
                                    onValueChange = { v -> onUpdateDraft { it.copy(firstName = v) } },
                                    label = { Text("Nom") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.lastName,
                                    onValueChange = { v -> onUpdateDraft { it.copy(lastName = v) } },
                                    label = { Text("Cognoms") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.email,
                                    onValueChange = { v -> onUpdateDraft { it.copy(email = v) } },
                                    label = { Text("Correu electrònic") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.birthDate,
                                    onValueChange = { v -> onUpdateDraft { it.copy(birthDate = v) } },
                                    label = { Text("Data de naixement (opcional)") },
                                    placeholder = { Text("DD/MM/AAAA") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.password,
                                    onValueChange = { v -> onUpdateDraft { it.copy(password = v) } },
                                    label = { Text("Contrasenya") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.confirmPassword,
                                    onValueChange = { v -> onUpdateDraft { it.copy(confirmPassword = v) } },
                                    label = { Text("Repeteix la contrasenya") },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    "Només es recull la informació necessària per personalitzar l'experiència educativa.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            1 -> {
                                PiuDropdown(
                                    label = "Etapa educativa",
                                    selected = draft.stage,
                                    options = EducationCatalog.stages,
                                    onSelected = { v -> onUpdateDraft { it.copy(stage = v) } }
                                )
                                PiuDropdown(
                                    label = "Curs actual",
                                    selected = draft.level,
                                    options = EducationCatalog.levels,
                                    onSelected = { v -> onUpdateDraft { it.copy(level = v) } }
                                )
                                PiuDropdown(
                                    label = "Centre educatiu",
                                    selected = draft.school,
                                    options = EducationCatalog.schools,
                                    onSelected = { v -> onUpdateDraft { it.copy(school = v) } }
                                )
                                OutlinedTextField(
                                    value = draft.customSchool,
                                    onValueChange = { v -> onUpdateDraft { it.copy(customSchool = v) } },
                                    label = { Text("O escriu el teu centre manualment") },
                                    leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = draft.schoolLocation,
                                    onValueChange = { v -> onUpdateDraft { it.copy(schoolLocation = v) } },
                                    label = { Text(LocalAppStrings.current.schoolLocationLabel) },
                                    placeholder = { Text(LocalAppStrings.current.schoolLocationPlaceholder) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reg_school_location_input")
                                )
                                PiuDropdown(
                                    label = "Tipus de centre",
                                    selected = draft.schoolType,
                                    options = EducationCatalog.schoolTypes,
                                    onSelected = { v -> onUpdateDraft { it.copy(schoolType = v) } }
                                )
                            }
                            2 -> {
                                PiuDropdown(
                                    label = "Comunitat autònoma",
                                    selected = draft.community,
                                    options = EducationCatalog.autonomousCommunities,
                                    onSelected = { v -> onUpdateDraft { it.copy(community = v) } }
                                )
                                PiuDropdown(
                                    label = "Província",
                                    selected = draft.province,
                                    options = EducationCatalog.provinces,
                                    onSelected = { v ->
                                        val comarques = EducationCatalog.comarquesByProvince[v].orEmpty()
                                        val firstComarca = comarques.firstOrNull() ?: ""
                                        val firstMuni = EducationCatalog.municipalitiesFor(firstComarca).firstOrNull() ?: ""
                                        onUpdateDraft {
                                            it.copy(province = v, comarca = firstComarca, municipality = firstMuni)
                                        }
                                    }
                                )
                                val comarcaOptions = EducationCatalog.comarquesByProvince[draft.province].orEmpty()
                                PiuDropdown(
                                    label = "Comarca",
                                    selected = draft.comarca,
                                    options = comarcaOptions,
                                    onSelected = { v ->
                                        val firstMuni = EducationCatalog.municipalitiesFor(v).firstOrNull() ?: ""
                                        onUpdateDraft { it.copy(comarca = v, municipality = firstMuni) }
                                    }
                                )
                                val muniOptions = EducationCatalog.municipalitiesFor(draft.comarca)
                                PiuDropdown(
                                    label = "Municipi",
                                    selected = draft.municipality,
                                    options = muniOptions,
                                    onSelected = { v -> onUpdateDraft { it.copy(municipality = v) } }
                                )
                            }
                            3 -> {
                                Text(
                                    "Selecciona les assignatures que curses enguany. Podràs canviar-les quan vulguis.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    EducationCatalog.allSubjectNames.forEach { subjectName ->
                                        val selected = subjectName in draft.selectedSubjects
                                        FilterChip(
                                            selected = selected,
                                            onClick = {
                                                onUpdateDraft {
                                                    val next = if (selected) it.selectedSubjects - subjectName else it.selectedSubjects + subjectName
                                                    it.copy(selectedSubjects = next)
                                                }
                                            },
                                            label = { Text(subjectName) },
                                            leadingIcon = if (selected) {
                                                { Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                            } else null
                                        )
                                    }
                                }
                            }
                            4 -> {
                                Text(
                                    "Quants minuts al dia vols estudiar per mantenir la teva ratxa?",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    "Començaràs amb 0 punts i 0 dies de ratxa. Cada dia que completis una sessió d'estudi sumaràs ratxa i encendràs el foc al calendari.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(10, 15, 20, 30, 45, 60).forEach { mins ->
                                        FilterChip(
                                            selected = draft.dailyStudyMinutes == mins,
                                            onClick = { onUpdateDraft { it.copy(dailyStudyMinutes = mins) } },
                                            label = { Text("$mins min") }
                                        )
                                    }
                                }
                                OutlinedTextField(
                                    value = draft.dailyStudyMinutes.toString(),
                                    onValueChange = { txt ->
                                        val parsed = txt.filter { it.isDigit() }.toIntOrNull()
                                        if (parsed != null) {
                                            onUpdateDraft { it.copy(dailyStudyMinutes = parsed.coerceIn(5, 240)) }
                                        }
                                    },
                                    label = { Text("Minuts diaris personalitzats (mínim 5)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("reg_daily_minutes_input")
                                )
                            }
                            5 -> {
                                Text("Revisa les teves dades i confirma el correu:", style = MaterialTheme.typography.titleSmall)
                                SummaryLine("Nom complet", "${draft.firstName} ${draft.lastName}")
                                SummaryLine("Correu", draft.email)
                                SummaryLine("Estudis", "${draft.level} (${draft.stage})")
                                SummaryLine("Centre", draft.customSchool.ifBlank { draft.school })
                                if (draft.schoolLocation.isNotBlank()) {
                                    SummaryLine(LocalAppStrings.current.schoolLocationLabel, draft.schoolLocation)
                                }
                                SummaryLine("Assignatures", "${draft.selectedSubjects.size} seleccionades")
                                SummaryLine("Objectiu diari", "${draft.dailyStudyMinutes} min/dia")

                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = LocalPiuExtras.current.skySoft.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "Verificació de correu PiuApunts",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = LocalPiuExtras.current.onSkySoft
                                        )
                                        OutlinedButton(
                                            onClick = onSendVerificationCode,
                                            enabled = !isLoading,
                                            modifier = Modifier.fillMaxWidth().testTag("reg_send_code_button")
                                        ) {
                                            Text(
                                                if (draft.verificationCodeSent) "Reenviar confirmació a ${draft.email}"
                                                else "Enviar correu de confirmació"
                                            )
                                        }
                                        if (draft.verificationCodeSent) {
                                            Text(
                                                draft.verificationInfoMessage,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LocalPiuExtras.current.onSkySoft
                                            )
                                            if (!draft.usingFirebaseLinkVerification) {
                                                OutlinedTextField(
                                                    value = draft.enteredVerificationCode,
                                                    onValueChange = { c ->
                                                        onUpdateDraft { it.copy(enteredVerificationCode = c.filter { ch -> ch.isDigit() }.take(6)) }
                                                    },
                                                    label = { Text("Codi de 6 dígits") },
                                                    placeholder = { Text("123456") },
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                    singleLine = true,
                                                    modifier = Modifier.fillMaxWidth().testTag("reg_verification_code_input")
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (!authError.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            authError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (draft.step > 0) {
                        OutlinedButton(
                            onClick = { onUpdateDraft { it.copy(step = it.step - 1) } },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Anterior")
                        }
                    }
                    Button(
                        onClick = {
                            if (draft.step < totalSteps - 1) {
                                if (onValidateStep(draft.step)) {
                                    onUpdateDraft { it.copy(step = it.step + 1) }
                                }
                            } else {
                                onCompleteRegistration()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(),
                        enabled = !isLoading,
                        modifier = Modifier
                            .weight(1.2f)
                            .height(48.dp)
                            .testTag(if (draft.step < totalSteps - 1) "reg_next_button" else "reg_create_button")
                    ) {
                        if (isLoading && draft.step == totalSteps - 1) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Creant compte...")
                        } else {
                            Text(if (draft.step < totalSteps - 1) "Següent" else "Crear el meu compte")
                            if (draft.step < totalSteps - 1) {
                                Spacer(Modifier.width(6.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LocalPiuExtras.current.cardBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(12.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PiuDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                    onClick = {
                        onSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CloudOnboardingDialog(
    initialEmail: String,
    initialDisplayName: String,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    isSaving: Boolean,
    error: String?,
    onComplete: (
        firstName: String,
        lastName: String,
        level: String,
        school: String,
        schoolLocation: String,
        municipality: String,
        comarca: String,
        subjects: Set<String>,
        dailyStudyMinutes: Int
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val parts = remember(initialDisplayName) {
        initialDisplayName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    }
    var firstName by remember { mutableStateOf(parts.firstOrNull() ?: "") }
    var lastName by remember { mutableStateOf(parts.drop(1).joinToString(" ")) }
    var level by remember { mutableStateOf("4t d'ESO") }
    var school by remember { mutableStateOf("Institut Salvador Vilaseca (Reus)") }
    var schoolLocation by remember { mutableStateOf("") }
    var comarca by remember { mutableStateOf("Baix Camp") }
    var municipality by remember { mutableStateOf("Reus") }
    var dailyStudyMinutes by remember { mutableStateOf(15) }
    var selectedSubjects by remember {
        mutableStateOf(EducationCatalog.subjects.filter { !it.isOptative }.map { it.name }.toSet())
    }
    var showLangPicker by remember { mutableStateOf(false) }

    if (showLangPicker) {
        LanguagePickerDialog(
            currentLanguage = currentLanguage,
            onSelect = onSelectLanguage,
            onDismiss = { showLangPicker = false }
        )
    }

    AlertDialog(
        onDismissRequest = {},
        icon = { PiuMascot(mood = MascotMood.HAPPY, size = 56.dp, overrideMascotId = "piusavi") },
        title = { Text(strings.completeProfileTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LanguageQuickChip(
                    currentLanguage = currentLanguage,
                    onClick = { showLangPicker = true }
                )
                Text(
                    "Sessió iniciada com a $initialEmail.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it },
                    label = { Text(strings.firstNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_first_name")
                )
                OutlinedTextField(
                    value = lastName,
                    onValueChange = { lastName = it },
                    label = { Text(strings.lastNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PiuDropdown(strings.courseLabel, level, EducationCatalog.levels, { level = it })
                OutlinedTextField(
                    value = school,
                    onValueChange = { school = it },
                    label = { Text(strings.schoolLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = schoolLocation,
                    onValueChange = { schoolLocation = it },
                    label = { Text(strings.schoolLocationLabel) },
                    placeholder = { Text(strings.schoolLocationPlaceholder) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("onboarding_school_location")
                )
                PiuDropdown(
                    strings.comarcaLabel,
                    comarca,
                    EducationCatalog.comarquesByProvince["Tarragona"].orEmpty().ifEmpty { listOf("Baix Camp") },
                    { c ->
                        comarca = c
                        municipality = EducationCatalog.municipalitiesFor(c).firstOrNull() ?: municipality
                    }
                )
                PiuDropdown(strings.municipalityLabel, municipality, EducationCatalog.municipalitiesFor(comarca), { municipality = it })
                Text("Objectiu diari d'estudi (minuts)", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(10, 15, 20, 30, 45, 60).forEach { mins ->
                        FilterChip(
                            selected = dailyStudyMinutes == mins,
                            onClick = { dailyStudyMinutes = mins },
                            label = { Text("$mins min") }
                        )
                    }
                }
                Text(strings.subjectsLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    EducationCatalog.allSubjectNames.forEach { subj ->
                        val active = subj in selectedSubjects
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedSubjects = if (active) selectedSubjects - subj else selectedSubjects + subj
                            },
                            label = { Text(subj) }
                        )
                    }
                }
                if (!error.isNullOrBlank()) {
                    Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onComplete(
                        firstName.ifBlank { "Estudiant" },
                        lastName,
                        level,
                        school.ifBlank { "Institut Salvador Vilaseca (Reus)" },
                        schoolLocation.trim(),
                        municipality,
                        comarca,
                        selectedSubjects.ifEmpty { EducationCatalog.subjects.filter { !it.isOptative }.map { it.name }.toSet() },
                        dailyStudyMinutes
                    )
                },
                enabled = !isSaving && firstName.isNotBlank(),
                modifier = Modifier.testTag("onboarding_save_button")
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(6.dp))
                }
                Text(strings.startButton)
            }
        }
    )
}

