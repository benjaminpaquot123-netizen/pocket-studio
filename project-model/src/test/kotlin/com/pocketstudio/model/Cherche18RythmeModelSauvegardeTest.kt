package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** CHERCHE-18, zone « rythme »: projects back from the phone's backup, without their sounds. Red on the frozen code. */
class Cherche18RythmeModelSauvegardeTest {
    @get:Rule
    val tmp = TemporaryFolder()

    /** A voice with [takes] takes, saved, then brought back on a new phone. */
    private fun backOnANewPhone(takes: Int): Project {
        val backup = File(tmp.root, "projects-backup")
        val catalog = ProjectCatalog(tmp.newFolder("projects"), File(tmp.root, "trash"), backup = backup)
        val p = Project(name = "Voix").sanitized().addAudioTrack("Voix")!!
        val clips = (takes downTo 1).map { AudioClip("prise$it.wav", "Prise $it", 4.0, take = it) }
        val id = catalog.create(p.withAudioTrack(p.audioTracks[0].copy(clip = clips[0], previous = clips.getOrNull(1), older = clips.drop(2))))
        val phone = File(tmp.root, "phone").apply { mkdirs() }
        backup.copyRecursively(File(phone, "projects-backup"))
        val restored = ProjectCatalog(File(phone, "projects"), File(phone, "trash"), backup = File(phone, "projects-backup"))
        assertEquals(1, restored.restoreFromBackup())
        return restored.store.load(id)!!
    }

    /** Control: the take playing goes, its sound is not there. */
    @Test
    fun control_theTakePlayingGoesWithItsSound() = assertNull(backOnANewPhone(1).audioTracks[0].clip)

    /** The other takes have no sound either: « Prises » must not offer them. */
    @Test
    fun theOtherTakesGoWithTheirSounds() = assertEquals(emptyList<String>(), backOnANewPhone(3).previousTakeFiles.sorted())
}
