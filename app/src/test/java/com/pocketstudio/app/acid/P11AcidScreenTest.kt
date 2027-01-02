package com.pocketstudio.app.acid

import android.graphics.Bitmap
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.app.tuto.TutoAcidLine
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.AcidStep
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot P-11: what the 303's screen says and shows. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w392dp-h852dp-port-xhdpi")
class P11AcidScreenTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val spots = SpotRegistry()
    private var acid by mutableStateOf(AcidPattern(length = 16))

    @After
    fun clean() {
        TutoHints.active = false
        TutoHints.acid = null
        TutoAcidLine.write = null
        TutoAcidLine.erase = emptySet()
    }

    private fun idle(ms: Long) = repeat((ms / 40).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(40)); compose.mainClock.advanceTimeBy(40); compose.waitForIdle()
    }

    private fun show(simple: Boolean = false, playing: Boolean = false, recording: Boolean = false, selected: Int = 0, stepsPerBar: Int = 16) {
        compose.setContent {
            CompositionLocalProvider(LocalSpots provides spots) { PocketStudioTheme {
                AcidScreen(
                    acid, playing = playing, currentStep = -1, selected = selected, stepsPerBar = stepsPerBar, recording = recording, simple = simple,
                    actions = AcidActions(setSound = { i, v -> acid = acid.copy(sound = acid.sound.with(i, v)) }),
                )
            } }
        }
        idle(300)
    }

    private fun nodes(): List<SemanticsNode> {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        return all(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
    }

    private fun texts(): List<String> = nodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
    private fun under(tag: String): List<String> {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        return all(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()).flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }
    }
    private fun says(words: String) = texts().any { words in it }

    /** V2-174: « Je lis sous les cases ce que veulent dire « ↑ » et « ↑↑ ». » */
    @Test
    fun theArrowsAreExplainedInTheSimpleMode() {
        show(simple = true)
        assertTrue("« ↑ » and « ↑↑ » are not explained: ${texts().filter { "case" in it }}", says("↑ = ") && says("↑↑ = ") && says("↓ = "))
    }

    /** V2-174, outside the Mode simple. */
    @Test
    fun theDoubleArrowIsExplainedToo() {
        show()
        assertTrue("« ↑↑ » is not explained", says("↑ = ") && says("↑↑ = "))
    }

    /** V2-177: « Je passe de Panneau à Curseurs : chaque réglage de la 303 affiche la même valeur. » */
    @Test
    fun aKnobReadsTheSameOnThePanelAndOnTheSliders() {
        acid = acid.copy(sound = AcidSound(cutoff = 0.3f, resonance = 0.6f, envMod = 0.35f, decay = 0.15f, tuning = 0.6f, waveform = 1f))
        show()
        val panel = AcidSound().values().indices.filter { nodes("acid_knob_$it") }.associateWith { under("acid_knob_$it").takeLast(1) }
        assertTrue("the knobs read on the panel: $panel", panel.size >= 6 && panel.values.all { it.isNotEmpty() })
        compose.onNodeWithTag("acid_view_sliders").performScrollTo().performClick()
        idle(300)
        val seen = texts()
        val wrong = panel.mapValues { (_, said) -> said.filter { it !in seen } }.filterValues { it.isNotEmpty() }
        assertTrue("read on the panel, not on the sliders: $wrong in $seen", wrong.isEmpty())
    }

    private fun nodes(tag: String) = nodes().any { it.config.getOrNull(SemanticsProperties.TestTag) == tag }

    /** V2-178: « J'arme l'enregistrement pendant la lecture : la consigne dit seulement de tourner un bouton. » */
    @Test
    fun armedWhilePlayingItOnlyAsksForAKnob() {
        show(playing = true, recording = true)
        assertFalse("it still asks to start the playback", says("Lance la lecture"))
        assertTrue(says("Tourne un bouton : son mouvement s'enregistre"))
    }

    @Test
    fun control_armedWhileStoppedItAsksToPlay() {
        show(recording = true)
        assertTrue(says("Lance la lecture et tourne un bouton"))
    }

    /** V2-179: « … ou le message dit que c'est celle d'usine. » */
    @Test
    fun twoTouchesSayTheFactoryValue() {
        show()
        assertTrue("the panel does not say « usine »: ${texts().filter { "deux touchers" in it }}", texts().any { "deux touchers" in it.lowercase() && "usine" in it })
        assertFalse(says("réglage de départ"))
        compose.onNodeWithTag("acid_view_sliders").performScrollTo().performClick()
        idle(300)
        assertTrue("the sliders do not say it", texts().any { "deux touchers" in it.lowercase() && "usine" in it })
    }

    /** V2-181: « Je lis les deux boutons d'enregistrement : chacun dit ce qu'il enregistre. » */
    @Test
    fun theRecordChipSaysWhatItRecords() {
        show()
        assertEquals(listOf("Enregistrer les mouvements de réglage"), under("acid_record").map { it.trim() }.filter { it.isNotEmpty() })
    }

    /** V2-181 at a small phone with large letters: the words are whole. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-port-xhdpi", fontScale = 1.3f)
    fun theRecordChipsWordsAreWhole() {
        show()
        compose.onNodeWithTag("acid_record", useUnmergedTree = true).performScrollTo()
        val out = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        all(compose.onNodeWithTag("acid_record", useUnmergedTree = true).fetchSemanticsNode()).forEach { n ->
            n.config.getOrNull(androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
        }
        val words = out.single { "Enregistrer" in it.layoutInput.text.text }
        assertEquals("Enregistrer les mouvements de réglage", words.layoutInput.text.text)
        assertFalse("cut", words.didOverflowHeight || (0 until words.lineCount).any(words::isLineEllipsized))
    }

    /** V2-214: « J'ouvre un pas : le titre dit sa mesure et son numéro. » */
    @Test
    fun theStepsTitleSaysItsBarAndNumber() {
        acid = acid.copy(length = 32)
        show(selected = 18)
        assertTrue("the title: ${texts().filter { "PAS" in it }}", "MESURE 2 · PAS 3" in texts())
    }

    @Test
    fun theCasesTitleToo() {
        acid = acid.copy(length = 24)
        show(simple = true, selected = 12, stepsPerBar = 12)
        assertTrue("the title: ${texts().filter { "CASE" in it }}", "MESURE 2 · CASE 1" in texts())
    }

    /** V2-282: « Je distingue d'un coup d'œil les notes à écrire de celles déjà écrites » : their edge is dashed. */
    @Test
    fun aNoteToWriteHasADashedEdge() {
        acid = acid.copy(steps = acid.steps.toMutableList().also { it[2] = AcidStep(note = 0, gate = true) })
        TutoHints.active = true
        TutoHints.acid = mapOf(5 to AcidStep(note = 3, gate = true))
        show()
        fun gaps(step: Int): Int {
            val b = compose.onNodeWithTag("acid_step_$step", useUnmergedTree = true).captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
            // Along the left edge, between the round corners: how often the colour of the line comes and goes.
            val column = (b.height / 5..b.height * 4 / 5).map { y -> b.getPixel(1, y) }
            return column.zipWithNext().count { (a, c) -> a != c && distance(a, c) > 60 }
        }
        assertTrue("the edge of a note to write is one line: ${gaps(5)}", gaps(5) >= 3)
        assertEquals("a written one's is", 0, gaps(2))
    }

    /** The step chosen (the first one, as the screen opens) keeps its dashes, and TalkBack says what it waits for. */
    @Test
    fun aNoteToWriteThatIsChosenIsDashedToo() {
        TutoHints.active = true
        TutoHints.acid = mapOf(0 to AcidStep(note = 3, gate = true))
        show(selected = 0)
        val b = compose.onNodeWithTag("acid_step_0", useUnmergedTree = true).captureToImage().asAndroidBitmap().copy(Bitmap.Config.ARGB_8888, false)
        val column = (b.height / 5..b.height * 4 / 5).map { y -> b.getPixel(1, y) }
        val gaps = column.zipWithNext().count { (a, c) -> a != c && distance(a, c) > 60 }
        assertTrue("the edge of the note to write is one line: $gaps", gaps >= 3)
    }

    @Test
    fun aNoteToWriteIsSaidToWrite() {
        acid = acid.copy(steps = acid.steps.toMutableList().also { it[2] = AcidStep(note = 0, gate = true) })
        TutoHints.active = true
        TutoHints.acid = mapOf(2 to AcidStep(note = 0, gate = true), 5 to AcidStep(note = 3, gate = true))
        show()
        fun state(step: Int) = compose.onNodeWithTag("acid_step_$step", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)
        assertEquals("en pointillé : à écrire", state(5))
        assertEquals("a written one", null, state(2))
    }

    private fun distance(a: Int, b: Int) = listOf(16, 8, 0).sumOf { kotlin.math.abs(((a shr it) and 255) - ((b shr it) and 255)) }

    /** V2-398: « Je trouve « Note de base » près du titre de la ligne. » */
    @Test
    fun theBaseNoteIsNearTheLinesTitle() {
        show()
        val root = compose.onNodeWithTag("acid_root", useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y
        val first = compose.onNodeWithTag("acid_step_0", useUnmergedTree = true).fetchSemanticsNode().positionInRoot.y
        assertTrue("« Note de base » at $root, under the cells at $first", root < first)
        assertEquals("said once", 1, texts().count { it == "Note de base" })
    }

    /** S-n11-8: « En mode Simple, « Touche une case pour la changer » dit vrai pendant le tuto de la 303. » */
    @Test
    fun whileACellIsToEmptyTheHelpSaysSo() {
        acid = acid.copy(steps = acid.steps.toMutableList().also { it[2] = AcidStep(note = 0, gate = true) })
        TutoHints.active = true
        TutoHints.acid = mapOf(5 to AcidStep(note = 3, gate = true))
        TutoAcidLine.erase = setOf(2)
        show(simple = true)
        assertFalse("it still says a touch changes any cell", says("Touche une case pour la changer."))
        assertTrue(texts().filter { "case" in it }.toString(), says("Touche une case barrée pour la vider, une autre pour la changer."))
    }

    @Test
    fun control_withNothingToEmptyTheHelpIsTheUsualOne() {
        show(simple = true)
        assertTrue(says("Touche une case pour la changer."))
    }

    /** S-n11-2: « Au chapitre 303, le cadre jaune entoure le bouton à toucher… » */
    @Test
    fun theRingIsOnTheButtonThatWritesTheLine() {
        TutoHints.active = true
        TutoHints.acid = mapOf(0 to AcidStep(note = 0, gate = true), 3 to AcidStep(note = 3, gate = true))
        TutoAcidLine.write = {}
        show(simple = true)
        TutoHints.arrivals++
        idle(1500)
        val ring = spots.labelledById().first { it.first == "acid_generate" }.second
        val button = compose.onNodeWithTag("acid_generate", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val cell = compose.onNodeWithTag("acid_step_0", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue("the ring $ring, the button $button", button.center.x in ring.left..ring.right && button.center.y in ring.top..ring.bottom)
        assertFalse("the ring $ring is on the cells $cell", cell.center.y in ring.top..ring.bottom)
    }

    /** S-n11-2 on a small screen: the page comes to the button that is ringed, whole. */
    @Test
    @Config(qualifiers = "w360dp-h400dp-port-xhdpi")
    fun theRingedButtonIsInSightOnASmallScreen() {
        TutoHints.active = true
        TutoHints.acid = mapOf(0 to AcidStep(note = 0, gate = true), 3 to AcidStep(note = 3, gate = true))
        TutoAcidLine.write = {}
        show(simple = true)
        TutoHints.arrivals++
        idle(1500)
        val node = compose.onNodeWithTag("acid_generate", useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("only ${node.boundsInRoot.height} of ${node.size.height} in sight", node.boundsInRoot.height >= node.size.height - 1)
    }
}
