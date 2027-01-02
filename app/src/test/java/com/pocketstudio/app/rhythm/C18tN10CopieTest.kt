package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.TakeJournalStore
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-N10, point 6 (rest of C18-rythme-150): « Quand seule une ancienne prise manque, l'avis parle de la prise, pas de sons à rechoisir sur les pads. » */
@RunWith(RobolectricTestRunner::class)
class C18tN10CopieTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A voice with three takes, only [there] still on the phone, its files damaged, opened again: what is said. */
    private fun said(vararg there: String): String {
        val store = ProjectStore(File(app.filesDir, "projects"), backup = File(app.filesDir, "c18tn10-copies"))
        val p = Project(name = "Voix").sanitized().addAudioTrack("Voix")!!
        val clips = (3 downTo 1).map { AudioClip("prise$it.wav", "Prise $it", 4.0, take = it) }
        store.save("p-voix", p.withAudioTrack(p.audioTracks[0].copy(clip = clips[0], previous = clips[1], older = clips.drop(2))))
        val folder = store.folder("p-voix")
        File(folder, "samples").mkdirs()
        for (f in there) File(folder, "samples/$f").writeBytes(ByteArray(64))
        for (f in listOf(ProjectStore.MAIN, ProjectStore.BACKUP)) File(folder, f).writeText("{\"name\":")
        return ProjectOpener("p-voix", store, TakeJournalStore(app.filesDir)).open().notice.orEmpty()
    }

    @Test
    fun onlyAnOldTakeMissingIsSaidAsATake() {
        val said = said("prise3.wav", "prise1.wav")
        assertTrue("no word of the take: $said", "prise" in said)
        assertTrue("sends me to the pads: $said", "pads" !in said)
        assertTrue("the song is back: $said", "« Voix »" in said)
    }

    @Test
    fun twoOldTakesMissing() {
        val said = said("prise3.wav")
        assertTrue("said: $said", "prises" in said && "2" in said && "pads" !in said)
    }

    /**
     * The take playing is missing too. Changed by P-44 (N-n10-1: « J'ouvre un morceau repris de sa copie où il manque un
     * son et une ancienne prise : les deux me sont dits. »): it was [ProjectOpening.restoredNotice] alone.
     */
    @Test
    fun control_theSoundPlayingMissingIsSaidAsBefore() = assertEquals(
        "« Voix » était abîmé : il est revenu, repris de sa dernière sauvegarde. ${ProjectOpening.soundsGoneNotice(1)} ${ProjectOpening.takesGoneNotice(1)}",
        said("prise1.wav"),
    )

    /** Control: everything there, nothing is missing. */
    @Test
    fun control_nothingMissing() {
        val said = said("prise3.wav", "prise2.wav", "prise1.wav")
        assertTrue("said: $said", "« Voix »" in said && "prise" !in said.replace("reprise", "") && "manque" !in said)
    }
}
