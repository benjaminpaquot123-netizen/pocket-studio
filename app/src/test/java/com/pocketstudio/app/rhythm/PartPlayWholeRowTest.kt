package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot UI-RESTES, CS-9 (tour 12, compo simple §9): « ▶ cette partie » on a Couplet of 16 bars made from a scene of
 * 8 bars looped only the scene (8 bars), never the part as the song plays it. Proved without the bench: the
 * view model alone says what starts.
 */
@RunWith(RobolectricTestRunner::class)
class PartPlayWholeRowTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun withSong(rowBarsTimesScene: Int): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        val p = vm.project.value
        val sceneBars = (p.sceneSteps(0) / p.stepsPerBar).coerceAtLeast(1)
        vm.session.edit { it.copy(song = listOf(SongPart(0, bars = sceneBars * rowBarsTimesScene))) }
        vm.playStartsForTest = mutableListOf()
        return vm
    }

    @Test
    fun aPartLongerThanItsSceneLoopsItsWholeLength() {
        val vm = withSong(2)
        vm.togglePart()
        assertTrue(vm.transport.value.playing)
        assertTrue("⟳ Partie on", vm.loopPart.value)
        assertEquals("the song's row plays (its 16 bars), not the scene alone", 0, vm.sessionUi.value.songIndex)
        assertEquals(listOf("part 0 row 0"), vm.playStartsForTest)
        // A second touch stops it, as before.
        vm.togglePart()
        assertFalse(vm.transport.value.playing)
    }

    @Test
    fun aPartAsLongAsItsSceneStillPlaysTheSceneAlone() {
        val vm = withSong(1)
        vm.togglePart()
        assertTrue(vm.transport.value.playing)
        assertEquals(listOf("part 0"), vm.playStartsForTest)
        assertEquals(-1, vm.sessionUi.value.songIndex)
    }
}
