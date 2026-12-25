package com.pocketstudio.app.ui

import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 10, F131 (seats t9-09 and t9-55): « Retour ferme d'abord la feuille ou l'éditeur ouvert ; il ne sort du projet
 * qu'en dernier. » Replay with the tutorial open: the tempo sheet, closed by Back while the project stays; the last Back
 * leaves for « Que veux-tu faire ? ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class Tour10CoquilleBackTest : HumanTester("t10f131") {
    private fun screen() = screenLines().joinToString("\n")
    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    private fun route() = screenText().read().route
    private fun touch(tag: String) {
        val at = reachTag(tag) ?: error("no $tag on screen:\n" + screen())
        act("touche ${at.first.toInt()} ${at.second.toInt()}")
        act("attends 1")
    }
    private fun back() {
        act("retour")
        act("attends 1")
    }
    private fun inProject() = route() != "launch" && !has("launch_learn")

    private fun replay(seat: Map<String, String>) {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(seat).first
        begin(o)
        amenee(o.amenee!!, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        act("attends 1")
        assertTrue("the tutorial is not open:\n" + screen(), has("tuto_panel") || has("tuto_folded_text") || has("tuto_next_folded"))

        // A sheet: the tempo's.
        touch("top_tempo")
        assertTrue("the tempo sheet did not open:\n" + screen(), has("tempo_sheet"))
        back()
        assertTrue("Back left the project with the tempo sheet open (route ${route()}):\n" + screen(), inProject())
        assertTrue("Back did not close the tempo sheet:\n" + screen(), !has("tempo_sheet"))

        // Nothing over the studio: Back leaves last (a control the tutorial lit may take one Back first).
        // (The Sons tab's « Notes » view is not covered here: Back from it goes home, its state lives in SynthScreen.)
        repeat(4) { if (inProject()) back() }
        assertEquals("Back never left the project:\n" + screen(), "launch", route())
    }

    @Test
    fun seat09SimpleAfrobeats() = replay(mapOf("lang" to "fr", "device" to "phone360", "font" to "100", "mode" to "simple", "amenee" to "tuto:afrobeats:1"))

    @Test
    fun seat55ProPop() = replay(mapOf("lang" to "pl", "device" to "tablet", "font" to "130", "mode" to "pro", "amenee" to "tuto:pop:1"))
}
