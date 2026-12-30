package com.pocketstudio.app.remix

import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectCatalog
import com.pocketstudio.model.Remix
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.ByteArrayOutputStream
import java.io.File

/** Lot P-05, C18-remix-149: a .zip that carries its song, imported where the phone holds only part of that song. */
@RunWith(RobolectricTestRunner::class)
class P05ZipSongTest {
    @get:Rule val tmp = TemporaryFolder()

    private val stems by lazy { File(tmp.root, "stems-there") }
    private val there by lazy { File(stems, "abc123") }

    private fun song(dir: File, says: String) {
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeText("$says $it") }
        StemStore.commit(dir, "Chanson", 30.0, SongInfo(120.0, 0.0, null, false))
    }

    /** [spoil]: what the .zip's own song lacks. */
    private fun zip(spoil: (File) -> Unit = {}): ByteArray {
        val here = tmp.newFolder("stems-here")
        song(File(here, "abc123"), "zip")
        spoil(File(here, "abc123"))
        val from = ProjectCatalog(tmp.newFolder("a-projects"), File(tmp.root, "a-trash"), here)
        val id = from.create(Project(name = "Remix", remix = Remix(setId = "abc123", name = "Chanson")))
        return ByteArrayOutputStream().also { from.exportZip(id, it) }.toByteArray()
    }

    private fun imported(spoil: (File) -> Unit = {}): StemSet? {
        ProjectCatalog(tmp.newFolder("b-projects"), File(tmp.root, "b-trash"), stems).importZip(zip(spoil).inputStream())
        assertEquals("nothing is left aside", listOf("abc123"), stems.list().orEmpty().toList())
        return StemStore.read(there)
    }

    @Test
    fun aSongWithoutItsCardIsRepairedByTheZip() {
        song(there, "phone")
        File(there, "stems.json").delete()
        assertNotNull("the .zip brought the song, the project still says it is not on the phone", imported())
        assertEquals("zip vocals", File(there, "vocals.wav").readText())
    }

    @Test
    fun aSongMissingATrackIsRepairedByTheZip() {
        song(there, "phone")
        File(there, "vocals.wav").delete()
        assertNotNull("the .zip brought the song, the project still says it is not on the phone", imported())
    }

    @Test
    fun aSongWithAnEmptyTrackIsRepairedByTheZip() {
        song(there, "phone")
        File(there, "bass.wav").writeText("")
        imported()
        assertEquals("zip bass", File(there, "bass.wav").readText())
    }

    @Test
    fun control_aSongNotThereComesWithTheZip() = assertNotNull(imported())

    @Test
    fun control_aWholeSongIsKept() {
        song(there, "phone")
        assertNotNull(imported())
        assertEquals("phone vocals", File(there, "vocals.wav").readText())
    }

    /** A .zip whose own song is not whole never takes the place of what the phone has. */
    @Test
    fun control_aZipThatLacksATrackReplacesNothing() {
        song(there, "phone")
        File(there, "stems.json").delete()
        assertNull(imported { File(it, "drums.wav").delete() })
        assertEquals("phone vocals", File(there, "vocals.wav").readText())
    }
}
