package com.pocketstudio.app.projects

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ProjectOpening
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Lot C18T-76B, point 5 (rest of C18-rythme-150, in the projects' list): « Quand seule une ancienne prise manque, l'avis parle de la prise, pas de sons à rechoisir sur les pads. » */
@RunWith(RobolectricTestRunner::class)
class C18t76bRepairedTakesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun clean() {
        File(app.filesDir, "projects").deleteRecursively()
        backupMirrors(app).deleteRecursively()
        app.getSharedPreferences("projects_repaired", 0).edit().clear().commit()
    }

    /** A voice with three takes, only [there] still on the phone, its files damaged; it is not the song open. */
    private fun damaged(id: String, vararg there: String) {
        val store = ProjectStore(File(app.filesDir, "projects"), backup = backupMirrors(app))
        val p = Project(name = id).sanitized().addAudioTrack("Voix")!!
        val clips = (3 downTo 1).map { AudioClip("prise$it.wav", "Prise $it", 4.0, take = it) }
        store.save(id, p.withAudioTrack(p.audioTracks[0].copy(clip = clips[0], previous = clips[1], older = clips.drop(2))))
        val folder = store.folder(id)
        File(folder, "samples").mkdirs()
        for (f in there) File(folder, "samples/$f").writeBytes(ByteArray(64))
        for (f in listOf(ProjectStore.MAIN, ProjectStore.BACKUP)) File(folder, f).writeText("{\"name\":")
    }

    /** The projects' list read: what it says of the songs brought back. */
    private fun said(): String {
        ProjectStore(File(app.filesDir, "projects"), backup = backupMirrors(app)).save("p-ouvert", Project(name = "Ouvert").sanitized())
        CurrentProject.set(app, "p-ouvert")
        val vm = ProjectsViewModel(app)
        vm.refresh()
        val end = System.currentTimeMillis() + 20_000
        while (System.currentTimeMillis() < end && RepairedSongs.unread(app) == null) {
            shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        return RepairedSongs.unread(app)?.first.orEmpty()
    }

    @Test
    fun onlyAnOldTakeMissingIsSaidAsATake() {
        damaged("Chant", "prise3.wav", "prise1.wav")
        val said = said()
        assertTrue("the song is back: $said", "« Chant »" in said)
        assertTrue("no word of the take: $said", ProjectOpening.takesGoneNotice(1) in said)
        assertTrue("sends me to the pads: $said", "pads" !in said)
    }

    /** Two songs back at once, each with its own loss: both are said, the takes counted together. */
    @Test
    fun aSongWithoutItsSoundAndAnotherWithoutItsOldTakes() {
        damaged("Chant", "prise3.wav")
        damaged("Autre", "prise2.wav")
        val said = said()
        assertTrue("both are back: $said", "« Chant »" in said && "« Autre »" in said)
        assertTrue("the old takes: $said", ProjectOpening.takesGoneNotice(2) in said)
        assertTrue("one song has sounds to choose again: $said", ProjectOpening.restoredNotice(1) in said)
    }

    /** Control: the take playing is missing too, the sounds are to choose again. */
    @Test
    fun control_theSoundPlayingMissingIsSaidAsBefore() {
        damaged("Chant", "prise1.wav")
        val said = said()
        assertTrue("said: $said", ProjectOpening.restoredNotice(1) in said && "prise" !in said.replace("reprise", ""))
    }

    /** Control: everything there, nothing is missing. */
    @Test
    fun control_nothingMissing() {
        damaged("Chant", "prise3.wav", "prise2.wav", "prise1.wav")
        val said = said()
        assertTrue("said: $said", "« Chant »" in said && "manque" !in said && "pads" !in said)
    }
}
