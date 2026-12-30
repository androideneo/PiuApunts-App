package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.Create
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Centralized catalog for simulated PiuApunts subscription plans.
 * All prices and quotas are fictional demonstration values for the inJUè prototype.
 * No real billing, payment cards, or external subscriptions exist.
 */
data class SubscriptionPlan(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: String, // "individual" | "group"
    val priceMonthlyLabel: String, // Easy to edit fictional demo price
    val billingNote: String,
    val simulatedAiDailyLimit: Int,
    val storageLabel: String,
    val badgeLabel: String? = null,
    val isHighlighted: Boolean = false,
    val benefits: List<String>
)

data class PlanComparisonRow(
    val feature: String,
    val closca: String,
    val pollet: String,
    val gall: String
)

/**
 * Fictional student-oriented sponsors and demonstration ads.
 * Clearly labeled as fictional demo content — zero tracking, zero external links.
 */
data class FictionalSponsor(
    val id: String,
    val brandName: String,
    val category: String,
    val slogan: String,
    val promoMessage: String,
    val details: String,
    val demoCode: String,
    val icon: ImageVector,
    val accentColor: Color
)

object CommercialDemoCatalog {
    val plans: List<SubscriptionPlan> = listOf(
        SubscriptionPlan(
            id = "closca",
            name = "Closca",
            subtitle = "Gratuït",
            category = "individual",
            priceMonthlyLabel = "0,00 €/mes",
            billingNote = "Pla gratuït per sempre (demo)",
            simulatedAiDailyLimit = 8,
            storageLabel = "50 MB (demo)",
            badgeLabel = "Per començar",
            isHighlighted = false,
            benefits = listOf(
                "Organització acadèmica bàsica",
                "Accés a assignatures, apunts, tasques i calendari",
                "Demostracions limitades d'Estudi IA (8/dia demo)",
                "Qüestionaris bàsics",
                "Reptes diaris i punts",
                "Personalització estàndard de la mascota"
            )
        ),
        SubscriptionPlan(
            id = "pollet",
            name = "Pollet",
            subtitle = "Pla intermedi",
            category = "individual",
            priceMonthlyLabel = "2,99 €/mes",
            billingNote = "Preu fictici de demostració — sense cobrament",
            simulatedAiDailyLimit = 30,
            storageLabel = "500 MB (demo)",
            badgeLabel = "Equilibrat",
            isHighlighted = false,
            benefits = listOf(
                "Tot el que inclou Closca",
                "Més generacions d'Estudi IA (30/dia demo)",
                "Resums, esquemes i targetes addicionals",
                "Més espai per a documents",
                "Qüestionaris avançats i eines de repàs",
                "Opcions addicionals per personalitzar la mascota",
                "Estadístiques d'aprenentatge més detallades"
            )
        ),
        SubscriptionPlan(
            id = "gall",
            name = "Gall",
            subtitle = "Pla premium",
            category = "individual",
            priceMonthlyLabel = "5,99 €/mes",
            billingNote = "Preu fictici de demostració — sense cobrament",
            simulatedAiDailyLimit = 100,
            storageLabel = "2 GB (demo)",
            badgeLabel = "Més complet",
            isHighlighted = true,
            benefits = listOf(
                "Tot el que inclou Pollet",
                "La quota simulada d'Estudi IA més alta (100/dia demo)",
                "Emmagatzematge ampliat per a PDFs i apunts",
                "Repàs personalitzat avançat",
                "Seguiment acadèmic molt més detallat",
                "Temes i complements exclusius de mascota (demo)"
            )
        ),
        SubscriptionPlan(
            id = "familiar",
            name = "Pla Familiar",
            subtitle = "Fins a 4 estudiants",
            category = "group",
            priceMonthlyLabel = "7,99 €/mes",
            billingNote = "Preu fictici per a famílies (demo)",
            simulatedAiDailyLimit = 60,
            storageLabel = "4 GB compartits (demo)",
            badgeLabel = "Famílies",
            isHighlighted = false,
            benefits = listOf(
                "Fins a 4 perfils d'estudiant independents",
                "Avantatges similars al pla Pollet per perfil",
                "Seguiment senzill d'hàbits d'estudi (demo)",
                "Estalvi fictici respecte a plans individuals"
            )
        ),
        SubscriptionPlan(
            id = "centres",
            name = "Pla per a centres educatius",
            subtitle = "Instituts i professorat",
            category = "group",
            priceMonthlyLabel = "39,90 €/mes",
            billingNote = "Tarifa orientativa fictícia per aula/centre",
            simulatedAiDailyLimit = 200,
            storageLabel = "50 GB centre (demo)",
            badgeLabel = "Escoles",
            isHighlighted = false,
            benefits = listOf(
                "Grups classe i gestió de professorat (demo)",
                "Materials i apunts compartits per assignatura",
                "Canals d'avisos i seguiment del curs",
                "Entorn adaptat per a centres de secundària"
            )
        )
    )

