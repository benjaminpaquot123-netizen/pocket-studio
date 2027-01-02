package com.pocketstudio.app

import com.pocketstudio.app.rhythm.ZipPack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class ZipPackTest {
    private fun zip(vararg entries: Pair<String, ByteArray>): ByteArray {
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { z ->
            entries.forEach { (name, data) ->
                z.putNextEntry(ZipEntry(name))
                z.write(data)
                z.closeEntry()
            }
        }
        return bytes.toByteArray()
    }

    private val exts = setOf("wav", "mp3")

    @Test
    fun keepsOnlyAudioUnderSafeNames() {
        val root = Files.createTempDirectory("zp").toFile()
        val dir = File(root, "pack")
        val data = zip(
            "Kit/Snare.wav" to byteArrayOf(1, 2), "Kit/kick.WAV" to byteArrayOf(3), "readme.txt" to byteArrayOf(4),
            "../../evil.wav" to byteArrayOf(5), "__MACOSX/Kit/._kick.wav" to byteArrayOf(6), "Kit/" to ByteArray(0),
        )
        val files = ZipPack.extractAudio(data.inputStream(), dir, 16, exts)
        assertEquals(listOf("evil.wav", "kick.WAV", "Snare.wav"), files.map { it.second })
        assertTrue(files.all { it.first.parentFile == dir })
        assertFalse(File(root.parentFile, "evil.wav").exists())
        assertEquals(3, files.first { it.second == "kick.WAV" }.first.readBytes().single().toInt())
        assertEquals(2, ZipPack.extractAudio(data.inputStream(), dir, 2, exts).size)
        root.deleteRecursively()
    }

    @Test
    fun aLimitKeepsTheFirstNamesNotTheFirstInTheArchive() {
        val dir = Files.createTempDirectory("zp").toFile()
        val data = zip("d.wav" to byteArrayOf(4), "b.wav" to byteArrayOf(2), "c.wav" to byteArrayOf(3), "a.wav" to byteArrayOf(1))
        val files = ZipPack.extractAudio(data.inputStream(), dir, 2, exts)
        assertEquals(listOf("a.wav", "b.wav"), files.map { it.second })
        assertEquals(listOf(1, 2), files.map { it.first.readBytes().single().toInt() })
        assertEquals(2, dir.listFiles()!!.size)  // the others were not left behind
        dir.deleteRecursively()
    }

    /** AUDIT-3-3 / REV-221: an ignored entry is never inflated (its broken data does not stop the pack). */
    @Test
    fun anIgnoredEntryIsNeverInflated() {
        val dir = Files.createTempDirectory("zp").toFile()
        val data = zip("notes.txt" to ByteArray(5000) { (it % 7).toByte() }, "a.wav" to byteArrayOf(1))
        // The first byte of notes.txt's deflate data: an invalid block type, read only if it is inflated.
        val start = 30 + "notes.txt".length
        data[start] = 0xFF.toByte()
        val files = ZipPack.extractAudio(data.inputStream(), dir, 16, exts)
        assertEquals(listOf("a.wav"), files.map { it.second })
        dir.deleteRecursively()
    }

    /** REV-76: an archive of countless entries is refused, not walked to its end. */
    @Test(expected = ZipPack.TooBigException::class)
    fun tooManyEntriesAreRefused() {
        val dir = Files.createTempDirectory("zp").toFile()
        try {
            val entries = (0..ZipPack.MAX_ENTRIES).map { "f$it.txt" to ByteArray(0) }.toTypedArray()
            ZipPack.extractAudio(zip(*entries).inputStream(), dir, 16, exts)
        } finally {
            assertFalse(dir.exists())
            dir.parentFile.listFiles()!!.filter { it.name.startsWith(dir.name) }.forEach { it.deleteRecursively() }
        }
    }
}
