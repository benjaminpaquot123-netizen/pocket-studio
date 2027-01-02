package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.cellHasContent
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** C18-live-113, V1-136: the 303's word names its column, and a button leads to writing a 303 line. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t38AcideTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun freshVm(acid: Boolean): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm ->
            vm.toggleHit(0, 0)
            vm.session.edit { it.copy(acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { s -> AcidStep(gate = acid && s % 4 == 0) })) }
        }
    }

    @Composable
    private fun Page(vm: RhythmViewModel, state: LiveState?) {
        val p by vm.project.collectAsState()
        val rec by vm.cellRecording.collectAsState()
        LiveScreen(LiveScreenUi(p, state, clock = 5, playing = true, cellRecording = rec), liveActionsOf(vm), initialTab = LivePanelTab.Acide)
    }

    /** The 303 stopped: the word names a column that is on the page. */
    @Test
    fun theStoppedBassNamesItsColumn() {
        val slots = LiveState.on(0)
        val vm = freshVm(acid = true)
        val stopped = slots.copy(slots = slots.slots.mapIndexed { i, s -> if (i == LiveSlots.ACID) s.copy(playing = -1) else s })
        compose.setContent { PocketStudioTheme { Page(vm, stopped) } }
        val word = compose.onNodeWithTag("live_acid_stopped").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("")
        val title = liveColumnsOf(vm.project.value).first { it.key == SongPart.ACID }.name
        compose.onAllNodes(hasText(title)).fetchSemanticsNodes().let { assertTrue("the column « $title » is shown", it.isNotEmpty()) }
        assertTrue("« $word » names the column « $title »", title in word)
    }

    /** V1-136: no 303 line, no 303 track: the button starts one in this brick, its keys come up. */
    @Test
    fun aButtonLeadsToWritingA303Line() {
        val vm = freshVm(acid = false)
        compose.setContent { PocketStudioTheme { Page(vm, LiveState.on(0)) } }
        compose.onNodeWithTag("live_acid_none").assertIsDisplayed()
        compose.onNodeWithTag("live_acid_write").assertIsDisplayed().assertHeightIsAtLeast(48.dp).performClick()
        compose.waitForIdle()
        assertEquals("the 303 is written in the brick shown", CellRecording(SongPart.ACID, 0), vm.cellRecording.value)
        compose.onNodeWithTag("live_cell_rec_bar").assertIsDisplayed()
        compose.onNodeWithTag("live_acid_none").assertDoesNotExist()
        compose.onNodeWithTag("live_notes").assertIsDisplayed()
    }

    /** V1-136: the keys that come up really write the line (the key touched on the page, not the view model called). */
    @Test
    fun theKeysOfTheButtonWriteTheLine() {
        val vm = freshVm(acid = false)
        vm.playedClockForTest = 14.0
        compose.setContent { PocketStudioTheme { Page(vm, LiveState.on(0)) } }
        compose.onNodeWithTag("live_acid_write").performClick()
        compose.waitForIdle()
        val key = compose.onAllNodes(SemanticsMatcher("a key") { (it.config.getOrNull(SemanticsProperties.TestTag) ?: "").matches(Regex("live_note_\\d+")) }).onFirst()
        vm.playedClockForTest = 16.0
        key.performTouchInput { down(center) }
        compose.waitForIdle()
        vm.playedClockForTest = 17.0
        key.performTouchInput { up() }
        compose.waitForIdle()
        vm.playedClockForTest = 32.0
        compose.onNodeWithTag("live_cell_rec_stop").performClick()
        compose.waitForIdle()
        assertTrue("the 303 line is written", vm.project.value.cellHasContent(SongPart.ACID, 0))
    }
}
