package com.pocketstudio.app.session

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.sceneTitle
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** « Intro » (A), « Refrain » (B), « Refrain 2 » (C), one beat each. */
internal fun t1808Project(song: List<SongPart>): Project =
    Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized().renameScene(0, "Intro")
        .copySceneTo(1).renameScene(1, "Refrain").copySceneTo(2).renameScene(2, "Refrain 2")
        .copy(song = song).sanitized()

/** A view model on [p], with nothing left of another test. */
internal fun TestScreens.t1808Model(p: Project): RhythmViewModel {
    val app: Application = ApplicationProvider.getApplicationContext()
    File(app.filesDir, "projects").deleteRecursively()
    val vm = open { RhythmViewModel(app) }
    vm.session.edit { p.copy(name = it.name) }
    vm.dismissNotice()
    vm.dismissDone()
    return vm
}

/** The song's list as the app shows it, on [vm]. */
internal fun ComposeContentTestRule.t1808Show(vm: RhythmViewModel, openEditor: (Int) -> Unit = {}) = setContent {
    val p by vm.project.collectAsState()
    PocketStudioTheme {
        SessionScreen(
            SessionScreenUi(
                scenes = List(Scene.MAX) { p.allScenes.getOrNull(it) }, current = 0, pending = null, song = p.song, songIndex = -1, playing = false, tempoBpm = 120.0,
                sheetOf = { partSheetUi(p, it) }, project = { p },
            ),
            SessionActions(
                partIntent = vm::partIntent, duplicatePart = vm::duplicateSongPart, movePart = vm::moveSongPart,
                addPart = vm::addSongPart, removePart = vm::removeSongPart, openEditor = openEditor,
            ),
            arrangeOnly = true,
        )
    }
}

