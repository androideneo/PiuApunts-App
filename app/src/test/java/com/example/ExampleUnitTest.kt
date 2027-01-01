package com.example

import com.example.data.SeedData
import com.example.data.model.AllowedAccounts
import com.example.data.model.EducationCatalog
import com.example.data.model.MascotCatalog
import com.example.data.model.classifyNoteSubjectAndTopic
import com.example.data.model.hashEmailForDirectory
import com.example.ui.i18n.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun mascotCatalog_hasExactProgressionPricesAndDefaults() {
    assertEquals("", MascotCatalog.DEFAULT_MASCOT_ID)
    assertNull(MascotCatalog.byIdOrNull(""))
    assertEquals(100, MascotCatalog.COLOR_UNLOCK_COST)
    assertEquals(200, MascotCatalog.STREAK_SHIELD_COST)
    assertEquals(10, MascotCatalog.NOTE_UPLOAD_REWARD)

    val expectedOrderAndCosts = listOf(
      "piusavi" to 100,
      "borradog" to 500,
      "waka_paint" to 750,
      "pluma_grafica" to 1000,
      "gatia" to 5000
    )
    assertEquals(
      expectedOrderAndCosts,
      MascotCatalog.mascots.map { it.id to it.costPoints }
    )
  }

  @Test
  fun quizAndDuelPointRules_matchSpecification() {
    assertEquals(40, MascotCatalog.quizPointsDelta(correct = 5, total = 5))
    assertEquals(20, MascotCatalog.quizPointsDelta(correct = 3, total = 5))
    assertEquals(-20, MascotCatalog.quizPointsDelta(correct = 2, total = 5))
    assertEquals(-20, MascotCatalog.quizPointsDelta(correct = 0, total = 5))

    assertEquals(20, MascotCatalog.duelWinReward(participantCount = 2))
    assertEquals(30, MascotCatalog.duelWinReward(participantCount = 3))
    assertEquals(40, MascotCatalog.duelWinReward(participantCount = 4))
    assertEquals(10, MascotCatalog.DUEL_LOSS_PENALTY)
  }

  @Test
  fun purchasedColorPalette_alwaysKeepsWhiteAndNormalizesHexes() {
    assertEquals(listOf("#FFFFFF"), MascotCatalog.parsePurchasedColors(""))
    assertEquals(
      listOf("#FFFFFF", "#4CAF50", "#FF5722"),
      MascotCatalog.parsePurchasedColors("#4caf50, #ffffff, #ff5722, #4CAF50")
    )
  }

  @Test
  fun allowedSaviAccounts_peerExclusionAndZeroedInitialProfileWork() {
    assertTrue(AllowedAccounts.isAuthorized(AllowedAccounts.REINALDO_EMAIL))
    assertTrue(AllowedAccounts.isAuthorized(AllowedAccounts.ERIC_EMAIL))
    assertTrue(AllowedAccounts.isAuthorized(AllowedAccounts.ALITSON_EMAIL))
    assertFalse(AllowedAccounts.isAuthorized("unknown@gmail.com"))
    assertFalse(AllowedAccounts.matchesSchoolPassword("wrong-pass"))

    val peersForReinaldo = AllowedAccounts.defaultPeersExcluding(AllowedAccounts.REINALDO_EMAIL)
    assertEquals(2, peersForReinaldo.size)
    assertFalse(peersForReinaldo.any { it.email == AllowedAccounts.REINALDO_EMAIL })
    assertTrue(peersForReinaldo.any { it.email == AllowedAccounts.ERIC_EMAIL })
    assertTrue(peersForReinaldo.any { it.email == AllowedAccounts.ALITSON_EMAIL })

    val initialReinaldo = SeedData.schoolPresetProfile(AllowedAccounts.REINALDO_EMAIL)
    assertEquals(0, initialReinaldo.points)
    assertEquals(0, initialReinaldo.streakDays)
    assertEquals(15, initialReinaldo.dailyStudyMinutes)
  }

  @Test
  fun autoNoteClassifier_detectsSubjectAndTopicByContext() {
    val mathRes = classifyNoteSubjectAndTopic(
      fileName = "Equacions_segon_grau.pdf",
      extractedText = "Resolució d'equacions quadràtiques, polinomis i àlgebra d'ESO.",
      fallbackSubjectId = "cat",
      fallbackTopic = "General"
    )
    assertTrue(mathRes.wasAutoDetected)
    assertEquals("math", mathRes.subjectId)

    val frenchRes = classifyNoteSubjectAndTopic(
      fileName = "Deures_frances.txt",
      extractedText = "Le passé composé en français avec avoir et être.",
      fallbackSubjectId = "math",
      fallbackTopic = "General"
    )
    assertTrue(frenchRes.wasAutoDetected)
    assertEquals("fra", frenchRes.subjectId)

    val fallbackRes = classifyNoteSubjectAndTopic(
      fileName = "notes_varis.txt",
      extractedText = "Text genèric sense paraules clau concretes.",
      fallbackSubjectId = "mus",
      fallbackTopic = "Partitura"
    )
    assertFalse(fallbackRes.wasAutoDetected)
    assertEquals("mus", fallbackRes.subjectId)
    assertEquals("Partitura", fallbackRes.topicName)
  }

  @Test
  fun educationCatalogAndLanguages_includeOptativesTeacherHoursAndNewLanguages() {
    val ids = EducationCatalog.subjects.map { it.id }.toSet()
    assertTrue(ids.containsAll(listOf("math", "cat", "esp", "eng", "soc", "bio", "tec", "fyq")))
    assertTrue(ids.containsAll(listOf("val", "fra", "ale", "ita", "cult", "eco", "dig", "proy")))

    val math = EducationCatalog.subjectById("math")!!
    assertTrue(math.isAvailableAtHour(16))
    assertFalse(math.isAvailableAtHour(17))
    assertFalse(math.isAvailableAtHour(10))

    val codes = AppLanguage.entries.map { it.code }.toSet()
    assertTrue(codes.containsAll(listOf("ca", "es", "gl", "eu", "va", "oc", "en", "fr", "it", "de", "pt", "zh", "ar")))
    assertEquals(13, AppLanguage.entries.size)

    assertNotEquals(
      hashEmailForDirectory("reinaldo_puente_e23@savi.cat"),
      hashEmailForDirectory("eric_cid_e23@savi.cat")
    )
  }
}
