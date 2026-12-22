package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone live: red proofs on one track's pads (TalkBack, two fingers), the 303's word, a full cell's menu, an empty row. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18LivePavesTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm ->
            vm.toggleHit(0, 0)
            while (vm.project.value.instrumentTracks.size < 2) vm.addTrack()
            vm.session.edit { it.copy(acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { s -> AcidStep(gate = s % 4 == 0) })) }
        }
    }

    @Composable
    private fun Page(vm: RhythmViewModel, tab: LivePanelTab, state: LiveState) {
        val p by vm.project.collectAsState()
        val fx by vm.liveFx.collectAsState()
        val chops by vm.liveChops.collectAsState()
        LiveScreen(LiveScreenUi(p, state, clock = 5, playing = true, chops = chops, fx = fx), liveActionsOf(vm), initialTab = tab)
    }

    private fun show(vm: RhythmViewModel, tab: LivePanelTab = LivePanelTab.Effets, state: LiveState = LiveState.on(0)) =
        compose.setContent { PocketStudioTheme { Page(vm, tab, state) } }

    private fun choose(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun action(tag: String, name: String) {
        val list = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        compose.runOnIdle { list.first { it.label == name }.action() }
        compose.waitForIdle()
    }

    private fun sends(vm: RhythmViewModel) = vm.project.value.mixer.channels[0].sends.take(2).map { Math.round(it * 100) }

    /** TalkBack on « Espace » of the drums: a step up and one right, then « Remettre ». */
    @Test
    fun putBackWorksOnTheSpacePadOfATrack() {
        val vm = freshVm()
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_SPACE")
        val before = sends(vm)
        val tag = "live_xy_sends_${SongPart.DRUMS}"
        action(tag, "↑ Plus d'écho")
        action(tag, "Plus de réverbe →")
        assertNotEquals("the steps move the sends", before, sends(vm))
        action(tag, "Remettre")
        assertEquals("« Remettre » done, the sends", before, sends(vm))
    }

    /** Witness: the same on « Son cassé ». */
    @Test
    fun putBackWorksOnTheBrokenSoundPadOfATrack() {
        val vm = freshVm()
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_CRUSH")
        fun macros() = vm.project.value.mixer.channels[0].macros.map { Math.round(it * 100) }
        val before = macros()
        val tag = "live_xy_crush_${SongPart.DRUMS}"
        action(tag, "Sale →")
        assertNotEquals(before, macros())
        action(tag, "Remettre")
        assertEquals(before, macros())
    }

    /** A finger dragging on the drums' « Espace », another finger touches another track's chip: that track is not changed by the drag. */
    @Test
    fun theDragStaysOnItsTrack() {
        val vm = freshVm()
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_SPACE")
        val other = liveColumnsOf(vm.project.value).first { it.channel != 0 && it.key != SongPart.ACID }
        val before = vm.project.value.mixer.channels[other.channel].sends
        compose.onNodeWithTag("live_xy_sends_${SongPart.DRUMS}").performScrollTo().performTouchInput { down(center); moveBy(androidx.compose.ui.geometry.Offset(40f, 0f)) }
        choose("live_fx_${other.key}")
        compose.onNodeWithTag("live_xy_sends_${other.key}").performTouchInput { moveBy(androidx.compose.ui.geometry.Offset(60f, -60f)); up() }
        compose.waitForIdle()
        assertEquals("sends of the track whose chip was only touched", before, vm.project.value.mixer.channels[other.channel].sends)
    }

    /** The 303 stopped: the word names a column that is on the page. */
    @Test
    fun theStoppedBassNamesItsColumn() {
        val slots = LiveState.on(0)
        val vm = freshVm()
        show(vm, LivePanelTab.Acide, slots.copy(slots = slots.slots.mapIndexed { i, s -> if (i == LiveSlots.ACID) s.copy(playing = -1) else s }))
        val word = compose.onNodeWithTag("live_acid_stopped").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("")
        val title = liveColumnsOf(vm.project.value).first { it.key == SongPart.ACID }.name
        compose.onAllNodes(hasText(title)).fetchSemanticsNodes().let { assertTrue("the column « $title » is shown", it.isNotEmpty()) }
        assertTrue("« $word » names the column « $title »", title in word)
    }

    /** TalkBack: the scrim that closes a full cell's menu says so, as the empty cell's does. */
    @Test
    fun theFullCellMenusScrimIsSaid() {
        compose.setContent { PocketStudioTheme { FullCellMenu("Batterie", LiveCell(SongPart.DRUMS, 0), {}, {}) } }
        val said = compose.onNodeWithTag("live_full_cell_scrim").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("Fermer"), said)
    }

    /** Witness: the empty cell's. */
    @Test
    fun theEmptyCellMenusScrimIsSaid() {
        compose.setContent { PocketStudioTheme { EmptyCellMenu("Batterie", LiveCell(SongPart.DRUMS, 0), {}, {}, {}, {}) } }
        assertEquals(listOf("Fermer"), compose.onNodeWithTag("live_cell_scrim").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription))
    }

    /** A row past the song's last brick, touched while the song plays: launched, or said to be empty. */
    @Test
    fun anEmptyRowTouchedIsSaid() {
        val vm = freshVm()
        show(vm)
        vm.launchRow(0)
        val row = 3
        compose.onNodeWithTag("live_row_$row").assertExists()
        assertTrue("past the bricks", row !in vm.project.value.allScenes.indices)
        val before = vm.notice.value
        compose.onNodeWithTag("live_row_$row").performTouchInput { down(center); up() }
        compose.waitForIdle()
        if (vm.transport.value.playing) vm.togglePlay()
        assertNotEquals("nothing is launched and nothing is said", before, vm.notice.value)
    }
}
