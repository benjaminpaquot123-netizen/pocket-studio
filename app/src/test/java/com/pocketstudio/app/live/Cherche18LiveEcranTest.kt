package com.pocketstudio.app.live

import android.app.Application
import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone live: red proofs on the Live screen (Back with a menu open, copy mode, song passage in 3/4). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LiveEcranTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var dispatcher: OnBackPressedDispatcher
    private var left = 0

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    private fun show(): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.newScene()
        vm.selectScene(0)
        compose.setContent {
            dispatcher = LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            val p by vm.project.collectAsState()
            PocketStudioTheme { LiveScreen(LiveScreenUi(p), liveActionsOf(vm, back = { left++ })) }
        }
        return vm
    }

    private fun back() {
        compose.runOnIdle { dispatcher.onBackPressed() }
        compose.waitForIdle()
    }

    /** Back with a cell's menu open closes the menu, not the page. */
    @Test
    fun backClosesTheCellMenuFirst() {
        show()
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_1").performClick()
        compose.onNodeWithTag("live_cell_menu").assertExists()
        back()
        assertEquals("Live left, the menu was open", 0, left)
        compose.onNodeWithTag("live_cell_menu").assertDoesNotExist()
    }

    /** Back in « Copier une autre case » ends the copy, not the page. */
    @Test
    fun backEndsTheCopyModeFirst() {
        show()
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_1").performClick()
        compose.onNodeWithTag("live_cell_copy").performClick()
        compose.onNodeWithTag("live_cell_copy_bar").assertExists()
        back()
        assertEquals("Live left, the copy was waiting", 0, left)
        compose.onNodeWithTag("live_cell_copy_bar").assertDoesNotExist()
    }

    /** A cell that does not fit is refused: « choisis une case de la même piste » can be done at once. */
    @Test
    fun aRefusedCopyLetsYouChooseAnother() {
        val vm = show()
        compose.onNodeWithTag("live_pad_${SongPart.inst(0)}_1").performClick()
        compose.onNodeWithTag("live_cell_copy").performClick()
        compose.onNodeWithTag("live_pad_${SongPart.DRUMS}_0").performClick()
        compose.waitForIdle()
        assertEquals("Cette case ne va pas ici : choisis une case de la même piste ou du même genre.", vm.notice.value)
        compose.onNodeWithTag("live_cell_copy_bar").assertExists()
    }

    /** In 3/4, the passage chosen from bar 9 is said to start at bar 9 when its menu opens again. */
    @Test
    fun aPassageInThreeFourSaysTheBarItStartsAt() {
        val bar = 3 * 60.0 / 120.0
        val cell = RemixCell(0, "b.wav", "Passage", bars = 1, bpm = 120.0, from = 8 * bar)
        val p = Project().copy(tempoBpm = 120.0, beatsPerBar = 3, remix = Remix(setId = "s", name = "Morceau", songBpm = 120.0, seconds = 180.0).withCell(0, cell))
        compose.setContent { PocketStudioTheme { RemixCellMenu(project = p, track = "Morceau", scene = 0, busy = false, choose = { _, _, _ -> }, clear = {}, cancel = {}) } }
        compose.onNodeWithTag("remix_cell_from").assertTextContains("mesure 9", substring = true)
    }
}
