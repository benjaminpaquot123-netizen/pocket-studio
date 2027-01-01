package com.pocketstudio.model

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** REP-GEL, S-n4-3: « Un son manquant que seule une version gardée nomme est signalé comme les autres. », a song's file brought in. */
class RepGelImportTest {
    private val dir: File = Files.createTempDirectory("repgel").toFile()
    private val catalog = ProjectCatalog(File(dir, "projects"), File(dir, "trash"))

    @After
    fun clean() {
        dir.deleteRecursively()
    }

    /** A song without any sound of its own, a version of it kept with one on a pad. */
    private fun song(): Project {
        val drums = DrumPattern().withSample(0, PadSample("vieux.wav", "Vieux"))
        return Project(name = "Voix", songVersions = listOf(SongVersion(song = listOf(SongPart(0)), scenes = listOf(Scene("A", drums = drums))))).sanitized()
    }

    private fun broughtIn(vararg sounds: String): ImportedProject {
        val zip = ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use { z ->
                z.putNextEntry(ZipEntry("project.json")); z.write(ProjectJson.encode(song()).toByteArray()); z.closeEntry()
                sounds.forEach { z.putNextEntry(ZipEntry("samples/$it")); z.write(1); z.closeEntry() }
            }
        }
        return catalog.importZip(zip.toByteArray().inputStream())
    }

    @Test
    fun aSoundOnlyAKeptVersionNamesIsCounted() {
        assertTrue("control: only the version names it", "vieux.wav" in song().versionSampleFiles && "vieux.wav" !in song().sampleFiles)
        val got = broughtIn()
        assertEquals(1, got.missingSounds)
        assertFalse("no version still asks for it", "vieux.wav" in catalog.store.load(got.id)!!.versionSampleFiles)
    }

    @Test
    fun control_aSoundThatCameWithItIsNotMissing() {
        val got = broughtIn("vieux.wav")
        assertEquals(0, got.missingSounds)
        assertTrue("vieux.wav" in catalog.store.load(got.id)!!.versionSampleFiles)
    }
}
