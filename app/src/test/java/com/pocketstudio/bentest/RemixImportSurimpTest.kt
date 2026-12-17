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

    private fun ops() = ScenariosRemix.IMPORTER.geste.orEmpty().removePrefix(ScenariosRemix.PREFIXE).split(';').filter { it.isNotBlank() }

    @Test
    fun theImportStepShowsItsInstructionOverTheStudioBeforeWaiting() {
        val ops = ops()
        val consigne = ops.indexOfFirst { it.startsWith("consigne=") }
        val compte = ops.indexOfFirst { it.startsWith("compte=") }
        assertTrue("une consigne en surimpression : $ops", consigne >= 0)
        val texte = ops[consigne].substringAfter('=')
        for (n in listOf("remix-exemple-1", "remix-exemple-2", "Jouer avec mon morceau")) assertTrue("$n : $texte", n in texte)
        // It shows once Remix is open, before the long wait for the songs.
        assertTrue(ops.toString(), consigne > ops.indexOfFirst { it.startsWith("vu=remix_start") } && consigne < compte)
        assertTrue(ops.toString(), compte < ops.indexOfFirst { it.startsWith("vu=remix_song_title@") })
        // The robot's own taps go through the root view: the instruction must be gone before it touches play.
        val titre = ops.indexOfFirst { it.startsWith("vu=remix_song_title@") }
        val retiree = ops.indexOf("consigne=")
        assertTrue(ops.toString(), retiree > titre && retiree < ops.indexOf("tap=remix_play"))
        for (op in ops) assertTrue(op, op.substringBefore('=') in ScenariosTour10.OPS)
    }

    @Test
    fun theImportStepWaitsForBothSeparatedSongs() {
        val arg = ops().single { it.startsWith("compte=") }.substringAfter('=')
        val (re, n) = arg.substringBefore('@').let { Regex(it.substringBefore('~')) to it.substringAfter('~').toInt() }
        assertEquals(2, n)
        assertTrue(re.matches("stems_abc") && !re.matches("delete_stems_dialog"))
        assertTrue(arg, arg.substringAfter('@').toLong() >= 30 * 60_000L)
    }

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
