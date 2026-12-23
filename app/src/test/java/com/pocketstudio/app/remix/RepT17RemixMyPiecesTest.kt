package com.pocketstudio.app.remix

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.session.SessionActions
import com.pocketstudio.app.session.SessionScreen
import com.pocketstudio.app.session.SessionScreenUi
import com.pocketstudio.app.session.TimelineActions
import com.pocketstudio.app.session.TimelineRow
import com.pocketstudio.app.session.TimelineScreen
import com.pocketstudio.app.session.TimelineUi
import com.pocketstudio.app.ui.StructureSwitch
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** T17-104: « Le bouton flottant « Mes bouts » ne couvre aucun mot ni bouton ». */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-xxhdpi")
class RepT17RemixMyPiecesTest {
    @get:Rule val compose = createComposeRule()
    @get:Rule val tmp = TemporaryFolder()

    private fun open(pro: Boolean) {
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1)
            .let { it.copy(song = List(14) { i -> SongPart(i % 2, 1) }).sanitized() }
        val board = WorkshopTestKit.ShelfBoard(tmp.newFolder("shelf"))
        WorkshopTestKit.seed(board.store, "a", "Chanson A", 2)
        val set = WorkshopTestKit.song(tmp.newFolder("stems"), "a", "Chanson A")
        compose.setContent {
            PocketStudioTheme {
                MyPiecesHost(board, listOf(set), onGo = {}) {
                    if (pro) TimelineScreen(
                        TimelineUi(p, rows = List(9) { TimelineRow(SongPart.DRUMS, "Batterie $it", Color.Blue) }.take(1)), TimelineActions(), barDp = 40.dp,
                        embedded = true, lead = { StructureSwitch(parts = false) {} }, expand = {},
                    ) else SessionScreen(
                        SessionScreenUi(scenes = p.scenes, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0),
                        SessionActions(), simple = true,
                    )
                }
            }
        }
        compose.waitForIdle()
    }

    private fun SemanticsNode.within(tag: String): Boolean =
        config.getOrNull(SemanticsProperties.TestTag) == tag || (parent?.within(tag) ?: false)

    private fun nothingUnderTheButton(shot: String) {
        compose.onRoot().captureRoboImage("build/rep-t17-remix/$shot.png")
        val button: Rect = compose.onNode(hasTestTag("my_pieces"), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val said = SemanticsMatcher("a word or a button") {
            it.config.contains(SemanticsProperties.Text) || it.config.contains(SemanticsActions.OnClick) || it.config.contains(SemanticsProperties.ContentDescription)
        }
        val covered = compose.onAllNodes(said, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { !it.within("my_pieces") && it.boundsInRoot.let { b -> b.width > 0 && b.height > 0 && b.overlaps(button) } }
            .map { "${it.config.getOrNull(SemanticsProperties.TestTag)} ${it.config.getOrNull(SemanticsProperties.Text)}" }
        assertTrue("under « Mes bouts »: $covered", covered.isEmpty())
    }

    @Test
    fun nothingIsUnderItInMySong() {
        open(pro = false)
        nothingUnderTheButton("mes-bouts-simple")
    }

    @Test
    fun nothingIsUnderItInTheStructure() {
        open(pro = true)
        nothingUnderTheButton("mes-bouts-pro")
    }

    /** The sheet opens over the page, which does not move. */
    @Test
    fun thePageStaysPutWhenTheSheetOpens() {
        open(pro = false)
        fun page() = compose.onNodeWithTag("session").fetchSemanticsNode().boundsInRoot
        val before = page()
        compose.onNodeWithTag("my_pieces").performClick()
        compose.onNodeWithTag("my_pieces_sheet").assertExists()
        assertEquals(before, page())
    }
}
