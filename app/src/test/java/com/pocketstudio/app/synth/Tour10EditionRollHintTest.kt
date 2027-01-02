package com.pocketstudio.app.synth

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onRoot
import com.pocketstudio.app.human.HumanTester
import com.pocketstudio.app.human.SeatOptions
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.track
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/**
 * Tour 10, D06a (the piano roll's part of D06; the bench's replay t9-d06-pointilles-200: fr, phone 360, 200 %, Mode
 * simple, speed garage chapter 3, « Créer la piste Basse » then the panel's button). Acceptance: « En 360 dp à 200 %,
 * les notes en pointillé à poser se voient au-dessus du panneau du tuto. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2.0f)
class Tour10EditionRollHintTest : Tour10EditionShots("t10-d06a") {
    @Test
    fun theDottedBassNotesShowAboveThePanelOnASmallPhoneAt200() = dottedBassAt200("fr")
}

/** The shared gestures of the Tour 10 L3 captures; each capture runs in its own class (one app per class). */
abstract class Tour10EditionShots(seat: String) : HumanTester(seat) {
    /**
     * A journey played offline: the « Télécharger le kit » card comes with the packs' catalogue, read in real time, so
     * on a loaded run it came or not and the amenée missed « Chapitres » (BenchAmeneeLateKitCardTest's trap). Same
     * capture every run.
     */
    @Before
    fun offline() { com.pocketstudio.app.tuto.TutoTestHooks.kitOffer = false }

    @After
    fun online() { com.pocketstudio.app.tuto.TutoTestHooks.kitOffer = true }

    private fun screen() = screenLines().joinToString("\n")
    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun node(tag: String): SemanticsNode? = nodes(tag).firstOrNull()

    protected fun tap(tag: String): String {
        val at = reachTag(tag) ?: error("no $tag on:\n" + screen())
        return act("touche ${at.first} ${at.second}")
    }

    private fun leftNotes(): List<Note> {
        val (track, dotted) = TutoHints.notes ?: return emptyList()
        val written = rhythm()!!.project.value.track(track).notes.notes
        return dotted.filter { d -> written.none { it.pitch == d.pitch && it.start == d.start } }
    }

    /** The dotted notes whole in sight: in the roll's view, above the tutorial's panel and the screen's bottom. */
    private fun inSight(): List<Note> {
        val canvas = node("piano_roll") ?: return emptyList()
        val view = node("roll_view")?.boundsInRoot ?: return emptyList()
        val track = TutoHints.notes?.first ?: return emptyList()
        val panel = node("tuto_panel")?.boundsInRoot?.top ?: Float.MAX_VALUE
        val bottom = minOf(panel, view.bottom, compose.onRoot().fetchSemanticsNode().size.height.toFloat())
        val rowPx = canvas.size.height / (108 - 24 + 1f)
        val stepPx = canvas.size.width / rhythm()!!.project.value.track(track).notes.steps.toFloat()
        val grid = canvas.boundsInRoot
        return leftNotes().filter { n ->
            val y = canvas.positionInRoot.y + (108 - n.pitch) * rowPx
            val x = canvas.positionInRoot.x + n.start / NoteClip.TICKS_PER_STEP.toFloat() * stepPx
            y >= view.top - 1f && y + rowPx <= bottom + 1f && x >= grid.left - 1f && x + stepPx <= grid.right + 1f
        }
    }

    /** Captures for Benjamin without the « Mode retours » bubble (he does not use it). */
    protected fun noFeedbackBubble() {
        com.pocketstudio.app.settings.SettingsStore.update(androidx.test.core.app.ApplicationProvider.getApplicationContext()) { it.copy(retoursMode = false) }
        act("attends 1")
    }

    protected fun dottedBassAt200(lang: String) {
        assumeTrue(System.getProperty("ps.human.dir").isNullOrBlank())
        val (o, _) = SeatOptions.parse(mapOf("lang" to lang, "device" to "phone360", "font" to "200", "mode" to "simple", "amenee" to "tuto:speed_garage:3"))
        begin(o)
        amenee("tuto:speed_garage:3", File.createTempFile("t10-d06a", ".txt"))
        tap("tuto_next")
        tap("tuto_need")
        act("attends 1")
        act("attends 1")
        // F115 / D06a: the whole screen, looked at (keys, bar numbers, dotted notes above the panel).
        noFeedbackBubble()
        shot(File("screenshots/tour10/roll_360_200_$lang.png"))
        val left = leftNotes()
        val roll = node("roll_view")?.boundsInRoot
        val panel = node("tuto_panel")?.boundsInRoot
        assertTrue("no dotted note to write after « Créer la piste Basse »:\n" + screen(), left.isNotEmpty())
        assertTrue("${left.size} dotted notes to write, none in sight above the panel (roll $roll, panel $panel):\n" + screen(), inSight().isNotEmpty())
    }
}
