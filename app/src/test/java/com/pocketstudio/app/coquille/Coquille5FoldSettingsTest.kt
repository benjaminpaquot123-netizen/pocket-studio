package com.pocketstudio.app.coquille

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * DIALOG-103: « Quand j'ouvre les réglages d'une piste sur un pliable, je vois un seul transport et l'éditeur en
 * entier. » On the unfolded phone, the track's menu « Régler le son » opens the synth with one play button (top bar or
 * thumb's bar, never both: on a big squarish screen the top bar holds them all, as for the Notes) and the sound's
 * settings fully on screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w690dp-h829dp-port-hdpi")
class Coquille5FoldSettingsTest : HumanTester("coq5fold") {
    private fun screen() = screenLines().joinToString("\n")
    private fun count(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().size
    private fun touch(tag: String) {
        val at = reachTag(tag) ?: error("no $tag on screen:\n" + screen())
        act("touche ${at.first.toInt()} ${at.second.toInt()}")
        act("attends 1")
    }

    @Test
    fun trackSettingsOnAFoldableShowOneTransportAndTheWholeEditor() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to "fr", "device" to "foldable", "font" to "100", "mode" to "pro", "amenee" to "premier-morceau")).first
        begin(o)
        amenee(o.amenee!!, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        act("attends 1")
        touch("tab_Sons")
        val chip = compose.onAllNodes(SemanticsMatcher("a track") { n -> Regex("track_\\d+").matches(n.config.getOrNull(SemanticsProperties.TestTag) ?: "") })
            .fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.TestTag) ?: error("no track on the bar:\n" + screen())
        touch(chip)
        touch(chip)
        touch("track_menu_settings")
        act("attends 2")
        val plays = count("top_play") + count("thumb_play")
        assertTrue("two transports on the unfolded phone (top ${count("top_play")}, thumb ${count("thumb_play")}):\n" + screen(), plays == 1)
        val lines = screenLines()
        assertTrue("the sound's settings are not all on screen:\n" + screen(),
            listOf("RÉGLAGES DU SON", "Forme d'onde", "Coupure", "Relâchement").all { w -> lines.any { it.contains(w) && !it.contains("[coupé]") } })
    }
}
