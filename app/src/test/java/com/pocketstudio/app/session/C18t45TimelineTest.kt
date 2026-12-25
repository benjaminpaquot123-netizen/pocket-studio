package com.pocketstudio.app.session

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.pocketstudio.model.Scene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: the timeline under quick fingers, and what its help says. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t45TimelineTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val cut = mutableListOf<Pair<Int, String>>()
    private val opened = mutableListOf<Pair<Int, String>>()
    private val played = mutableListOf<Int>()

    private fun show(embedded: Boolean = true) {
        val p = Project(drums = DrumPattern(steps = 16).toggle(0, 0), song = listOf(SongPart(0, 4), SongPart(0, 4))).sanitized()
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, timelineRows(p)),
                    TimelineActions(
                        togglePartTrack = { i, k -> cut += i to k },
                        openEditor = { i, k -> opened += i to k },
                        playPart = { played += it },
                    ),
                    embedded = embedded,
                )
            }
        }
        compose.waitForIdle()
    }

    /** Two tracks cut one after the other, fast: two clips touched once each, not one clip touched twice. */
    @Test
    fun twoClipsTouchedFastAreBothCut() {
        show()
        // One touch alone first: a touch on a clip cuts it (the control).
        compose.onNodeWithTag("timeline_grid").performTouchInput { click(Offset(20f, 20f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertEquals("the control: one touch cuts", 1, cut.size)
        cut.clear()
        compose.onNodeWithTag("timeline_grid").performTouchInput {
            click(Offset(20f, 20f))
            advanceEventTime(120)
            click(Offset(width * 0.8f, 20f))
        }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertTrue("two clips far apart opened an editor: $opened, cut: $cut", opened.isEmpty() && cut.size == 2)
    }

    /** A touch on a part's flag opens its sheet and plays nothing (P-g8): the help must say so. */
    @Test
    fun theHelpSaysWhatATouchOnAFlagDoes() {
        show(embedded = false)
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 8f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        assertEquals("the flag plays nothing", emptyList<Int>(), played)
        androidx.test.espresso.Espresso.pressBack()
        compose.waitForIdle()
        compose.onNodeWithTag("timeline_help").performScrollTo().performClick()
        compose.waitForIdle()
        val lines = compose.onAllNodes(hasAnyAncestor(hasTestTag("timeline_help_text")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().map { n -> n.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text } }
        assertTrue("nothing in the help about touching a flag: $lines", lines.any { "drapeau" in it && ("Toucher" in it || "touche" in it.lowercase()) && !it.startsWith("• Appui long") })
    }

    // ---- V1-054: « Je touche « Monter » une fois : la partie passe devant sa voisine entière, sans la couper. » (a flag's sheet)

    @Test
    fun aFlagsSheetMovesPastTheWholeNeighbour() {
        val all = listOf("Intro", "Intro 2", "Couplet").mapIndexed { i, l -> Scene(name = Scene.NAMES[i], label = l, drums = DrumPattern(steps = 16)) }
        var p by mutableStateOf(Project(scenes = all, song = List(3) { SongPart(it, 4) }).sanitized())
        val moves = mutableListOf<Pair<Int, Int>>()
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(TimelineUi(p, timelineRows(p)), TimelineActions(movePart = { a, b ->
                    moves += a to b
                    p = p.copy(song = p.song.toMutableList().apply { add(b, removeAt(a)) })
                }))
            }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 8f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        // The first piece of « Intro » goes down inside its own part, then past « Couplet »: the sheet stays on it.
        compose.onNodeWithTag("part_down_0").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_down_1").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("part_up_2").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(0 to 1, 1 to 2, 2 to 1), moves)
    }

    @Test
    fun aFlagsSheetNeverCutsTheNeighbour() {
        val all = listOf("Intro", "Intro 2", "Couplet").mapIndexed { i, l -> Scene(name = Scene.NAMES[i], label = l, drums = DrumPattern(steps = 16)) }
        val p = Project(scenes = all, song = List(3) { SongPart(it, 4) }).sanitized()
        val moves = mutableListOf<Pair<Int, Int>>()
        timelinePartMore(p, 2, TimelineActions(movePart = { a, b -> moves += a to b }), rename = null).moveUp!!()
        assertEquals(listOf(2 to 0), moves)
    }

    // ---- V1-209: a clip's menu says the same number as its part's sheet and row.

    @Test
    fun aClipsMenuSaysItsPartsNumber() {
        val all = List(18) { Scene(name = Scene.NAMES[it], label = if (it == 17) "" else "Couplet", drums = DrumPattern(steps = 16).toggle(0, 0)) }
        val p = Project(scenes = all, song = listOf(SongPart(0, 4), SongPart(17, 4))).sanitized()
        compose.setContent { PocketStudioTheme { TimelineScreen(TimelineUi(p, timelineRows(p)), TimelineActions(), embedded = true) } }
        compose.waitForIdle()
        compose.onNodeWithTag("timeline_grid").performTouchInput { longClick(Offset(width * 0.8f, 20f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
        val heads = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }.filter { Regex("""Partie \d+ · .*""").matches(it) }
        assertTrue("$heads", heads.isNotEmpty() && heads.all { it.startsWith("Partie 18 · ") })
    }
}
