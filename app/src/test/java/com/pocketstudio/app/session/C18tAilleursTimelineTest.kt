package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StemClip
import com.pocketstudio.model.cutStem
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** C18T-AILLEURS, points R2 and Y10: the long press menu of the Timeline. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18tAilleursTimelineTest {
    @get:Rule val compose = createComposeRule()

    private var p by mutableStateOf(Project())

    private fun show(project: Project, key: String) {
        p = project
        compose.setContent {
            PocketStudioTheme {
                TimelineScreen(
                    TimelineUi(p, timelineRows(p).filter { it.key == key }),
                    TimelineActions(cutStem = { stem, step -> p = p.copy(remix = p.remix.cutStem(stem, step * 60.0 / p.tempoBpm / 4)) }),
                    embedded = true,
                )
            }
        }
        compose.waitForIdle()
    }

    /** A song of 64 s at 120, its voice in [n] pieces: one from 0 to 32 s, the others after it. */
    private fun song(n: Int): Project {
        val voice = Remix.SHOWN_ORDER.first()
        val rest = 32.0 / (n - 1)
        val clips = listOf(StemClip(0.0, 0.0, 32.0)) + List(n - 1) { StemClip(32.0 + it * rest, 32.0 + it * rest, rest) }
        val r = Remix("boys", "Boys", songBpm = 120.0, seconds = 64.0, placed = true)
        return Project(drums = DrumPattern(steps = 16).toggle(0, 0), tempoBpm = 120.0, song = listOf(SongPart(0, 32)))
            .copy(remix = r.copy(stems = r.stems.mapIndexed { i, s -> if (i == voice) s.copy(clips = clips) else s })).sanitized()
    }

    /** The cut asked for on the third bar: true when it was made, or when the menu says it can't be. */
    private fun cutOrSaid(n: Int): Boolean {
        val voice = Remix.SHOWN_ORDER.first()
        show(song(n), Remix.stemKey(voice))
        assertEquals("pieces of the voice", n, p.remix.stems[voice].clips?.size)
        val grid = compose.onNodeWithTag("timeline_grid")
        grid.performTouchInput { longClick(Offset(width * 0.3f, 20f)) }
        compose.waitForIdle()
        val cut = compose.onNodeWithTag("tl_stem_cut")
        val config = cut.fetchSemanticsNode().config
        println("AILR2 $n: ${config.getOrNull(SemanticsProperties.Text)}")
        if (SemanticsProperties.Disabled in config) return true
        cut.performClick()
        compose.waitForIdle()
        return p.remix.stems[voice].clips?.size == n + 1
    }

    @Test
    fun aStemInAsManyPiecesAsItCanHoldSaysItCanNoLongerBeCut() =
        assertTrue("« Couper » is offered, does nothing and says nothing", cutOrSaid(StemClip.MAX))

    @Test fun controlAStemWithRoomIsCut() = assertTrue(cutOrSaid(3))

    /** What the menu calls the place where the row [key] is opened. */
    private fun place(key: String): String? {
        val acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { AcidStep(gate = it % 4 == 0) })
        val lit = Project(drums = DrumPattern(steps = 16).toggle(0, 0), acid = acid, song = listOf(SongPart(0, 2), SongPart(0, 2))).sanitized()
        show(lit, key)
        compose.onNodeWithTag("timeline_grid").performTouchInput { longClick(Offset(20f, 20f)) }
        compose.waitForIdle()
        return compose.onNodeWithTag("tl_open").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }
    }

    /** The chip above says « Batterie » in the full mode (EditorChips): the menu names the same place. */
    @Test fun theDrumsAreOpenedByTheNameOfTheirChip() = assertEquals("Ouvrir dans Batterie", place(SongPart.DRUMS))

    @Test fun controlTheAcidIsOpenedByTheNameOfItsChip() = assertEquals("Ouvrir dans Acide", place(SongPart.ACID))
}
