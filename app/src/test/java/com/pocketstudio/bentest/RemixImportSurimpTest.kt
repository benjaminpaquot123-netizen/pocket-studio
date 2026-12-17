package com.pocketstudio.bentest

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.pocketstudio.app.journey.Journey
import com.pocketstudio.app.journey.JourneyDriver
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * REMIX-SURIMP (chef, paquet 40): while « remix_importer » waits for Benjamin, the instruction shows over the studio
 * (he imports from the app's own Remix screen, not from BenStudio Test's), and the step only passes once BOTH example
 * songs are separated: one song alone is red.
 */
@RunWith(RobolectricTestRunner::class)
class RemixImportSurimpTest {
    @get:Rule
    val tmp = TemporaryFolder()

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun clear() = Banniere.consigne(null)

    private class Ecran(val tags: MutableSet<String> = mutableSetOf()) : JourneyDriver, Sonde {
        override fun count(tag: String, merged: Boolean) = if (tag in tags) 1 else 0
        override fun bounds(tag: String) = Rect(0f, 0f, 10f, 10f)
        override fun scrollTo(tag: String) = Unit
        override fun click(tag: String) = Unit
        override fun idle(ms: Long) = Thread.sleep(minOf(ms, 5))
        override fun tags(pattern: Regex) = tags.filter { pattern.matches(it) }
        override fun lire() = Sonde.Lecture(xruns = 0, cpu = 0.3f, peak = 0f, nonFinite = false, running = true, playing = false, buffer = 192, rate = 48_000)
    }

    private fun joueur(e: Ecran, montre: MutableList<String?>) = ScenariosTour10(
        Journey(e), e, Carnet(File(tmp.newFolder(), "c.tsv")), ecran = { e.tags.toList() }, texte = { null },
        auStudio = {}, auChoix = {}, jouer = { "joue" }, arreter = {}, retour = {}, orienter = {}, deleguer = { _, g -> g },
        echellePolice = { 1f }, largeurDp = { 360 }, langue = { "fr" }, attenteMs = 50, consigne = { montre += it },
    )

    // REMIX-PRET (2026-12-17) removed the run's import step: theImportStepShowsItsInstructionOverTheStudioBeforeWaiting and
    // theImportStepWaitsForBothSeparatedSongs are replaced by PreparerChansonsTest; « compte » and the instruction stay.

    @Test
    fun oneSongAloneIsRedAndTheInstructionGoesAway() {
        val montre = mutableListOf<String?>()
        val e = Ecran(mutableSetOf("stems_a", "delete_stems_dialog"))
        try {
            joueur(e, montre).jouerRecette("remix_x", "consigne=Importe les deux;compte=stems_.+~2@300")
            fail("une seule chanson ne doit pas passer")
        } catch (x: IllegalStateException) {
            assertTrue(x.message, "1" in x.message.orEmpty() && "2" in x.message.orEmpty())
        }
        assertEquals(listOf("Importe les deux", null), montre)
    }

    @Test
    fun bothSongsPass() {
        val montre = mutableListOf<String?>()
        val e = Ecran(mutableSetOf("stems_a", "stems_b"))
        val r = joueur(e, montre).jouerRecette("remix_y", "consigne=Importe les deux;compte=stems_.+~2@300")
        assertTrue(r, r.startsWith("vérifié"))
        assertEquals(listOf("Importe les deux", null), montre)
    }

    @Test
    fun theInstructionIsDrawnOnTheStudioUntilCleared() {
        compose.setContent { Banniere.Vue() }
        Banniere.consigne("Importe remix-exemple-1.mp3")
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_consigne").assertExists()
        compose.onNodeWithText("Importe remix-exemple-1.mp3", substring = true).assertExists()
        Banniere.consigne(null)
        compose.waitForIdle()
        compose.onNodeWithTag("bentest_consigne").assertDoesNotExist()
    }
}
