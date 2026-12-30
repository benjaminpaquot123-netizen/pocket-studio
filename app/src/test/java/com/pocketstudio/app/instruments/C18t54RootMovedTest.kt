package com.pocketstudio.app.instruments

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.editNotes
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.SampledPatch
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** V1-084: a first note far from the sound moves the sound's root note: the app says it, with the new one. */
@RunWith(RobolectricTestRunner::class)
class C18t54RootMovedTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private fun sampledTrack(): RhythmViewModel {
        val vm = screens.open { RhythmViewModel(app) }
        vm.session.edit { p ->
            p.withTrack(p.track(0).copy(engine = InstrumentTrack.ENGINE_SAMPLED, sampled = SampledPatch(file = "essai.wav", name = "Essai", root = 48f), notes = NoteClip()))
        }
        vm.selectTrack(0)
        return vm
    }

    private fun RhythmViewModel.pose(pitch: Int) = editNotes { it.copy(notes = it.notes + Note(0, NoteClip.TICKS_PER_STEP, pitch)) }

    @Test
    fun theNotesThatMoveTheRootSayIt() {
        val vm = sampledTrack()
        vm.pose(84)
        val root = vm.project.value.track(0).sampled.root
        assertTrue("control: the root follows the notes: $root", root > 48f)
        val said = vm.notice.value.orEmpty()
        assertTrue("the root moved without a word: « $said »", com.pocketstudio.model.RootNote.name(root) in said)
    }

    @Test
    fun controlANoteNearTheSoundSaysNothing() {
        val vm = sampledTrack()
        vm.pose(50)
        assertEquals(48f, vm.project.value.track(0).sampled.root, 0.001f)
        assertNull(vm.notice.value)
    }
}
