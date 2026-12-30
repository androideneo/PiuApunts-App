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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stars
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
import com.example.ui.components.MascotMood
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuMascot
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.MascotFrameOption
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuTurquoise

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MascotShopScreen(
    points: Int,
    streakDays: Int,
    streakShields: Int,
    selectedMascotId: String,
    unlockedMascotIds: Set<String>,
    blendColorArgb: Long,
    selectedMascotFrame: MascotFrameOption,
    onSelectMascot: (String) -> Unit,
    onUnlockMascot: (MascotSpec) -> Unit,
    onChangeBlendColor: (Long) -> Unit,
    onSelectMascotFrame: (MascotFrameOption) -> Unit,
    onBuyStreakShield: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current
    val activeSpec = remember(selectedMascotId) { MascotCatalog.byId(selectedMascotId) }
    var previewMood by remember { mutableStateOf(MascotMood.THINKING) }
    var unlockConfirm by remember { mutableStateOf<MascotSpec?>(null) }

    var rSlider by remember(blendColorArgb) { mutableFloatStateOf(((blendColorArgb shr 16) and 0xFF) / 255f) }
    var gSlider by remember(blendColorArgb) { mutableFloatStateOf(((blendColorArgb shr 8) and 0xFF) / 255f) }
    var bSlider by remember(blendColorArgb) { mutableFloatStateOf((blendColorArgb and 0xFF) / 255f) }

    fun pushRgb(r: Float, g: Float, b: Float) {
        val ri = (r.coerceIn(0.25f, 1f) * 255f).toInt()
        val gi = (g.coerceIn(0.25f, 1f) * 255f).toInt()
        val bi = (b.coerceIn(0.25f, 1f) * 255f).toInt()
        val argb = 0xFF000000L or (ri.toLong() shl 16) or (gi.toLong() shl 8) or bi.toLong()
        onChangeBlendColor(argb)
    }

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
                        "Necessites ${target.costPoints} punts per desbloquejar ${target.name}. Ara tens $points punts — fes tests o reptes per guanyar-ne!"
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
                    Text("Mascotes i colors", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Tria companya i aplica filtre de color tipus image_blend",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extras.yellowSoft
                ) {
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
                            size = 128.dp,
                            overrideMascotId = activeSpec.id,
                            overrideBlendColorArgb = blendColorArgb
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(activeSpec.name, style = MaterialTheme.typography.titleLarge, color = extras.onYellowSoft)
                        Text(
                            activeSpec.specialty,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extras.onYellowSoft.copy(alpha = 0.8f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            activeSpec.personality,
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onYellowSoft.copy(alpha = 0.9f),
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = previewMood == MascotMood.NEUTRAL,
                                onClick = { previewMood = MascotMood.NEUTRAL },
                                label = { Text("Quiet") }
                            )
                            FilterChip(
                                selected = previewMood == MascotMood.THINKING,
                                onClick = { previewMood = MascotMood.THINKING },
                                label = { Text("Pensant IA") }
                            )
                            FilterChip(
                                selected = previewMood == MascotMood.CELEBRATING,
                                onClick = { previewMood = MascotMood.CELEBRATING },
                                label = { Text("Celebrant") }
                            )
                        }
                    }
                }
            }

            // GameMaker-style image_blend Color Mixer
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
                                Text("Tint de color (image_blend)", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Multiplica el color sobre la mascota · ${MascotCatalog.argbToHex(blendColorArgb)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = { onChangeBlendColor(MascotCatalog.DEFAULT_BLEND_ARGB) }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Restaurar color original")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(MascotCatalog.blendSwatches) { sw ->
                            val isSelected = (blendColorArgb and 0x00FFFFFFL) == (sw.colorArgb and 0x00FFFFFFL)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onChangeBlendColor(sw.colorArgb) }
                                    .padding(4.dp)
                                    .testTag("blend_swatch_${sw.label.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(sw.colorArgb.toInt()))
                                        .border(
                                            width = if (isSelected) 3.dp else 1.5.dp,
                                            color = if (isSelected) PiuTurquoise else extras.cardBorder,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(sw.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    RgbBlendSlider("Vermell (R)", rSlider, Color(0xFFE53935)) {
                        rSlider = it
                        pushRgb(it, gSlider, bSlider)
                    }
                    RgbBlendSlider("Verd (G)", gSlider, Color(0xFF43A047)) {
                        gSlider = it
                        pushRgb(rSlider, it, bSlider)
                    }
                    RgbBlendSlider("Blau (B)", bSlider, Color(0xFF1E88E5)) {
                        bSlider = it
                        pushRgb(rSlider, gSlider, it)
                    }
                }
            }

            // Mascot Collection & Unlock Cards
            item {
                Text("Col·lecció de mascotes (${unlockedMascotIds.size}/${MascotCatalog.mascots.size})", style = MaterialTheme.typography.titleMedium)
            }
            items(MascotCatalog.mascots, key = { it.id }) { spec ->
                val isUnlocked = spec.id in unlockedMascotIds || spec.costPoints == 0
                val isSelected = spec.id == selectedMascotId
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
                            Text(spec.specialty, style = MaterialTheme.typography.labelSmall, color = extras.iconAccent)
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
                                Text("Triar")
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
                                Text("${spec.costPoints}")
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

            // Streak Shield / Freeze power-up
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
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = extras.iconAccent, modifier = Modifier.size(26.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Escut de ratxa", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "Protegeix la teva ratxa de $streakDays dies si un dia no pots estudiar. Tens $streakShields escut(s).",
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
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Comprar escut · ${MascotCatalog.STREAK_SHIELD_COST} pts")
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
            valueRange = 0.25f..1f,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color),
            modifier = Modifier.weight(1f)
        )
        Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
    }
}
