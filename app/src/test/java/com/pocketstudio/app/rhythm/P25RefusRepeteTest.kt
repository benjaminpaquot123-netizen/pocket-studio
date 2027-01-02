package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** S-77-3: « Deux refus identiques coup sur coup me sont dits deux fois. » */
@RunWith(RobolectricTestRunner::class)
class P25RefusRepeteTest {
    /** ● asked twice on a frozen track: refused and said both times. */
    @Test
    fun theSameRefusalIsSaidAgainOnceClosed() {
        val vm = RhythmViewModel(ApplicationProvider.getApplicationContext<Application>())
        vm.session.edit {
            var p = Project(song = listOf(SongPart(0))).addTrack("Basse")!!
            p = p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 48, 40)))) })
            Freeze.frozen(p, 1, "p25-frozen.wav", 2.0, "Basse gelée")!!
        }
        assertTrue("witness: frozen", Freeze.isFrozen(vm.project.value, 1))
        vm.selectTrack(1)
        repeat(2) { turn ->
            vm.dismissNotice()
            assertNull(vm.notice.value)
            vm.toggleRecord(notes = true)
            assertEquals("refusal ${turn + 1}", tr("Piste gelée : « Dégeler » pour modifier ses notes."), vm.notice.value)
        }
    }
}
