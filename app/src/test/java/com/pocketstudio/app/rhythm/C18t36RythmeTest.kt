package com.pocketstudio.app.rhythm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-36: the drum screen's acceptance phrases (V1-144, 156, 214, 243, 244, 253 and VOISIN-63). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t36RythmeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun end() = TutoHints.reset()

    private var project by mutableStateOf(Project())
    private var now by mutableStateOf(4)
    private val touched = mutableListOf<Int>()

    private var playing by mutableStateOf(false)

    private fun screen(p: Project, playing: Boolean = false) {
        project = p
        this.playing = playing
        compose.setContent {
            PocketStudioTheme {
                RhythmScreen(project = project, transport = TransportUi(playing = this.playing, selectedPad = 0),
                    live = { LiveUi(currentStep = if (this.playing) now else -1) }, canUndo = false, canRedo = false,
                    actions = RhythmActions(
                        toggleStep = { touched += it },
                        cycleVelocity = { step -> touched += step; put(step) },
                    ))
            }
        }
        compose.waitForIdle()
    }

    private fun put(step: Int) {
        val lanes = project.drums.lanes.toMutableList()
        lanes[0] = lanes[0].copy(hits = lanes[0].hits + (step to Hit(1f)))
        project = project.copy(drums = project.drums.copy(lanes = lanes))
    }

    private fun drums(steps: Int, vararg hits: Pair<Int, Hit>) =
        DrumPattern(steps = steps, lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(*hits)) else DrumLane() })

    private fun strip(p: Project, change: (com.pocketstudio.model.Channel) -> com.pocketstudio.model.Channel): Project {
        val ch = Mixer.padChannel(0)
        return p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) change(c) else c }))
    }

    private fun count(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size

    /** What the node of [tag] and everything in it write or say. */
    private fun words(tag: String): List<String> = compose.onAllNodes(
        SemanticsMatcher("any") { true } and (hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag))), useUnmergedTree = true,
    ).fetchSemanticsNodes().flatMap { n ->
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
    }

    // ---- V1-144: « Je change seulement le volume et la place d'un pad : « FX » n'apparaît pas dessus. »

    @Test
    fun aPadsVolumeAndPlaceAreNoEffect() {
        screen(strip(Project()) { it.copy(volume = 0.5f, pan = 0.4f) })
        assertTrue("${words("pad_0")}", "FX" !in words("pad_0"))
    }

    @Test
    fun aPadsOwnEffectStillSaysFx() {
        screen(strip(Project()) { it.copy(sends = it.sends.map { 0.5f }) })
        assertTrue("${words("pad_0")}", "FX" in words("pad_0"))
    }

    // ---- V1-214: « Je coupe un pad : le mot « coupé » ou une icône barrée s'affiche dessus. »

    @Test
    fun aPadCutSaysSo() {
        screen(strip(Project()) { it.copy(mute = true) })
        assertEquals(1, count("pad_cut_badge"))
        assertTrue("${words("pad_0")}", "coupé" in words("pad_0"))
        assertTrue("another pad: ${words("pad_1")}", "coupé" !in words("pad_1"))
    }

    // ---- V1-156: « Je garde le doigt sur la case marquée « 2 » : le titre du panneau dit « Temps 2 ». »

    @Test
    fun theCellMarkedTwoOpensBeatTwo() {
        screen(Project(drums = drums(16, 4 to Hit(1f), 5 to Hit(1f))))
        assertTrue("the cell is marked 2", "2" in words("step_4"))
        compose.onNodeWithTag("step_4").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("${words("roll_menu")}", "Temps 2" in words("roll_menu"))
        compose.onNodeWithTag("roll_close").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("step_5").performScrollTo().performTouchInput { longClick() }
        compose.waitForIdle()
        assertTrue("a cell with no number: ${words("roll_menu")}", "Coup 6" in words("roll_menu"))
    }

    // ---- V1-253: « Je touche « Tous les pads » : les cases se touchent sans peine et davantage de lignes sont visibles. »

    @Test
    fun allPadsShowsMoreRowsOfTallerCells() {
        screen(Project())
        compose.onNodeWithTag("all_pads").performScrollTo().performClick()
        compose.waitForIdle()
        val density = compose.density.density
        val bottom = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom
        val rows = (0 until 16).map { compose.onNodeWithTag("cell_${it}_0", useUnmergedTree = true).fetchSemanticsNode() }
        val height = rows[0].size.height / density
        assertTrue("a cell is $height dp high", height >= 28f)
        val gap = (rows[1].positionInRoot.y - rows[0].positionInRoot.y - rows[0].size.height) / density
        assertTrue("$gap dp between two rows do nothing", gap <= 0.5f)
        val seen = rows.count { it.positionInRoot.y >= 0f && it.positionInRoot.y + it.size.height <= bottom }
        assertTrue("$seen rows of 16 on the screen", seen >= 12)
    }

    // ---- VOISIN-63: « Je garde le doigt sur une case pendant que la page tourne : la feuille s'ouvre sur la case que j'ai
    // touchée, et aucun coup n'apparaît ailleurs. »

    @Test
    fun aFingerHeldWhileThePageTurnsKeepsItsCell() {
        screen(Project(drums = drums(32, 0 to Hit(1f))), playing = true)
        compose.onNodeWithTag("step_0").performScrollTo()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("step_cells").performTouchInput { down(androidx.compose.ui.geometry.Offset(8f, 8f)) }
        compose.mainClock.advanceTimeBy(100)
        now = 20
        compose.mainClock.advanceTimeBy(200)
        assertEquals("the page stays under the finger", 1, count("step_0"))
        compose.mainClock.advanceTimeBy(600)
        compose.onNodeWithTag("step_cells").performTouchInput { up() }
        compose.mainClock.advanceTimeBy(300)
        assertEquals("no hit elsewhere", emptyList<Int>(), touched)
        assertEquals("the sheet opens", 1, count("roll_menu"))
        assertTrue("${words("roll_menu")}", "Temps 1" in words("roll_menu"))
        assertEquals("on the bar touched", 1, count("step_0"))
    }

    @Test
    fun aTouchWhileThePageTurnsPutsTheHitWhereItWas() {
        screen(Project(drums = drums(32)), playing = true)
        compose.onNodeWithTag("step_3").performScrollTo()
        val at = compose.onNodeWithTag("step_3").fetchSemanticsNode().positionInRoot - compose.onNodeWithTag("step_cells").fetchSemanticsNode().positionInRoot
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("step_cells").performTouchInput { down(at + androidx.compose.ui.geometry.Offset(8f, 8f)) }
        compose.mainClock.advanceTimeBy(50)
        now = 20
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithTag("step_cells").performTouchInput { up() }
        compose.mainClock.advanceTimeBy(300)
        assertEquals(listOf(3), touched)
    }

    /** The music stopped under the finger: the bar touched stays, though it is not the one chosen before. */
    @Test
    fun aTouchWhileTheMusicStopsPutsTheHitWhereItWas() {
        now = 20
        screen(Project(drums = drums(32)), playing = true)
        compose.onNodeWithTag("step_19").performScrollTo()
        val at = compose.onNodeWithTag("step_19").fetchSemanticsNode().positionInRoot - compose.onNodeWithTag("step_cells").fetchSemanticsNode().positionInRoot
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("step_cells").performTouchInput { down(at + androidx.compose.ui.geometry.Offset(8f, 8f)) }
        compose.mainClock.advanceTimeBy(50)
        playing = false
        compose.mainClock.advanceTimeBy(100)
        compose.onNodeWithTag("step_cells").performTouchInput { up() }
        compose.mainClock.advanceTimeBy(300)
        assertEquals(listOf(19), touched)
        assertEquals("on the bar touched", 1, count("step_19"))
    }

    /** The page follows the music again once the finger lifts without having touched a cell for good (a scroll). */
    @Test
    fun aGestureGivenUpLetsThePageFollowAgain() {
        screen(Project(drums = drums(32)), playing = true)
        compose.onNodeWithTag("step_0").performScrollTo()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("step_cells").performTouchInput { down(androidx.compose.ui.geometry.Offset(8f, 8f)) }
        compose.mainClock.advanceTimeBy(50)
        compose.onNodeWithTag("step_cells").performTouchInput { cancel() }
        now = 20
        compose.mainClock.advanceTimeBy(300)
        assertEquals("bar 2 follows the playhead", 1, count("step_16"))
    }

    // ---- V1-243 and V1-244: the pad's sheet

    private var picked = -1
    private var origins = 0
    private val kicks = listOf("Kick 2 · Kit", "Kick doux · Kit", "Kick rond · Pack")

    private fun sheet(p: Project) {
        compose.setContent {
            PocketStudioTheme {
                PadSheetContent(padSheetUi(p, 0, kicks), PadSheetActions(pickSound = { picked = it }, origin = { origins++ }), close = {})
            }
        }
        compose.waitForIdle()
    }

    private fun withSample(name: String) = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample(file = "a.wav", name = name)) else l }))
    }

    /** The tags of the sound tiles said chosen. */
    private fun ticked(): List<String> = compose.onAllNodes(SemanticsMatcher("sound tile") {
        it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("pad_sound_") == true && it.config.getOrNull(SemanticsProperties.Selected) == true
    }).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag] }

    /** « J'ouvre la fiche d'un pad : le son qu'il joue est coché dans la liste. » */
    @Test
    fun thePadsOwnSoundIsTicked() {
        sheet(Project())
        assertEquals(listOf("pad_sound_origin"), ticked())
    }

    @Test
    fun aSoundOfTheListIsTicked() {
        sheet(withSample("Kick doux"))
        assertEquals(listOf("pad_sound_1"), ticked())
        compose.onNodeWithTag("pad_sound_origin").performClick()
        assertEquals("the way back to the kit's sound stays", 1, origins)
    }

    @Test
    fun aSoundFromElsewhereIsInTheListAndTicked() {
        sheet(withSample("Ma casserole"))
        assertEquals(listOf("pad_sound_current"), ticked())
        assertTrue("${words("pad_sound_current")}", words("pad_sound_current").any { it == "Ma casserole" })
    }

    /** « Le son d'un pad porte le même nom dans la grille, dans sa fiche et dans la liste. » */
    @Test
    fun theSheetsListSaysThePadsName() {
        sheet(Project())
        val name = padName(Project(), 0)
        assertTrue("${words("pad_sound_origin")}", name in words("pad_sound_origin"))
    }

    @Test
    fun theSoundCardSaysThePadsName() {
        screen(Project())
        assertEquals(listOf(padName(Project(), 0)), words("pad_sound_name"))
    }
}
