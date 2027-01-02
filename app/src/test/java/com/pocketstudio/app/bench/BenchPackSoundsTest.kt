package com.pocketstudio.app.bench

import android.app.Application
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.model.StarterWizard
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.security.MessageDigest
import kotlin.math.roundToInt

/**
 * Lot BANC-SONS. D1: « Un morceau rendu par le banc en direct avec les packs présents joue les sons des packs, et pas
 * le kit intégré. » D3: « Deux plucks demandés dans deux packs différents donnent deux rendus différents, et chacun
 * joue le fichier de son pack (vérifié par empreinte). »
 */
@RunWith(RobolectricTestRunner::class)
class BenchPackSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun clean() {
        PackStore.dir(app).deleteRecursively()
        PackStore.resetDefaults(copy = true)
    }

    @After
    fun restore() {
        PackStore.dir(app).deleteRecursively()
        PackStore.resetDefaults(copy = null)
    }

    private fun sha(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    /** What the app hears of [file], back to 16-bit samples: its fingerprint. */
    private fun heard(file: File): String {
        val pcm = AudioDecoder.decode(app, Uri.fromFile(file))
        val out = java.nio.ByteBuffer.allocate(pcm.data.size * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        for (v in pcm.data) out.putShort((v * 32768f).roundToInt().coerceIn(-32768, 32767).toShort())
        return sha(out.array())
    }

    @Test
    fun aStyleOpensWithTheDefaultSoundsOfItsPacksReadable() {
        val index = app.assets.open("${PackStore.DEFAULTS}/index.txt").bufferedReader().readLines().map { it.substringBefore(' ') }.filter { '/' in it }
        val inApp = index.map { it.substringBefore('/') }.toSet()
        val style = StarterWizard.STYLES.first { s -> Regex("[a-z0-9_]+").findAll(s.toString()).any { it.value in inApp } }
        val packs = Regex("[a-z0-9_]+").findAll(style.toString()).map { it.value }.filter { it in inApp }.toSet()
        val files = index.filter { it.substringBefore('/') in packs }
        // Fresh review: nothing on disk before prepare, so it is prepare that brings them.
        assertTrue("${style.id}: no pack before", files.none { File(PackStore.dir(app), it).exists() })
        BenchPackSounds(app, decode = null).prepare(style)
        assertTrue("${style.id}: its default packs are installed before its song opens", files.isNotEmpty() && files.all { File(PackStore.dir(app), it).isFile })
        for (f in files) {
            val pcm = AudioDecoder.decode(app, Uri.fromFile(File(PackStore.dir(app), f)))
            assertTrue("$f is read", pcm.data.size >= pcm.channels)
        }
    }

    @Test
    fun twoPlucksOfTwoPacksAreEachTheirOwnFile() {
        // Same length, rate and channels (as every pluck of the sel_* packs): only their content differs.
        val made = HashMap<String, BenchPackSounds.Decoded>()
        for ((pack, seed) in listOf("pack_a" to 1L, "pack_b" to 2L)) {
            val f = File(PackStore.dir(app), "$pack/pluck_01.flac").apply { parentFile!!.mkdirs() }
            f.writeBytes(flacHead(48_000, 2, 9_600) + ByteArray(64) { seed.toByte() })
            val r = java.util.Random(seed)
            made[f.path] = BenchPackSounds.Decoded(48_000, 2, ByteArray(9_600 * 2 * 2).also(r::nextBytes))
        }
        BenchPackSounds(app) { made[it.path] }.prepare(setOf("pack_a", "pack_b"))
        val a = File(PackStore.dir(app), "pack_a/pluck_01.flac")
        val b = File(PackStore.dir(app), "pack_b/pluck_01.flac")
        assertNotEquals("two plucks of two packs sound different", heard(a), heard(b))
        assertEquals("pack_a's pluck plays its own file", sha(made.getValue(a.path).pcm16), heard(a))
        assertEquals("pack_b's pluck plays its own file", sha(made.getValue(b.path).pcm16), heard(b))
    }

    /** « fLaC » and a STREAMINFO block (16 bits a sample): what BenchFlac reads of a file. */
    private fun flacHead(rate: Int, channels: Int, frames: Long): ByteArray {
        val info = ByteArray(34)
        val v = (rate.toLong() shl 44) or ((channels - 1).toLong() shl 41) or (15L shl 36) or frames
        for (k in 0 until 8) info[10 + k] = (v ushr (56 - 8 * k)).toByte()
        return "fLaC".toByteArray(Charsets.US_ASCII) + byteArrayOf(0x80.toByte(), 0, 0, 34) + info
    }
}
