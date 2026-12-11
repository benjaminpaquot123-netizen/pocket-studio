package com.pocketstudio.app.coquille

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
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
 * SONS-32: « Quand je touche Retour dans le synthé (éditeur de son ou Notes), je reviens d'un cran à la vue de la
 * piste, puis à l'écran d'avant, sans quitter le projet d'un coup. » Replaces the note of Tour10CoquilleBackTest
 * (« Back from it goes home »): from the Notes, Back shows the track's keys, then the screen the synth was opened from.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class Coquille5BackFromNotesTest : HumanTester("coq5back") {
    private fun screen() = screenLines().joinToString("\n")
    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
    private fun route() = screenText().read().route
    private fun touch(tag: String) {
        val at = reachTag(tag) ?: error("no $tag on screen:\n" + screen())
        act("touche ${at.first.toInt()} ${at.second.toInt()}")
        act("attends 1")
    }
    /** The phone's Back gesture (the dispatcher a swipe goes to; a key event would first clear the keyboard focus). */
    private fun back() {
        val activity = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED).single() as ComponentActivity
        activity.onBackPressedDispatcher.onBackPressed()
        act("attends 1")
    }

    @Test
    fun backFromTheNotesGoesToTheKeysThenToTheRhythm() {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        val o = SeatOptions.parse(mapOf("lang" to "fr", "device" to "phone360", "font" to "100", "mode" to "pro", "amenee" to "premier-morceau")).first
        begin(o)
        amenee(o.amenee!!, java.io.File.createTempFile("amenee", ".txt").apply { deleteOnExit() })
        act("attends 1")
        touch("tab_Sons")
        val chip = compose.onAllNodes(SemanticsMatcher("a track") { n -> Regex("track_\\d+").matches(n.config.getOrElse(SemanticsProperties.TestTag) { "" }) })
            .fetchSemanticsNodes().firstOrNull()?.config?.get(SemanticsProperties.TestTag) ?: error("no track on the bar:\n" + screen())
        touch(chip)
        touch("mode_notes")
        assertTrue("the Notes did not open:\n" + screen(), com.pocketstudio.app.synth.NotesView.shown)
        back()
        back()
        assertTrue("Back left the project from the Notes:\n" + screen(), route() != "launch")
        assertTrue("Back did not come back to the track's keys:\n" + screen(), !com.pocketstudio.app.synth.NotesView.shown && has("mode_notes"))
        // The sound browser may first climb out of the open sound folder (one visible step, library/SoundShelfBrowser).
        repeat(2) {
            if (has("mode_notes")) {
                back()
                assertTrue("Back from the keys left the project at once (route ${route()}):\n" + screen(), route() != "launch")
            }
        }
        assertTrue("Back from the keys did not come back to the screen before (the rhythm):\n" + screen(), !has("mode_notes") && has("track_bar"))
    }
}