    val comparisonRows: List<PlanComparisonRow> = listOf(
        PlanComparisonRow("Assignatures, tasques i calendari", "Inclòs", "Inclòs", "Inclòs"),
        PlanComparisonRow("Estudi IA (quota diària demo)", "8/dia", "30/dia", "100/dia"),
        PlanComparisonRow("Espai per a documents (demo)", "50 MB", "500 MB", "2 GB"),
        PlanComparisonRow("Qüestionaris i repàs", "Bàsics", "Avançats", "Personalitzats"),
        PlanComparisonRow("Estadístiques de progrés", "Bàsiques", "Detallades", " completes"),
        PlanComparisonRow("Personalització mascota", "Estàndard", "Ampliada", "Completa")
    )

    fun planById(id: String): SubscriptionPlan =
        plans.find { it.id == id } ?: plans.first()

    val sponsors: List<FictionalSponsor> = listOf(
        FictionalSponsor(
            id = "llapisnord",
            brandName = "LlapisNord",
            category = "Papereria i escriptura",
            slogan = "Traç fi, idees clares.",
            promoMessage = "Pack de 4 subratlladors pastel i bolígraf de gel esborrable per a apunts nets.",
            details = "Aquest anunci correspon a una marca completament fictícia creada per mostrar com funcionaria un patrocini educatiu responsable a PiuApunts. No existeix cap acord comercial real ni es recullen dades personals.",
            demoCode = "PIU-DEMO-LN15",
            icon = Icons.Rounded.Create,
            accentColor = Color(0xFF3B6FA8)
        ),
        FictionalSponsor(
            id = "motxillaviu",
            brandName = "MotxillaViu",
            category = "Motxilles i ergonomia",
            slogan = "Porta els teus apunts amb comoditat.",
            promoMessage = "Motxilles lleugeres amb butxaca encoixinada per a llibres i tauletes escolars.",
            details = "Demostració visual de patrocini fictici orientat a l'entorn escolar. No inclou enllaços externs, compres reals ni seguiment de comportament.",
            demoCode = "PIU-DEMO-MV10",
            icon = Icons.Rounded.Backpack,
            accentColor = Color(0xFF1F7A6A)
        ),
        FictionalSponsor(
            id = "papernuvol",
            brandName = "PaperNúvol",
            category = "Quaderns i blocs",
            slogan = "El paper suau que demana estudiar.",
            promoMessage = "Quaderns de quadricula microperforada amb paper reciclat certificat (exemple fictici).",
            details = "Marca inventada per al prototip inJUè de PiuApunts. Els descomptes i codis mostrats són exclusivament de demostració i no tenen validesa comercial.",
            demoCode = "PIU-DEMO-PN20",
            icon = Icons.Rounded.MenuBook,
            accentColor = Color(0xFFC94E43)
        ),
        FictionalSponsor(
            id = "llumeneta",
            brandName = "Llumeneta Estudi",
            category = "Accessoris d'escriptori",
            slogan = "Llum càlida per a tardes de repàs.",
            promoMessage = "Llum LED regulable de baix consum i organitzador compacte per al teu escriptori.",
            details = "Contingut publicitari fictici de demostració integrat de manera discreta fora de tests i sessions d'estudi.",
            demoCode = "PIU-DEMO-LE05",
            icon = Icons.Rounded.Lightbulb,
            accentColor = Color(0xFFC98E00)
        )
    )
}
