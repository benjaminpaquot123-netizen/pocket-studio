package com.pocketstudio.app.session

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.partIntentRefused
import com.pocketstudio.app.ui.StructureSwitch
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T18-09: what the timeline says and leaves in view. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class T1809LigneDuTempsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun forget() { partIntentRefused = null }

    private val rows = listOf(
        TimelineRow(SongPart.DRUMS, "Batterie", Color.Blue), TimelineRow(SongPart.ACID, "Acide", Color.Green),
        TimelineRow("t0", "Synthé", Color.Red), TimelineRow("t1", "Basse", Color.Yellow), TimelineRow("t2", "Nappe", Color.Magenta),
    )

    private fun song(parts: Int = 2) = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1)
        .let { p -> p.copy(song = List(parts) { SongPart(it % 2, 1) }).sanitized() }

    private fun render(p: Project = song(), height: Int = 560, actions: TimelineActions = TimelineActions(), shownRows: List<TimelineRow> = rows, lanes: List<TimelineLane> = emptyList()) = compose.setContent {
        var loop by remember { mutableStateOf<IntRange?>(null) }
        PocketStudioTheme {
            Box(Modifier.fillMaxWidth().height(height.dp)) {
                TimelineScreen(
                    TimelineUi(p, rows = shownRows, lanes = lanes, loop = loop),
                    TimelineActions(setLoop = { loop = it }, partIntent = actions.partIntent, movePart = actions.movePart, togglePartTrack = actions.togglePartTrack),
                    barDp = 40.dp, embedded = true, lead = { StructureSwitch(parts = false) {} }, expand = {},
                )
            }
        }
    }

    private fun shot(name: String) = compose.onAllNodes(isRoot()).onFirst().captureRoboImage("screenshots/$name.png")

    private fun shown(text: String) = compose.onAllNodes(hasText(text, substring = true)).fetchSemanticsNodes().isNotEmpty()

    /** V2-031: « J'allume la boucle : une phrase dit comment choisir au doigt les mesures à faire tourner. » */
    @Test
    fun theLoopTurnedOnSaysHowToChooseItsBars() {
        render()
        assertTrue("nothing said before", !shown("sur les mesures, boucler"))
        compose.onNodeWithTag("timeline_loop").performClick()
        compose.waitForIdle()
        shot("t1809-boucle")
        assertTrue("how to choose the bars", shown("sur les mesures, boucler"))
        compose.onNodeWithTag("timeline_loop").performClick()
        compose.waitForIdle()
        assertTrue("the loop off, the line goes", !shown("sur les mesures, boucler"))
    }

    /** V2-147: « Je glisse un bloc de la ligne du temps : une phrase me dit où le déplacer. » */
    private fun slide(hold: Boolean, touched: MutableList<Int> = mutableListOf()) {
        render(actions = TimelineActions(togglePartTrack = { i, _ -> touched += i }))
        compose.onNodeWithTag("timeline_grid").performTouchInput {
            down(Offset(20.dp.toPx(), 20.dp.toPx()))
            if (hold) advanceEventTime(900)
            repeat(6) { moveBy(Offset(12.dp.toPx(), 0f)) }
            up()
        }
        compose.waitForIdle()
    }

    @Test
    fun aBlockHeldThenSlidSaysWhereToMoveIt() {
        slide(hold = true)
        shot("t1809-glisse")
        assertTrue("where to move it", shown("sur un drapeau, déplacer la partie"))
        assertEquals("the menu gave way", 0, compose.onAllNodesWithTag("tl_open").fetchSemanticsNodes().size)
    }

    @Test
    fun aBlockSlidWithNothingToScrollSaysWhereToMoveIt() {
        slide(hold = false)
        assertTrue("where to move it", shown("sur un drapeau, déplacer la partie"))
    }

    private fun slideLongSong() {
        render(song(40))
        compose.onNodeWithTag("timeline_grid").performTouchInput {
            down(Offset(200.dp.toPx(), 20.dp.toPx()))
            repeat(6) { moveBy(Offset(-12.dp.toPx(), 0f)) }
            up()
        }
        compose.waitForIdle()
    }

    /** V2-147: on a long song the same slide scrolls: where to move a part is said the first time. */
    @Test
    fun theFirstSlideOfALongSongSaysItToo() {
        timelineScrollSaid = false
        slideLongSong()
        assertTrue("the first scroll says it", shown("sur un drapeau, déplacer la partie"))
    }

    @Test
    fun control_slidingALongSongOnlyScrolls() {
        timelineScrollSaid = true
        slideLongSong()
        assertTrue("a scroll says nothing more", !shown("sur un drapeau, déplacer la partie"))
    }

    /** V2-153: « J'ouvre la ligne du temps avec le Guide : je vois au moins trois pistes sans bouton posé dessus. » */
    @Test
    fun aShortTimelineKeepsThreeTracksFreeOfButtons() {
        render(height = WITH_GUIDE_DP)
        shot("t1809-guide")
        val bottom = WITH_GUIDE_DP.dp
        val buttons = listOf("timeline_zoom_in", "timeline_zoom_out", "timeline_fit").map { compose.onNodeWithTag(it).getUnclippedBoundsInRoot() }
        val free = rows.count { r ->
            val b = compose.onNode(hasTestTag("timeline_header_${r.key}")).getUnclippedBoundsInRoot()
            b.bottom <= bottom && buttons.none { z -> z.top < b.bottom && z.bottom > b.top }
        }
        assertTrue("$free tracks free of the buttons ($buttons)", free >= 3)
    }

    /** V2-153, three tracks in all on a tall grid: they stop above the zoom instead of stretching under it. */
    @Test
    fun threeTracksStayAboveTheZoom() {
        render(height = 420, shownRows = rows.take(3))
        val top = compose.onNodeWithTag("timeline_zoom_in").getUnclippedBoundsInRoot().top
        val last = compose.onNodeWithTag("timeline_header_${rows[2].key}").getUnclippedBoundsInRoot()
        assertTrue("the third track (${last.bottom}) ends above the zoom ($top)", last.bottom <= top)
    }

    /** V2-153 with a curve open under the first track, or « Pistes hautes »: the zoom stays off the first three. */
    private fun threeFree(height: Int, shownRows: List<TimelineRow>, lanes: List<TimelineLane> = emptyList(), tall: Boolean = false) {
        render(height = height, shownRows = shownRows, lanes = lanes)
        if (tall) {
            compose.onNodeWithTag("timeline_height").performScrollTo().performClick()
            compose.waitForIdle()
        }
        val zoom = compose.onNodeWithTag("timeline_zoom_in").getUnclippedBoundsInRoot()
        val third = compose.onNodeWithTag("timeline_header_${shownRows[2].key}").getUnclippedBoundsInRoot()
        assertTrue("the third track (${third.top} to ${third.bottom}) is off the zoom ($zoom)", third.bottom <= zoom.top || zoom.bottom <= third.top)
    }

    private val curve = listOf(TimelineLane(0, SongPart.DRUMS, "Volume"))

    @Test
    fun aCurveOpenKeepsThreeTracksFree() = threeFree(370, rows.take(3), curve)

    @Test
    fun aCurveOpenOnALongerListKeepsThreeTracksFree() = threeFree(420, rows, curve)

    @Test
    fun tallTracksKeepThreeFree() = threeFree(420, rows.take(3), tall = true)

    @Test
    fun tallTracksOnATallGridKeepThreeFree() = threeFree(560, rows, tall = true)

    /** The rest of C18T-54: a « Montée avant » refused leaves the sheet on its part. */
    private fun buildUp(refused: Boolean): Boolean {
        render(actions = TimelineActions(partIntent = { _, _ -> if (refused) partIntentRefused = "Arrête d'abord l'enregistrement." }))
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(60.dp.toPx(), 12.dp.toPx())) }
        compose.waitForIdle()
        assertTrue("the second part's sheet is open", shown("Partie 2 ·"))
        compose.onNodeWithTag("part_buildup_4").performScrollTo().performClick()
        compose.waitForIdle()
        return shown("Partie 2 ·")
    }

    @Test
    fun aRefusedBuildUpKeepsTheSheetOnItsPart() = assertTrue("the sheet went to another part", buildUp(refused = true))

    @Test
    fun control_aBuildUpMadeFollowsItsPart() = assertTrue("the sheet follows its part one place on", !buildUp(refused = false))

    /** V2-077: « Je change un accord du refrain : l'appli nomme les parties qui gardent leurs anciens accords. » */
    @Test
    fun aChordChangedNamesThePartsThatKeepTheirs() {
        val chords = NoteClip(64, (0 until 4).flatMap { bar -> listOf(60, 64, 67).map { Note(bar * 384, 96, it) } })
        val base = Project(harmony = Harmony(0, Scale.Major), synthNotes = chords, synthFollowChords = true)
        val p = base.copy(
            scenes = listOf(Scene(label = "Couplet", synthNotes = chords), Scene(label = "Refrain", synthNotes = chords), Scene(label = "Pont", synthNotes = chords)),
            song = listOf(SongPart(0), SongPart(1), SongPart(2)),
        )
        val before = songChordsUi(p, null, english = false)
        val after = songChordsUi(p, RhythmViewModel.ChordTry(mapOf(1 to listOf(3, 0, 0, 0))), english = false)
        var ui by mutableStateOf(before)
        compose.setContent { PocketStudioTheme { SongChordsContent(ui, SongChordsActions()) } }
        assertTrue("nothing said before a change", !shown("anciens accords"))
        ui = after
        compose.waitForIdle()
        shot("t1809-accords")
        assertTrue("the two others are named", shown("anciens accords : A · Couplet, C · Pont"))
        ui = songChordsUi(p, RhythmViewModel.ChordTry((0..2).associateWith { listOf(3, 0, 0, 0) }), english = false)
        compose.waitForIdle()
        assertTrue("all changed: nobody keeps anything", !shown("anciens accords"))
    }

    private companion object {
        /** A timeline cut short by the Guide, just enough for its bar, its ruler and four tracks. */
        const val WITH_GUIDE_DP = 330
    }
}
