package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuCoral
import com.example.ui.theme.PiuInfo
import com.example.ui.theme.PiuSuccess
import com.example.ui.theme.PiuTurquoise
import com.example.ui.theme.PiuWarning

fun subjectIconFor(subjectId: String): ImageVector = when (subjectId) {
    "math" -> Icons.Rounded.Calculate
    "cat" -> Icons.Rounded.MenuBook
    "esp" -> Icons.Rounded.Translate
    "eng" -> Icons.Rounded.Language
    "soc" -> Icons.Rounded.Public
    "bio" -> Icons.Rounded.Biotech
    "tec" -> Icons.Rounded.Computer
    "fyq" -> Icons.Rounded.Science
    else -> Icons.Rounded.MenuBook
}

@Composable
fun PiuCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalPiuExtras.current.cardBorder.copy(alpha = 0.65f),
    cornerRadius: Dp = 20.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val cardModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else modifier

    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        tonalElevation = 1.dp,
        shadowElevation = if (LocalPiuExtras.current.isDark) 0.dp else 1.5.dp,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun PiuProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = PiuTurquoise,
    trackColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    height: Dp = 9.dp
) {
    val reduced = LocalPiuExtras.current.reducedAnimations
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = if (reduced) 0 else 450),
        label = "piuProgress"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(height)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun PiuStatusChip(
    label: String,
    modifier: Modifier = Modifier,
    containerColor: Color? = null,
    contentColor: Color? = null
) {
    val extras = LocalPiuExtras.current
    val (bg, fg) = when (label) {
        "Completada", "Llegible IA", "Desbloquejat" -> (containerColor ?: extras.turquoiseSoft) to (contentColor ?: extras.onTurquoiseSoft)
        "En curs", "Mitjana", "Estudi", "Dades de mostra" -> (containerColor ?: extras.yellowSoft) to (contentColor ?: extras.onYellowSoft)
        "Alta", "Examen" -> (containerColor ?: extras.coralSoft) to (contentColor ?: extras.onCoralSoft)
        "Entrega", "Pendent" -> (containerColor ?: extras.skySoft) to (contentColor ?: extras.onSkySoft)
        else -> (containerColor ?: MaterialTheme.colorScheme.surfaceVariant) to (contentColor ?: MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PiuSectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = LocalPiuExtras.current.iconAccent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PiuSubjectBadge(
    subjectId: String,
    color: Color,
    size: Dp = 44.dp
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = subjectIconFor(subjectId),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun PiuWeeklyActivityChart(
    values: List<Int>,
    modifier: Modifier = Modifier
) {
    val dayLabels = listOf("Dl", "Dt", "Dc", "Dj", "Dv", "Ds", "Dg")
    val barColor = LocalPiuExtras.current.actionTeal
    val accentBar = LocalPiuExtras.current.yellowAccent
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val maxVal = (values.maxOrNull() ?: 1).coerceAtLeast(4)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(108.dp)
        ) {
            val count = values.size.coerceAtMost(7)
            if (count == 0) return@Canvas
            val totalSpacing = size.width * 0.28f
            val slotWidth = (size.width - totalSpacing) / count
            val gap = totalSpacing / (count + 1)

            values.take(7).forEachIndexed { i, v ->
                val x = gap + i * (slotWidth + gap)
                // Background track
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset(x, 0f),
                    size = Size(slotWidth, size.height),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                val ratio = (v.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                val h = size.height * ratio
                if (h > 4f) {
                    drawRoundRect(
                        color = if (i == count - 1) accentBar else barColor,
                        topLeft = Offset(x, size.height - h),
                        size = Size(slotWidth, h),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            dayLabels.forEachIndexed { i, lbl ->
                Text(
                    text = lbl,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == values.lastIndex) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (i == values.lastIndex) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PiuEmptyState(
    title: String,
    subtitle: String,
    mood: MascotMood = MascotMood.ENCOURAGING,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PiuMascot(mood = mood, size = 84.dp)
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

fun priorityColor(priority: String): Color = when (priority) {
    "Alta" -> PiuCoral
    "Mitjana" -> PiuWarning
    else -> PiuSuccess
}
