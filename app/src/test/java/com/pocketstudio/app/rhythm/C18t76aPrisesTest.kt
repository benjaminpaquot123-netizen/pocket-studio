package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PendingTake
import com.pocketstudio.model.PendingTakes
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.TakeJournal
import com.pocketstudio.model.TakeJournalStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.withAudioTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-76A (C18-rythme-85): takes recovered at the opening are all said. */
@RunWith(RobolectricTestRunner::class)
class C18t76aPrisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A project closed with an audio take and a Live take not yet written: [audio], [live] say which ones wait. */
    private fun opened(audio: Boolean, live: Boolean): OpenedProject {
        val store = ProjectStore(File(app.filesDir, "projects"))
        val id = "c18-open-${System.nanoTime()}"
        store.save(id, Project(name = "Deux prises", synthNotes = NoteClip(notes = listOf(Note(0, 4, 60)))))
        val folder = store.folder(id)
        if (audio) {
            File(folder, "samples").mkdirs()
            File(folder, "samples/voix.wav").writeBytes(ByteArray(64))
            PendingTakes.write(folder, PendingTake(0, "voix.wav", "Prise 21:14", 3.0, 120.0))
        }
        val journals = TakeJournalStore(app.filesDir)
        if (live) {
            journals.write(TakeJournal(id, "t1", start = 0, row = 0, playing = List(LiveSlots.ALL) { 0 }, starts = List(LiveSlots.ALL) { 0 }, end = 64))
            assertTrue(journals.awaitIdle(5000))
        }
        return ProjectOpener(id, store, journals).open()
    }

    private val audioSaid get() = tr("Ta dernière prise a été gardée : elle est sur sa piste audio.")

    /** Control: each kind of take alone is recovered and said. */
    @Test
    fun control_eachRecoveredTakeAloneIsSaid() {
        val a = opened(audio = true, live = false)
        assertEquals(audioSaid, a.notice)
        assertEquals(1, a.project.audioTracks.mapNotNull { it.clip }.size)
        val l = opened(audio = false, live = true)
        assertTrue("${l.notice}", l.project.song.isNotEmpty() && l.notice != null && l.notice != audioSaid)
    }

    /** Both recovered at the same opening: both are said. */
    @Test
    fun twoTakesRecoveredTogetherAreBothSaid() {
        val o = opened(audio = true, live = true)
        assertTrue(o.project.song.isNotEmpty())
        assertEquals(1, o.project.audioTracks.mapNotNull { it.clip }.size)
        assertTrue("said: ${o.notice}", audioSaid in o.notice.orEmpty())
        val live = opened(audio = false, live = true).notice.orEmpty()
        assertTrue("the Live take too: ${o.notice}", live.isNotEmpty() && live in o.notice.orEmpty())
    }

    /** C18-rythme-150, the open song damaged and taken back from its copy: « Prises » keeps what is still there, only that. */
    @Test
    fun theOpenSongBackFromItsCopyKeepsOnlyTheTakesStillThere() {
        val store = ProjectStore(File(app.filesDir, "projects"), backup = File(app.filesDir, "c18t76a-copies"))
        val p = Project(name = "Voix").sanitized().addAudioTrack("Voix")!!
        val clips = (3 downTo 1).map { AudioClip("prise$it.wav", "Prise $it", 4.0, take = it) }
        store.save("p-voix", p.withAudioTrack(p.audioTracks[0].copy(clip = clips[0], previous = clips[1], older = clips.drop(2))))
        val folder = store.folder("p-voix")
        File(folder, "samples").mkdirs()
        for (there in listOf("prise3.wav", "prise1.wav")) File(folder, "samples/$there").writeBytes(ByteArray(64))
        for (f in listOf(ProjectStore.MAIN, ProjectStore.BACKUP)) File(folder, f).writeText("{\"name\":")
        val track = ProjectOpener("p-voix", store, TakeJournalStore(app.filesDir)).open().project.audioTracks[0]
        assertEquals("prise3.wav", track.clip?.file)
        assertEquals("the take that is there stays", listOf("prise1.wav"), track.otherTakes.map { it.file })
    }
}