/** T18-08: a part made of several pieces is copied, opened, named and set as the one part its row shows. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T1808GroupSheetTest {
    @get:Rule val compose = createComposeRule()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    /** Intro, then a « Refrain » in three pieces (5 bars), then Intro. */
    private val song = listOf(SongPart(0, 2), SongPart(1, 2), SongPart(2, 2), SongPart(1), SongPart(0))

    private fun show(song: List<SongPart> = this.song, openEditor: (Int) -> Unit = {}): RhythmViewModel =
        screens.t1808Model(t1808Project(song)).also { compose.t1808Show(it, openEditor) }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun text(tag: String): String = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        .joinToString("\n") { n -> n.config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty() }

    /** V2-033: « Je duplique un bloc : la copie a la longueur affichée sur le bloc. » */
    @Test
    fun aFoldedPartIsCopiedWhole() {
        val vm = show()
        touch("part_menu_1")
        touch("part_duplicate_1")
        val refrain = song.subList(1, 4)
        assertEquals(listOf(song[0]) + refrain + refrain + song[4], vm.project.value.song)
        assertTrue(text("part_copy_said"), "Refrain" in text("part_copy_said"))
        vm.undo()
        assertEquals("one undo step", song, vm.project.value.song)
    }

    /** V2-033: a piece opened on its own is copied alone, as its sheet says. */
    @Test
    fun anUnfoldedPieceIsCopiedAlone() {
        val vm = show()
        touch("song_section_open_1")
        touch("part_menu_2")
        touch("part_duplicate_2")
        assertEquals(song.take(3) + song[2] + song.drop(3), vm.project.value.song)
    }

    /** V2-033: no room for all its pieces: why, never half a copy. */
    @Test
    fun aPartWithNoRoomForAllItsPiecesIsNotHalfCopied() {
        val full = List(SongPart.MAX_PARTS - 4) { SongPart(0, 1 + it % 2) } + song.subList(1, 4)
        val vm = screens.t1808Model(t1808Project(full))
        vm.partIntent(full.size - 3, PartIntent.DuplicateWhole)
        assertEquals("nothing half done", full, vm.project.value.song)
        assertTrue("${vm.notice.value}", "3 bouts" in vm.notice.value.orEmpty())
    }

    /** V2-107: « J'ouvre le ⋮ d'un groupe replié : la fiche dit quel bout elle règle. » */
    @Test
    fun theSheetOfAFoldedPartSaysWhichPieceItSets() {
        show()
        touch("part_menu_1")
        val said = text("part_sheet_piece")
        assertTrue("« $said »", "bout 1 sur 3" in said)
        assertTrue("« $said » names the piece", "Refrain" in said)
        compose.onNodeWithTag("part_sheet_piece").assertIsDisplayed()
    }

    @Test
    fun theSheetOfAPieceSaysWhichOneAndASimplePartNothing() {
        show()
        touch("song_section_open_1")
        touch("part_menu_2")
        assertTrue(text("part_sheet_piece"), "bout 2 sur 3" in text("part_sheet_piece"))
        touch("part_sheet_close")
        touch("part_menu_0")
        compose.onAllNodesWithTag("part_sheet_piece").assertCountEquals(0)
    }

    /** V2-043: « Je reste appuyé sur une partie faite de plusieurs bouts : son panneau s'ouvre, comme pour une partie simple. » */
    @Test
    fun aLongPressOpensTheSheetOfAFoldedPart() {
        show()
        val row = compose.onNodeWithTag("song_section_open_1").performScrollTo()
        val label = row.fetchSemanticsNode().config.getOrNull(SemanticsActions.OnLongClick)?.label
        assertEquals("the words of a simple part", compose.onNodeWithTag("part_open_0").fetchSemanticsNode().config.getOrNull(SemanticsActions.OnLongClick)?.label, label)
        row.performTouchInput { longClick() }
        compose.waitForIdle()
        compose.onNodeWithTag("part_sheet_title").assertIsDisplayed()
        assertTrue(text("part_sheet_title"), "Refrain" in text("part_sheet_title"))
        compose.onAllNodesWithTag("part_1").assertCountEquals(1)
    }

    /** V2-068: « La liste donne à chaque refrain son vrai nom. » */
    @Test
    fun theFoldedRowNamesEachOfItsRefrains() {
        val vm = show()
        val names = text("song_section_names_1")
        val p = vm.project.value
        assertTrue("« $names »", p.sceneTitle(1) in names && p.sceneTitle(2) in names)
        assertTrue("in the order they play: « $names »", names.indexOf(p.sceneTitle(1)) < names.indexOf(p.sceneTitle(2)))
    }

    /** V2-068: the same part put twice has one name: said once. */
    @Test
    fun aPartPutTwiceIsNotNamedTwice() {
        show(listOf(SongPart(0), SongPart(1), SongPart(1)))
        compose.onAllNodesWithTag("song_section_names_1").assertCountEquals(0)
    }

    /** V2-034: « Je touche « Toutes les 4 » : un message dit que mes changements valent pour les quatre passages. » */
    @Test
    fun editAllSaysTheChangesGoToEveryPassage() {
        var opened = -1
        val vm = show(listOf(SongPart(0), SongPart(1), SongPart(0, 2), SongPart(1), SongPart(0), SongPart(1), SongPart(0))) { opened = it }
        touch("part_menu_2")
        touch("part_edit_all")
        assertEquals("its editor opens", 2, opened)
        val said = vm.done.value.orEmpty()
        assertTrue("« $said »", "4" in said && "Intro" in said && "passages" in said)
    }

    /** V2-033: the greyed « Dupliquer » of a part whose pieces do not all fit. */
    @Test
    fun theCopyThatCannotFitIsGreyed() {
        val refrain = song.subList(1, 4)
        show(refrain + List(SongPart.MAX_PARTS - 4) { SongPart(0, 1 + it % 2) })
        touch("part_menu_0")
        compose.onNodeWithTag("part_duplicate_0").performScrollTo().assertIsNotEnabled()
    }
}
