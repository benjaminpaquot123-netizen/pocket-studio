package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Lot C18T-76A (C18-rythme-150): projects back without their sounds offer no take that cannot be heard. */
class C18t76aSauvegardeTest {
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

    /** A .zip made without some takes' files: the same, and the import counts them. */
    @Test
    fun anImportedZipKeepsOnlyTheTakesItHolds() {
        val catalog = ProjectCatalog(tmp.newFolder("from"), File(tmp.root, "trash1"))
        val p = Project(name = "Voix").sanitized().addAudioTrack("Voix")!!
        val clips = (3 downTo 1).map { AudioClip("prise$it.wav", "Prise $it", 4.0, take = it) }
        val id = catalog.create(p.withAudioTrack(p.audioTracks[0].copy(clip = clips[0], previous = clips[1], older = clips.drop(2))))
        File(catalog.store.folder(id), "samples").mkdirs()
        for (there in listOf("prise3.wav", "prise1.wav")) File(catalog.store.folder(id), "samples/$there").writeBytes(ByteArray(64))
        val zip = java.io.ByteArrayOutputStream().also { catalog.exportZip(id, it) }.toByteArray()
        val to = ProjectCatalog(tmp.newFolder("to"), File(tmp.root, "trash2"))
        val got = to.importZip(zip.inputStream())
        val track = to.store.load(got.id)!!.audioTracks[0]
        assertEquals("the take that is there stays", listOf("prise1.wav"), track.otherTakes.map { it.file })
        assertEquals("prise3.wav", track.clip?.file)
        assertEquals(1, got.missingSounds)
    }

    /** A damaged project written again from its copy: the takes whose sound is still on the phone stay, the others go. */
    @Test
    fun aRepairedProjectKeepsOnlyTheTakesStillThere() {
        val catalog = ProjectCatalog(tmp.newFolder("projects"), File(tmp.root, "trash"), backup = File(tmp.root, "projects-backup"))
        val p = Project(name = "Voix").sanitized().addAudioTrack("Voix")!!
        val clips = (3 downTo 1).map { AudioClip("prise$it.wav", "Prise $it", 4.0, take = it) }
        val id = catalog.create(p.withAudioTrack(p.audioTracks[0].copy(clip = clips[0], previous = clips[1], older = clips.drop(2))))
        val folder = catalog.store.folder(id)
        File(folder, "samples").mkdirs()
        for (there in listOf("prise3.wav", "prise1.wav")) File(folder, "samples/$there").writeBytes(ByteArray(64))
        for (f in listOf(ProjectStore.MAIN, ProjectStore.BACKUP)) File(folder, f).writeText("{\"name\":")
        assertEquals("Voix" to 1, catalog.repairFromCopy(id))
        val track = catalog.store.load(id)!!.audioTracks[0]
        assertEquals("prise3.wav", track.clip?.file)
        assertEquals("the take that is there stays", listOf("prise1.wav"), track.otherTakes.map { it.file })
    }
}
