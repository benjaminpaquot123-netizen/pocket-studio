package com.pocketstudio.app.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.insertSongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.ui.PocketStudioTheme
import kotlin.math.abs
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V1-188: « J'ajoute une partie : la liste « Ajouter » reste à la même hauteur. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T1808AddListTest {
    @get:Rule val compose = createComposeRule()

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top

    /** Nine parts to add from (rows of buttons), « Refrain » and « Refrain 2 » folding into one row. */
    private fun show(song: List<SongPart>, chords: Boolean) = compose.setContent {
        var p by remember {
            var q = t1808Project(song)
            for (i in 3..8) q = q.copySceneTo(i).renameScene(i, "Une partie au nom long $i")
            mutableStateOf(q.copy(song = song).sanitized())
        }
        PocketStudioTheme {
            SessionScreen(
                SessionScreenUi(
                    scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                    chords = if (chords) p.song.map { p.sceneTitle(it.scene) to listOf("Am", "F", "C", "G") }.distinct() else emptyList(),
                    sheetOf = { partSheetUi(p, it) }, project = { p },
                ),
                SessionActions(addPart = { s -> p = p.insertSongPart(p.song.size, s) }),
                arrangeOnly = true,
            )
        }
    }

    private fun addsKeepThePlace(song: List<SongPart>, adds: List<Int>, chords: Boolean = true) {
        show(song, chords)
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val moves = adds.mapIndexedNotNull { round, scene ->
            val button = "add_part_$scene"
            compose.onNodeWithTag(button).performScrollTo()
            compose.waitForIdle()
            val before = top(button)
            compose.onNodeWithTag(button).performClick()
            compose.mainClock.advanceTimeBy(1_000)
            compose.waitForIdle()
            val after = top(button)
            if (abs(after - before) > 2f) "add ${round + 1} ($button): $before -> $after px of ${screen.height}" else null
        }
        assertTrue("the list jumped:\n" + moves.joinToString("\n"), moves.isEmpty())
    }

    /** A simple part, a second « Refrain » that folds with the first, a third, another part after them. */
    private val adds = listOf(0, 1, 2, 1, 3, 3, 8, 0)

    @Test @Config(qualifiers = "w360dp-h780dp")
    fun onAPhone() = addsKeepThePlace(listOf(SongPart(0), SongPart(1)), adds)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 1.3f)
    fun onASmallPhoneWithBigText() = addsKeepThePlace(listOf(SongPart(0), SongPart(1)), adds)

    @Test @Config(qualifiers = "w360dp-h780dp")
    fun fromAnEmptySong() = addsKeepThePlace(emptyList(), adds)

    @Test @Config(qualifiers = "w411dp-h891dp")
    fun inALongSong() = addsKeepThePlace(List(12) { SongPart(it % 2) }, adds, chords = false)

    @Test @Config(qualifiers = "w800dp-h1280dp")
    fun onATablet() = addsKeepThePlace(listOf(SongPart(0), SongPart(1)), adds)
}
