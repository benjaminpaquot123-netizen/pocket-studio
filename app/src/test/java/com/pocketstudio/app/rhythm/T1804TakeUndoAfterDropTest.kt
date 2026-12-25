package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V2-082: « Je supprime une autre version après ma prise : « Annuler » de la prise est encore là et l'annule. » */
@RunWith(RobolectricTestRunner::class)
class T1804TakeUndoAfterDropTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A Live take written over a song that has two older versions. */
    private fun written(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0); vm.duplicateScene(); vm.toggleHit(2, 4); vm.selectScene(0)
        vm.session.edit { it.copy(songVersions = listOf(SongVersion(at = 1L, song = listOf(SongPart(0))), SongVersion(at = 2L, song = listOf(SongPart(1))))) }
        vm.togglePlay()
        vm.takeClockForTest = 5; vm.togglePerformance()
        vm.takeClockForTest = 16; vm.tickPerformance()
        vm.launchPad(SongPart.DRUMS, 1); vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 32)
        vm.takeClockForTest = 40; vm.togglePerformance()
        check(vm.take.value is TakeUi.Done && vm.canUndoPerformance() && vm.project.value.song.isNotEmpty()) { "mise en place" }
        return vm
    }

    private fun RhythmViewModel.dropLast() = dropSongVersion(project.value.songVersions.lastIndex)

    @Test
    fun annulerStillTakesTheTakeBackOnceAnotherVersionIsDropped() {
        val vm = written()
        vm.dropLast()
        assertTrue("« Annuler » of the take is gone", vm.canUndoPerformance())
        vm.undoPerformance()
        assertTrue("the take is still there", vm.project.value.song.isEmpty())
        assertEquals(TakeUi.Ready, vm.take.value)
        assertEquals("the version dropped after it is back with it", listOf(1L, 2L), vm.project.value.songVersions.map { it.at })
        assertNotNull("nothing says the version is back", vm.notice.value)
    }

    @Test
    fun twoVersionsDroppedToo() {
        val vm = written()
        vm.dropLast(); vm.dropLast()
        assertTrue(vm.canUndoPerformance())
        vm.undoPerformance()
        assertTrue(vm.project.value.song.isEmpty())
    }

    /** Anything else done since: « Annuler » does not take it back unasked. */
    @Test
    fun control_anotherChangeAfterTheDropEndsIt() {
        val vm = written()
        vm.dropLast()
        vm.setMacro(1, 0, 0.9f)
        assertFalse(vm.canUndoPerformance())
    }

    /** The drop undone, then something else done: as deep, not the same step. */
    @Test
    fun control_anotherStepAsDeepIsNotTheDrop() {
        val vm = written()
        vm.dropLast()
        vm.undo()
        assertTrue(vm.canUndoPerformance())
        vm.setMacro(1, 0, 0.9f)
        assertFalse(vm.canUndoPerformance())
    }
}
