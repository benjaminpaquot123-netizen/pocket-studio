package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18-rythme-S06: « Je joue une note dans une boucle pleine : aucune autre ne disparaît, ou l'appli me le dit. » (said once the take is over) */
@RunWith(RobolectricTestRunner::class)
class T1804FullLoopSaidTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private val full = NoteClip(256, (0 until 256).flatMap { s -> listOf(Note(s * 24, 12, 60), Note(s * 24, 12, 64)) })

    /** The [pitches] played in a loop holding [clip]; the word during the take must be none. */
    private fun played(clip: NoteClip, vararg pitches: Int): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> p.copy(synthNotes = clip) } }
        fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
        vm.recordTake(TakeSource.KEYS)
        pitches.forEachIndexed { i, pitch -> at(3.0 + 8 * i); vm.synthNoteOn(pitch); at(6.0 + 8 * i); vm.synthNoteOff(pitch) }
        assertNull("no word during the take", vm.notice.value)
        vm.recordTake(TakeSource.KEYS)
        return vm
    }

    private val words get() = tr("La boucle est pleine (%d notes) : efface des notes pour en ajouter.", NoteClip.MAX_NOTES)

    @Test
    fun aTakeThatWroteNothingSaysTheLoopIsFull() = assertEquals(words, played(full, 72).notice.value)

    /** One key over its own note is written, the other has no room. */
    @Test
    fun aTakeWrittenInPartSaysItToo() = assertEquals(words, played(full, 60, 72).notice.value)

    @Test
    fun control_aTakeWithRoomSaysNothing() = assertNull(played(NoteClip(256), 72).notice.value)
}
