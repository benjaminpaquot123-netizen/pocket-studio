package com.pocketstudio.app.rhythm

import androidx.activity.ComponentActivity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.fillAtEnd
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-DOUTES: the suspicions of the « rythme » zone seen on a screen (S08, S15, S22, S23, S29). A red one is a
 * confirmed defect; each `control…` shows the same check telling right from wrong.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp")
class C18tDoutesEcransTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private var harness: AppHarness? = null

    @After
    fun end() {
        NativeEngine.sink = null
        harness?.finish()
    }

    // --- S08: « Tous les pads », a cell past the drums' loop ---------------------------------------------

    /** The steps written by a touch on the kick's cell [step], in a bar of 16 steps whose drums loop on 8. */
    private fun touchAllPads(step: Int): List<Int> {
        val asked = ArrayList<Int>()
        val p = Project(drums = DrumPattern().withSteps(8))
        assertEquals(8, p.drums.steps)
        compose.setContent {
            PocketStudioTheme { AllPadsGrid(p, bar = 0, currentStep = -1, actions = RhythmActions(toggleHit = { _, s -> asked += s })) }
        }
        compose.onNodeWithTag("cell_0_$step").performClick()
        compose.waitForIdle()
        return asked
    }

    @Test
    fun s08_aCellPastTheLoopIsNotTouched() = assertEquals("a hit nobody will hear was asked for", emptyList<Int>(), touchAllPads(12))

    @Test
    fun controlS08_aCellOfTheLoopIsTouched() = assertEquals(listOf(4), touchAllPads(4))

    // --- S15: « Vider · Mesure N » under the finger ------------------------------------------------------

    /** The bars left with hits once the button read « Mesure 1 » was pressed; the music goes to [stepAtLift] before the finger lifts. */
    private fun emptyUnderTheFinger(stepAtLift: Int): Set<Int> {
        var drums = DrumPattern().withSteps(32)
        (0 until 32 step 2).forEach { drums = drums.toggle(2, it) }
        var project by mutableStateOf(Project(drums = drums))
        var step by mutableStateOf(14)
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(
                    project = project, transport = TransportUi(playing = true, selectedPad = 2), live = { LiveUi(currentStep = step, absoluteStep = step) },
                    canUndo = true, canRedo = false,
                    actions = RhythmActions(paintStep = { s, on -> project = project.copy(drums = project.drums.setHit(2, s, on)) }),
                )
            }
        }
        compose.onNodeWithTag("clear_bar").performScrollTo()
        compose.waitForIdle()
        val read = compose.onAllNodesWithTag("clear_bar").fetchSemanticsNodes().single().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString()
        assertTrue("the button read: $read", "1" in read)
        compose.onNodeWithTag("clear_bar").performTouchInput { down(center) }
        step = stepAtLift
        compose.waitForIdle()
        compose.onNodeWithTag("clear_bar").performTouchInput { up() }
        compose.waitForIdle()
        return project.drums.lanes[2].hits.keys.map { it / 16 }.toSet()
    }

    @Test
    fun s15_theBarReadUnderTheFingerIsTheOneEmptied() = assertTrue("bar 1 was read, bar 2 was emptied", 1 in emptyUnderTheFinger(stepAtLift = 17))

    @Test
    fun controlS15_theMusicStillInTheBarEmptiesIt() = assertEquals(setOf(1), emptyUnderTheFinger(stepAtLift = 15))

    // --- S23: a volume that follows a curve, in the Mode simple ------------------------------------------

    /** All that the Simple's Mix says, and the messages after « ↺ Tout à zéro ». */
    private fun simpleMixWords(curve: Boolean): Set<String> {
        val h = AppHarness(compose).also { harness = it }
        h.start(simple = true)
        val vm = h.vm
        compose.runOnIdle {
            vm.session.edit { p ->
                p.copy(
                    mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == 0) c.copy(volume = 0.31f) else c }),
                    automation = if (!curve) emptyList() else listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), values = List(AutomationLane.STEPS) { 0.2f })),
                ).sanitized()
            }
        }
        assertEquals("the curve is in the project", curve, vm.project.value.automation.isNotEmpty())
        h.awaitTag("tab_simple_Mix")
        compose.onAllNodesWithTag("tab_simple_Mix", useUnmergedTree = true)[0].performClick()
        compose.waitForIdle()
        compose.runOnIdle { vm.resetMixLevels() }
        compose.waitForIdle()
        assertNotEquals("the fader went back", 0.31f, vm.project.value.mixer.channels[0].volume)
        val nodes = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        val said = nodes.flatMap { n ->
            n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty() +
                listOfNotNull(n.config.getOrNull(SemanticsProperties.StateDescription))
        }.toSet() + listOfNotNull(vm.done.value, vm.notice.value)
        return said
    }

    @Test
    fun s23_theSimpleMixSaysThatACurveMovesTheVolume() {
        val said = simpleMixWords(curve = true)
        assertTrue("nothing tells the volume follows a curve: $said", said.any { "courbe" in it.lowercase() || "tout seul" in it.lowercase() })
    }

    @Test
    fun controlS23_theMixWordsAreRead() {
        val said = simpleMixWords(curve = false)
        assertTrue("$said", said.any { "Batterie" in it } && said.any { "Volumes remis" in it })
        assertTrue("no curve, no word of one", said.none { "courbe" in it.lowercase() })
    }

    // --- S29: the play marks of a pad with its own loop, and of the Notes, after a cut ----------------------

    /** The cells of the pad's own loop (10 steps, a hit on each) lit when the engine says [live]. */
    private fun litCells(live: LiveUi): List<Int> {
        var drums = DrumPattern().withSteps(64)
        (0 until 10).forEach { drums = drums.toggle(2, it) }
        drums = drums.copy(lanes = drums.lanes.mapIndexed { i, l -> if (i == 2) l.copy(length = 10) else l })
        var now by mutableStateOf(LiveUi())
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = Project(drums = drums), transport = TransportUi(playing = true, selectedPad = 2), live = { now }, canUndo = true, canRedo = false, actions = RhythmActions())
            }
        }
        // The page of the pad's loop is held (else it follows the pattern's bar).
        compose.onNodeWithTag("drum_page_0").performScrollTo().performClick()
        compose.onNodeWithTag("step_0").performScrollTo()
        compose.waitForIdle()
        fun look() = compose.onRoot().captureToImage().toPixelMap().let { m ->
            // The boxes read at each look: the page may have moved under them.
            (0 until 10).map { compose.onNodeWithTag("step_$it").fetchSemanticsNode().boundsInRoot }.map { b ->
                assertTrue("the cell is on the screen: $b", b.width > 8 && b.bottom < m.height)
                val mid = b.center.y.toInt()
                (b.left.toInt() + 1 until b.right.toInt() - 1 step 2).map { m[it, mid] }
            }
        }
        val before = look()
        now = live
        compose.waitForIdle()
        val after = look()
        return (0 until 10).filter { before[it] != after[it] }
    }

    /** The drums began three bars before the part (cut there): the engine plays step 50 of the drums, 50 % 10 of the pad's loop (Engine.cpp, laneStepOf). */
    @Test
    fun s29_afterACutThePadsOwnLoopLightsTheHitHeard() = assertEquals(listOf(50 % 10), litCells(LiveUi(currentStep = 50, absoluteStep = 2)))

    @Test
    fun controlS29_withoutACutTheHitHeardIsLit() = assertEquals(listOf(4), litCells(LiveUi(currentStep = 14, absoluteStep = 14)))

    /** Where the Notes' play line stands: the columns that change, at [step] of the part [index] of a loop of 4 bars cut by its fill. */
    private fun playLine(vararg at: Pair<Int, Int>): List<Int> {
        val h = AppHarness(compose).also { harness = it }
        h.start()
        val vm = h.vm
        NativeEngine.sink = BenchEngine()
        compose.runOnIdle {
            vm.session.edit { p ->
                val clip = NoteClip(steps = 64, notes = listOf(Note(0, 24, 60)))
                p.copy(drums = p.drums.withSteps(64), synthNotes = clip, song = listOf(SongPart(0, bars = 4))).sanitized().fillAtEnd(0)
            }
        }
        val p = vm.project.value
        assertEquals("the notes carry on at their fourth bar", listOf(0, 3), p.song.map { it.fromBars(SongPart.inst(p.instrumentTracks.first().id)) })
        for (tag in listOf("tab_Sons", "track_${h.trackId("Lead")}", "track_${p.instrumentTracks.first().id}", "mode_notes")) {
            h.awaitTag(tag)
            if (tag != "tab_Sons") compose.onNodeWithTag(tag).performScrollTo()
            compose.onNodeWithTag(tag).performClick()
            compose.waitForIdle()
        }
        h.awaitTag("piano_roll")
        compose.runOnIdle { vm.toggleSong(); assertTrue("the song plays", vm.transport.value.playing) }
        val live = RhythmViewModel::class.java.getDeclaredField("_live").apply { isAccessible = true }.get(vm)
        fun show(l: LiveUi) {
            @Suppress("UNCHECKED_CAST")
            compose.runOnIdle { (live as MutableStateFlow<LiveUi>).value = l }
            compose.waitForIdle()
        }
        compose.onNodeWithTag("piano_roll", useUnmergedTree = true).performScrollTo()
        fun row() = compose.onNodeWithTag("piano_roll", useUnmergedTree = true).captureToImage().toPixelMap().let { m -> (0 until m.width).map { x -> m[x, m.height / 3] } }
        show(LiveUi())
        val rest = row()
        return at.map { (index, step) ->
            compose.runOnIdle {
                val start = index * 48
                vm.songPartSwappedForTest(index, IntArray(LiveSlots.COUNT * 3) { k ->
                    when (k % 3) { 0 -> LiveSlots.ROW_TAG; 1 -> LiveSlots.NO_LAUNCH; else -> start - p.song[index].fromBars(LiveSlots.key(k / 3)) * p.stepsPerBar }
                })
            }
            show(LiveUi(currentStep = step, absoluteStep = step, songStep = index * 48 + step))
            row().let { now -> now.indices.firstOrNull { now[it] != rest[it] } ?: -1 }
        }
    }

    @Test
    fun s29_overTheFillTheNotesLineStandsOnTheBarHeard() {
        // Bar 4 of the loop, its third step: step 50 of the clip, whichever part plays it.
        val (first, fill) = playLine(0 to 2, 1 to 2)
        assertTrue("the line is drawn", first >= 0)
        assertNotEquals("the fourth bar is heard, the line stands on the first", first, fill)
    }

    @Test
    fun controlS29_theNotesLineFollowsTheStep() {
        val (one, two) = playLine(0 to 2, 0 to 8)
        assertTrue("$one $two", one >= 0 && two > one)
    }
}
