package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.model.CommercialDemoCatalog
import com.example.data.model.FictionalSponsor
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.PiuCard
import com.example.ui.components.PiuStatusChip
import com.example.ui.theme.LocalPiuExtras

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlansScreen(
    currentPlanId: String,
    aiUsageToday: Int,
    onSelectPlan: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current
    val currentPlan = remember(currentPlanId) { CommercialDemoCatalog.planById(currentPlanId) }
    var pendingPlan by remember { mutableStateOf<SubscriptionPlan?>(null) }
    var showCompare by remember { mutableStateOf(true) }

    pendingPlan?.let { target ->
        val isUpgrade = CommercialDemoCatalog.plans.indexOfFirst { it.id == target.id } >
            CommercialDemoCatalog.plans.indexOfFirst { it.id == currentPlanId }
        AlertDialog(
            onDismissRequest = { pendingPlan = null },
            icon = { Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = extras.goldAccent) },
            title = { Text("${if (isUpgrade) "Canviar a" else "Seleccionar"} ${target.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = extras.yellowSoft
                    ) {
                        Text(
                            "Simulació local — NO es demana cap targeta ni pagament real.",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = extras.onYellowSoft,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Text(
                        "Preu orientatiu fictici: ${target.priceMonthlyLabel}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        "Límit diari simulat d'Estudi IA: ${target.simulatedAiDailyLimit} consultes/dia · Espai: ${target.storageLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        target.benefits.take(4).forEach { b ->
                            Text("✓ $b", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSelectPlan(target.id)
                        pendingPlan = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extras.actionTeal,
                        contentColor = extras.onActionTeal
                    ),
                    modifier = Modifier.testTag("confirm_plan_button")
                ) {
                    Text("Activar pla (demo)")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPlan = null }) { Text("Cancel·lar") }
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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Plans i subscripcions", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Simulació local sense cobraments reals",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Current Simulated Plan Banner
            item {
                PiuCard(
                    containerColor = if (currentPlan.isHighlighted) extras.goldSoft else extras.yellowSoft,
                    borderColor = if (currentPlan.isHighlighted) extras.goldAccent else extras.yellowAccent.copy(alpha = 0.6f)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (currentPlan.isHighlighted) Icons.Rounded.WorkspacePremium else Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = if (currentPlan.isHighlighted) extras.goldAccent else extras.iconAccent,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Pla actual: ${currentPlan.name} (${currentPlan.subtitle})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (currentPlan.isHighlighted) extras.onGoldSoft else extras.onYellowSoft
                            )
                            Text(
                                "Ús simulat d'Estudi IA avui: $aiUsageToday / ${currentPlan.simulatedAiDailyLimit} · ${currentPlan.storageLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = (if (currentPlan.isHighlighted) extras.onGoldSoft else extras.onYellowSoft).copy(alpha = 0.88f)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        PiuStatusChip(
                            label = "Simulació local",
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                        PiuStatusChip(
                            label = "Sense targeta ni pagaments",
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Individual plans
            item {
                Text(
                    "Plans individuals",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(CommercialDemoCatalog.plans.filter { it.category == "individual" }, key = { it.id }) { plan ->
                PlanCard(
                    plan = plan,
                    isActive = plan.id == currentPlanId,
                    onSelect = { pendingPlan = plan }
                )
            }

            // Family & Educational Centers plans
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Famílies i centres educatius",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            items(CommercialDemoCatalog.plans.filter { it.category == "group" }, key = { it.id }) { plan ->
                PlanCard(
                    plan = plan,
                    isActive = plan.id == currentPlanId,
                    onSelect = { pendingPlan = plan }
                )
            }

            // Comparison table
            item {
                PiuCard {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showCompare = !showCompare },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Comparar plans individuals", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(
                            if (showCompare) "Amagar" else "Mostrar",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extras.iconAccent
                        )
                    }
                    if (showCompare) {
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                            Text("Funció", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1.6f))
                            Text("Closca", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                            Text("Pollet", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                            Text("Gall", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = extras.goldAccent, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        CommercialDemoCatalog.comparisonRows.forEach { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(row.feature, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1.6f))
                                Text(row.closca, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(row.pollet, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(row.gall.trim().replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = extras.onGoldSoft.let { if (extras.isDark) extras.goldAccent else Color(0xFF8A6000) }, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            // Safety / non-billing note
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extras.skySoft,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = extras.onSkySoft)
                        Text(
                            "PiuApunts no sol·licita dades bancàries ni efectua càrrecs reals. Tots els preus i canvis de pla són una simulació editable per al projecte inJUè Emprèn.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onSkySoft
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PlanCard(
    plan: SubscriptionPlan,
    isActive: Boolean,
    onSelect: () -> Unit
) {
    val extras = LocalPiuExtras.current
    val isGall = plan.isHighlighted
    val borderColor = when {
        isActive -> extras.actionTeal
        isGall -> extras.goldAccent
        else -> extras.cardBorder.copy(alpha = 0.7f)
    }
    val containerColor = when {
        isGall && !extras.isDark -> Color(0xFFFFFCF2)
        isGall && extras.isDark -> Color(0xFF23251E)
        else -> MaterialTheme.colorScheme.surface
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        tonalElevation = if (isGall) 3.dp else 1.dp,
        border = BorderStroke(if (isActive || isGall) 2.dp else 1.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isGall -> extras.goldSoft
                                    plan.category == "group" -> extras.skySoft
                                    else -> extras.turquoiseSoft
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isGall -> Icons.Rounded.WorkspacePremium
                                plan.category == "group" -> Icons.Rounded.School
                                else -> Icons.Rounded.AutoAwesome
                            },
                            contentDescription = null,
                            tint = when {
                                isGall -> extras.onGoldSoft
                                plan.category == "group" -> extras.onSkySoft
                                else -> extras.onTurquoiseSoft
                            },
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(plan.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                        Text(plan.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        plan.priceMonthlyLabel,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isGall) (if (extras.isDark) extras.goldAccent else Color(0xFF8A6000)) else MaterialTheme.colorScheme.onSurface
                    )
                    if (plan.badgeLabel != null) {
                        Spacer(Modifier.height(4.dp))
                        PiuStatusChip(
                            label = if (isActive) "Pla actiu" else plan.badgeLabel,
                            containerColor = when {
                                isActive -> extras.turquoiseSoft
                                isGall -> extras.goldSoft
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = when {
                                isActive -> extras.onTurquoiseSoft
                                isGall -> extras.onGoldSoft
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                plan.billingNote,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                plan.benefits.forEach { benefit ->
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = if (isGall) extras.goldAccent else extras.iconAccent,
                            modifier = Modifier.size(16.dp).padding(top = 1.dp)
                        )
                        Text(benefit, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            if (isActive) {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Pla actualment actiu (demo)")
                }
            } else {
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isGall) extras.goldAccent else extras.actionTeal,
                        contentColor = if (isGall) Color(0xFF2B1E00) else extras.onActionTeal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("select_plan_${plan.id}")
                ) {
                    Text("Seleccionar ${plan.name} (demo)")
                }
            }
        }
    }
}

@Composable
fun SponsorsScreen(
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val extras = LocalPiuExtras.current
    var selectedSponsor by remember { mutableStateOf<FictionalSponsor?>(null) }

    selectedSponsor?.let { sp ->
        SponsorDemoDialog(sponsor = sp, onDismiss = { selectedSponsor = null })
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
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Tornar")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Patrocinadors", style = MaterialTheme.typography.titleLarge)
                    Text(
                        "Anuncis ficticis de demostració",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extras.yellowSoft,
                    border = BorderStroke(1.dp, extras.yellowAccent.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = extras.onYellowSoft)
                        Text(
                            "Contingut de demostració fictici. Aquestes marques no són reals, no existeixen acords comercials i no es recullen dades personals ni seguiment publicitari.",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.onYellowSoft
                        )
                    }
                }
            }

            items(CommercialDemoCatalog.sponsors, key = { it.id }) { sponsor ->
                PiuCard(onClick = { selectedSponsor = sponsor }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(sponsor.accentColor.copy(alpha = if (extras.isDark) 0.25f else 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                sponsor.icon,
                                contentDescription = sponsor.brandName,
                                tint = if (extras.isDark) sponsor.accentColor.copy(alpha = 0.95f) else sponsor.accentColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(sponsor.brandName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                PiuStatusChip(label = "Demo fictícia")
                            }
                            Text(sponsor.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(sponsor.slogan, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(sponsor.promoMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { selectedSponsor = sponsor },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Veure demostració")
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun DiscreetSponsorCard(
    onOpenAllSponsors: () -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalPiuExtras.current
    val sponsor = remember { CommercialDemoCatalog.sponsors.first() }
    var showPopup by remember { mutableStateOf(false) }

    if (showPopup) {
        SponsorDemoDialog(sponsor = sponsor, onDismiss = { showPopup = false })
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder.copy(alpha = 0.65f)),
        modifier = modifier
            .fillMaxWidth()
            .clickable { showPopup = true }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(extras.skySoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = extras.onSkySoft, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Patrocinador fictici (demo) · ${sponsor.brandName}",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    sponsor.slogan,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onOpenAllSponsors) {
                Text("Veure", color = extras.iconAccent)
            }
        }
    }
}

@Composable
private fun SponsorDemoDialog(
    sponsor: FictionalSponsor,
    onDismiss: () -> Unit
) {
    val extras = LocalPiuExtras.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(sponsor.icon, contentDescription = null, tint = extras.iconAccent) },
        title = { Text("${sponsor.brandName} · Demostració fictícia") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(shape = RoundedCornerShape(10.dp), color = extras.yellowSoft) {
                    Text(
                        "Anunci fictici — sense compres externes ni seguiment",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = extras.onYellowSoft,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Text(sponsor.slogan, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                Text(sponsor.promoMessage, style = MaterialTheme.typography.bodyMedium)
                Text(sponsor.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Codi de mostra (sense validesa real): ${sponsor.demoCode}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tancar") }
        }
    )
}
