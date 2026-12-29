package com.pocketstudio.app.instruments

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.TrackKind
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** V1-192: « Écrire une mélodie » asked for again writes another line, never the same one over it. */
@RunWith(RobolectricTestRunner::class)
class C18t54OtherMelodyTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private fun RhythmViewModel.written(): List<Pair<Int, Int>> {
        addTrackOf(TrackKind.Melody, write = true)
        return project.value.track(selectedTrack.value).notes.notes.map { it.start to it.pitch }.sortedWith(compareBy({ it.first }, { it.second }))
    }

    @Test
    fun aSecondMelodyIsNotTheFirstAgain() {
        val vm = screens.open { RhythmViewModel(app) }
        val lines = List(4) { vm.written() }
        assertTrue("control: something is written", lines.all { it.isNotEmpty() })
        assertEquals("melodies written again note for note", lines.size, lines.toSet().size)
    }

    /** Taken back because it was not liked, then asked for again. */
    @Test
    fun aMelodyTakenBackThenAskedAgainIsAnotherOne() {
        val vm = screens.open { RhythmViewModel(app) }
        val first = vm.written()
        vm.undo()
        assertNotEquals(first, vm.written())
    }
}
