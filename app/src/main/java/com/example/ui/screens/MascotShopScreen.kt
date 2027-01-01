package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MascotCatalog
import com.example.data.model.MascotSpec
import com.example.ui.components.MascotAvatar
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.AcUnit
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.Palette
import com.example.ui.theme.PiuTurquoise
import com.example.ui.theme.Stars

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MascotShopScreen(
    points: Int,
    streakDays: Int,
    streakShields: Int,
    selectedMascotId: String,
    unlockedMascotIds: Set<String>,
    blendColorArgb: Long,
    purchasedColorHexesCsv: String,
    selectedMascotFrame: MascotFrameOption,
    onSelectMascot: (String) -> Unit,
    onUnlockMascot: (MascotSpec) -> Unit,
    onSelectOrBuyColor: (Long) -> Unit,
    onSelectMascotFrame: (MascotFrameOption) -> Unit,
    onBuyStreakShield: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current
    val activeSpec = remember(selectedMascotId) { MascotCatalog.byIdOrNull(selectedMascotId) }
    val ownedColors = remember(purchasedColorHexesCsv) { MascotCatalog.parsePurchasedColors(purchasedColorHexesCsv) }
    var previewMood by remember { mutableStateOf(MascotMood.THINKING) }
    var unlockConfirm by remember { mutableStateOf<MascotSpec?>(null) }

    // Draft RGB picker for previewing and buying a custom color into your palette (100 pts)
    var rSlider by remember(blendColorArgb) { mutableFloatStateOf(((blendColorArgb shr 16) and 0xFF) / 255f) }
    var gSlider by remember(blendColorArgb) { mutableFloatStateOf(((blendColorArgb shr 8) and 0xFF) / 255f) }
    var bSlider by remember(blendColorArgb) { mutableFloatStateOf((blendColorArgb and 0xFF) / 255f) }

    val draftArgb = remember(rSlider, gSlider, bSlider) {
        val ri = (rSlider.coerceIn(0.2f, 1f) * 255f).toInt()
        val gi = (gSlider.coerceIn(0.2f, 1f) * 255f).toInt()
        val bi = (bSlider.coerceIn(0.2f, 1f) * 255f).toInt()
        0xFF000000L or (ri.toLong() shl 16) or (gi.toLong() shl 8) or bi.toLong()
    }
    val draftHex = remember(draftArgb) { MascotCatalog.argbToHex(draftArgb) }
    val isDraftOwned = draftHex in ownedColors

    if (unlockConfirm != null) {
        val target = unlockConfirm!!
        val canAfford = points >= target.costPoints
        AlertDialog(
            onDismissRequest = { unlockConfirm = null },
            icon = {
                PiuMascot(
                    mood = MascotMood.HAPPY,
                    size = 78.dp,
                    overrideMascotId = target.id,
                    overrideBlendColorArgb = blendColorArgb
                )
            },
            title = { Text("Desbloquejar ${target.name}?") },
            text = {
                Text(
                    if (canAfford) {
                        "${target.personality}\n\nCost: ${target.costPoints} punts · Et quedaran ${points - target.costPoints} punts."
                    } else {
                        "Necessites ${target.costPoints} punts per desbloquejar ${target.name}. Ara tens $points punts."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (canAfford) onUnlockMascot(target)
                        unlockConfirm = null
                    },
                    enabled = canAfford,
                    colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal)
                ) {
                    Text(if (canAfford) "Desbloquejar (${target.costPoints} pts)" else "Falten punts")
                }
            },
            dismissButton = {
                TextButton(onClick = { unlockConfirm = null }) { Text("Tancar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mascot_shop_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mascotes i paleta", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Tria mascota, compra colors (100 pts) i congeladors de ratxa",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(shape = RoundedCornerShape(50), color = extras.yellowSoft) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Stars, contentDescription = null, tint = extras.onYellowSoft, modifier = Modifier.size(16.dp))
                        Text("$points", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = extras.onYellowSoft)
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Preview Stage
            item {
                PiuCard(containerColor = extras.yellowSoft.copy(alpha = 0.85f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PiuMascot(
                            mood = previewMood,
                            size = 124.dp,
                            overrideMascotId = selectedMascotId,
                            overrideBlendColorArgb = draftArgb
                        )
                        Spacer(Modifier.height(10.dp))
                        if (activeSpec != null) {
                            Text(activeSpec.name, style = MaterialTheme.typography.titleLarge, color = extras.onYellowSoft)
                            Text(
                                "${activeSpec.specialty} · «${activeSpec.speechPrefix}»",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = extras.onYellowSoft.copy(alpha = 0.82f)
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                activeSpec.personality,
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onYellowSoft.copy(alpha = 0.9f),
                                textAlign = TextAlign.Center
                            )
                        } else {
                            Text("Sense mascota equipada", style = MaterialTheme.typography.titleLarge, color = extras.onYellowSoft)
                            Text(
                                "Avatar clàssic i resposta normal de l'IA amb tres punts.",
                                style = MaterialTheme.typography.bodySmall,
                                color = extras.onYellowSoft.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = previewMood == MascotMood.NEUTRAL,
                                onClick = { previewMood = MascotMood.NEUTRAL },
                                label = { Text("Normal") }
                            )
                            FilterChip(
                                selected = previewMood == MascotMood.THINKING,
                                onClick = { previewMood = MascotMood.THINKING },
                                label = { Text("Pensant IA") }
                            )
                            FilterChip(
                                selected = previewMood == MascotMood.CELEBRATING,
                                onClick = { previewMood = MascotMood.CELEBRATING },
                                label = { Text("Content") }
                            )
                        }
                    }
                }
            }

            // Personal Color Palette + Color Picker (100 pts per new color)
            item {
                PiuCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.Palette, contentDescription = null, tint = extras.iconAccent)
                            Column {
                                Text("La teva paleta de colors (image_blend)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Cada color nou que afegeixis costa ${MascotCatalog.COLOR_UNLOCK_COST} pts · Actiu: ${MascotCatalog.argbToHex(blendColorArgb)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onSelectOrBuyColor(MascotCatalog.DEFAULT_BLEND_ARGB) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restaurar original")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Colors desbloquejats (${ownedColors.size})", style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ownedColors) { hex ->
                            val argb = MascotCatalog.hexToArgb(hex)
                            val isSelected = MascotCatalog.argbToHex(blendColorArgb) == hex
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectOrBuyColor(argb) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(argb.toInt()))
                                        .border(
                                            width = if (isSelected) 3.dp else 1.5.dp,
                                            color = if (isSelected) PiuTurquoise else extras.cardBorder,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(if (hex == "#FFFFFF") "Original" else hex, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Text("Color picker per personalitzar", style = MaterialTheme.typography.labelMedium)
                    RgbBlendSlider("Vermell (R)", rSlider, Color(0xFFE53935)) { rSlider = it }
                    RgbBlendSlider("Verd (G)", gSlider, Color(0xFF43A047)) { gSlider = it }
                    RgbBlendSlider("Blau (B)", bSlider, Color(0xFF1E88E5)) { bSlider = it }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(draftArgb.toInt()))
                                .border(1.5.dp, extras.cardBorder, CircleShape)
                        )
                        Button(
                            onClick = { onSelectOrBuyColor(draftArgb) },
                            enabled = isDraftOwned || points >= MascotCatalog.COLOR_UNLOCK_COST,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.actionTeal,
                                contentColor = extras.onActionTeal
                            ),
                            modifier = Modifier.weight(1f).testTag("buy_or_apply_color_button")
                        ) {
                            Text(
                                if (isDraftOwned) "Aplicar color $draftHex"
                                else "Afegir $draftHex · ${MascotCatalog.COLOR_UNLOCK_COST} pts"
                            )
                        }
                    }
                }
            }

            // Ordered Mascot Collection (NO rarities)
            item {
                Text(
                    "Mascotes (${unlockedMascotIds.size}/${MascotCatalog.mascots.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Option to unequip all mascots
            item {
                val noneSelected = selectedMascotId.isBlank()
                PiuCard(
                    containerColor = if (noneSelected) extras.turquoiseSoft.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                    borderColor = if (noneSelected) PiuTurquoise else extras.cardBorder.copy(alpha = 0.65f),
                    onClick = { onSelectMascot("") }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MascotAvatar(mascotId = "", size = 56.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sense mascota (per defecte)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "Foto clàssica de perfil i 3 punts en pensar a l'IA.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (noneSelected) {
                            PiuStatusChip(label = "Activa", containerColor = extras.turquoiseSoft, contentColor = extras.onTurquoiseSoft)
                        } else {
                            OutlinedButton(onClick = { onSelectMascot("") }) { Text("Desequipar") }
                        }
                    }
                }
            }

            items(MascotCatalog.mascots, key = { it.id }) { spec ->
                val isUnlocked = spec.id in unlockedMascotIds
                val isSelected = spec.id == MascotCatalog.normalizeId(selectedMascotId)
                PiuCard(
                    containerColor = if (isSelected) extras.turquoiseSoft.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                    borderColor = if (isSelected) PiuTurquoise else extras.cardBorder.copy(alpha = 0.65f),
                    onClick = {
                        if (isUnlocked) onSelectMascot(spec.id) else unlockConfirm = spec
                    },
                    modifier = Modifier.testTag("mascot_card_${spec.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PiuMascot(
                            mood = if (isSelected) MascotMood.HAPPY else MascotMood.NEUTRAL,
                            size = 64.dp,
                            overrideMascotId = spec.id,
                            overrideBlendColorArgb = if (isUnlocked) blendColorArgb else MascotCatalog.DEFAULT_BLEND_ARGB
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(spec.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                if (isSelected) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = "Seleccionada", tint = PiuTurquoise, modifier = Modifier.size(16.dp))
                                }
                            }
                            Text(
                                "${spec.specialty} · «${spec.speechPrefix}»",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.iconAccent
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                spec.personality,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isSelected) {
                            PiuStatusChip(label = "Activa", containerColor = extras.turquoiseSoft, contentColor = extras.onTurquoiseSoft)
                        } else if (isUnlocked) {
                            OutlinedButton(onClick = { onSelectMascot(spec.id) }) {
                                Text("Equipa")
                            }
                        } else {
                            Button(
                                onClick = { unlockConfirm = spec },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (points >= spec.costPoints) extras.actionTeal else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (points >= spec.costPoints) extras.onActionTeal else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("${spec.costPoints} pts")
                            }
                        }
                    }
                }
            }

            // Frame background selector
            item {
                PiuCard {
                    Text("Fons del marc de perfil", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(MascotFrameOption.entries) { opt ->
                            val selected = opt == selectedMascotFrame
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSelectMascotFrame(opt) }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(opt.color)
                                        .border(if (selected) 3.dp else 1.dp, if (selected) PiuTurquoise else extras.cardBorder, CircleShape)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(opt.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // Streak Freezer (Congelador de ratxa - 200 pts)
            item {
                PiuCard(containerColor = extras.skySoft.copy(alpha = 0.7f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AcUnit, contentDescription = null, tint = extras.iconAccent, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Congelador de ratxa", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "Salva la teva ratxa de $streakDays dies si un dia falles. En tens $streakShields.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onBuyStreakShield,
                        enabled = points >= MascotCatalog.STREAK_SHIELD_COST && streakShields < 10,
                        colors = ButtonDefaults.buttonColors(containerColor = extras.actionTeal, contentColor = extras.onActionTeal),
                        modifier = Modifier.fillMaxWidth().testTag("buy_streak_shield_button")
                    ) {
                        Icon(Icons.Rounded.AcUnit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Comprar congelador · ${MascotCatalog.STREAK_SHIELD_COST} pts")
                    }
                }
            }

            item { Spacer(Modifier.height(18.dp)) }
        }
    }
}

@Composable
private fun RgbBlendSlider(
    label: String,
    value: Float,
    color: Color,
    onValueChange: (Float) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(74.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.2f..1f,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
            modifier = Modifier.weight(1f)
        )
        Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
    }
}
