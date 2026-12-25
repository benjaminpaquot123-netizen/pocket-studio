package com.pocketstudio.app.record

import android.app.Application
import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * T17-02: « Quand j'arrête la lecture, ce que je viens de jouer est encore là : je peux le garder. »
 * T17-92: « Le bouton « garder » ne s'offre que s'il a quelque chose à garder pour cet instrument. »
 * T17-94: « Quand garder ce que j'ai joué allonge la boucle, le message le dit. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class RepT17PrisesKeepTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    private fun RhythmViewModel.key(pitch: Int, at: Double, until: Double = at + 1) {
        playedClockForTest = at
        synthNoteOn(pitch, 0.8f)
        playedClockForTest = until
        synthNoteOff(pitch)
    }

    /** The record bar of the page that plays [source], as its page shows it. */
    private fun bar(vm: RhythmViewModel, source: TakeSource) {
        compose.setContent {
            PocketStudioTheme { Column { RecordBar(recordBarUi(vm, "Enregistrer", source), recordBarActions(vm, source)) } }
        }
        compose.waitForIdle()
    }

    @Test
    fun aKeyIsOfferedOnTheKeyboardAndNotOnThePads() {
        val vm = vm()
        // The part is not empty: the « garder » place is there on both pages.
        vm.session.edit { it.copy(drums = it.drums.toggle(0, 0)) }
        vm.key(60, 1.0)
        bar(vm, TakeSource.PADS)
        compose.onNodeWithTag("keep_played").assertIsNotEnabled()
    }

    @Test
    fun aKeyIsOfferedOnTheKeyboard() {
        val vm = vm()
        vm.key(60, 1.0)
        bar(vm, TakeSource.KEYS)
        compose.onNodeWithTag("keep_played").assertIsEnabled()
    }

    @Test
    fun keepingTheKeysLeavesThePadsToKeep() {
        val vm = vm()
        // A new project's beat already plays this pad.
        val before = vm.project.value.drums.lanes[2].hits.keys
        vm.playedClockForTest = 1.0
        vm.hitPad(2)
        vm.key(60, 2.0)
        vm.keepPlayed(TakeSource.KEYS)
        assertTrue("the pad hit is still there to keep", vm.canKeepPlayed.value)
        vm.keepNoteTake()
        vm.keepPlayed(TakeSource.PADS)
        assertEquals("the pad hit was forgotten with the keys", 1, (vm.project.value.drums.lanes[2].hits.keys - before).size)
        assertFalse("nothing left", vm.canKeepPlayed.value)
    }

    @Test
    fun theKeyHeldWhenTheMusicStopsEndsThere() {
        val vm = vm()
        vm.togglePlay()
        vm.playedClockForTest = 16.0
        vm.synthNoteOn(60, 0.8f)
        vm.playedClockForTest = 20.0
        vm.togglePlay()
        // Long after, on the wall's clock.
        vm.playedClockForTest = 9_000.0
        vm.synthNoteOff(60)
        assertTrue(vm.canKeepPlayed.value)
        vm.keepPlayed(TakeSource.KEYS)
        val note = vm.project.value.synthNotes.notes.single { it.pitch == 60 }
        assertEquals(4 * com.pocketstudio.model.NoteClip.TICKS_PER_STEP, note.length)
    }

    @Test
    fun aLoopGrownByWhatIsKeptIsSaid() {
        val vm = vm()
        assertEquals("the loop starts at one bar", 16, vm.project.value.synthNotes.steps)
        vm.key(60, 0.0)
        vm.key(64, 16.0 * 3 + 2)
        bar(vm, TakeSource.KEYS)
        compose.onNodeWithTag("keep_played").performClick()
        compose.waitForIdle()
        assertEquals(64, vm.project.value.synthNotes.steps)
        compose.onNodeWithTag("take_loop_grew").assertTextEquals("La boucle s'allonge : 1 mesure, maintenant 4.")
    }

    @Test
    fun aLoopThatHoldsWhatIsKeptSaysNothing() {
        val vm = vm()
        vm.key(60, 0.0)
        bar(vm, TakeSource.KEYS)
        compose.onNodeWithTag("keep_played").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("take_summary").assertExists()
        compose.onNodeWithTag("take_loop_grew").assertDoesNotExist()
    }

    /** What was played before stays to keep, but the empty take is said first. */
    @Test
    fun anEmptyTakeIsSaidEvenWithSomethingToKeep() {
        val vm = vm()
        vm.key(60, 1.0)
        vm.playingForTest = true
        vm.recordTake(TakeSource.KEYS)
        vm.recordTake(TakeSource.KEYS)
        assertTrue(vm.takeEmpty.value)
        assertTrue(vm.canKeepKeys.value)
        bar(vm, TakeSource.KEYS)
        compose.onNodeWithTag("take_empty").assertExists()
    }

    /** A take writes its notes itself: nothing of it is offered a second time. */
    @Test
    fun whatATakeWritesIsNotOfferedAgain() {
        val vm = vm()
        vm.playingForTest = true
        vm.recordTake(TakeSource.KEYS)
        vm.key(60, 1.0)
        vm.recordTake(TakeSource.KEYS)
        assertFalse(vm.canKeepPlayed.value)
    }
}
