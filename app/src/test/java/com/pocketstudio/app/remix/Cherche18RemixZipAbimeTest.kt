package com.pocketstudio.app.remix

import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.Remix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream
import java.io.File

/** Defect hunt 18, remix: a .zip that carries its song, imported where that song is only half there. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixZipAbimeTest {
    @get:Rule val tmp = TemporaryFolder()

    private val stems by lazy { File(tmp.root, "stems-there") }

    private fun song(dir: File, says: String) {
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeText("$says $it") }
        StemStore.commit(dir, "Chanson", 30.0, com.pocketstudio.app.remix.SongInfo(120.0, 0.0, null, false))
    }

    private fun zip(): ByteArray {
        val here = tmp.newFolder("stems-here")
        song(File(here, "abc123"), "zip")
        val from = ProjectCatalog(tmp.newFolder("a-projects"), File(tmp.root, "a-trash"), here)
        val id = from.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        return ByteArrayOutputStream().also { from.exportZip(id, it) }.toByteArray()
    }

    private fun imported(): StemSet? {
        ProjectCatalog(tmp.newFolder("b-projects"), File(tmp.root, "b-trash"), stems).importZip(zip().inputStream())
        return StemStore.read(File(stems, "abc123"))
    }

    /** The app was killed between the folder's rename and its card (SeparationService): four tracks, no card. */
    @Test fun aSongWithoutItsCardIsRepairedByTheZip() {
        song(File(stems, "abc123"), "phone")
        File(stems, "abc123/stems.json").delete()
        assertNotNull("the .zip brought the song, the project still says it is not on the phone", imported())
    }

    @Test fun aSongMissingATrackIsRepairedByTheZip() {
        song(File(stems, "abc123"), "phone")
        File(stems, "abc123/vocals.wav").delete()
        assertNotNull("the .zip brought the song, the project still says it is not on the phone", imported())
    }

    @Test fun aSongNotThereComesWithTheZip() = assertNotNull(imported())

    @Test fun aWholeSongIsKept() {
        song(File(stems, "abc123"), "phone")
        assertNotNull(imported())
        assertEquals("phone vocals", File(stems, "abc123/vocals.wav").readText())
    }
}
