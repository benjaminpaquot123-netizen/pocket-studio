package com.pocketstudio.app.library

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PackSound
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.security.MessageDigest

/**
 * Lot SONS-D-OFFICE, D1: « J'installe l'appli, sans réseau, je choisis un style : j'entends déjà ses vrais sons de batterie. »
 * The default sounds of the styles travel in the app (assets packs-defaut/, taken at build time from the published
 * packs, the list in app/build.gradle.kts) and the packs they come from are installed on the first look.
 * Fails when the build could not reach the published packs (the build itself passes).
 */
@RunWith(RobolectricTestRunner::class)
class DefaultSoundsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** "<pack>/<file>" → sha256, from app/build.gradle.kts (default-sounds:begin … end). */
    private val listed: Map<String, String> by lazy {
        val lines = File("build.gradle.kts").readLines()
        val from = lines.indexOfFirst { it.trim() == "// default-sounds:begin" }
        val to = lines.indexOfFirst { it.trim() == "// default-sounds:end" }
        assertTrue("default-sounds block in app/build.gradle.kts", from in 0 until to)
        lines.subList(from + 1, to).map { it.trim() }.filter { Regex("""^[a-z0-9_]+/[A-Za-z0-9_.-]+ [0-9a-f]{64}$""").matches(it) }
            .associate { it.substringBefore(' ') to it.substringAfter(' ') }
    }

    private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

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

    @Test
    fun theAppCarriesEveryDefaultSound() {
        assertTrue("the list holds the styles' sounds", listed.size >= 100)
        val index = app.assets.open("${PackStore.DEFAULTS}/index.txt").bufferedReader().readLines().filter { it.isNotBlank() }
        val inApp = index.associate { it.substringBefore(' ') to it.substringAfter(' ') }
        val missing = listed.keys - inApp.keys
        assertTrue("sounds the build could not take from the published packs: $missing", missing.isEmpty())
        assertEquals(listed, inApp)
        for ((path, sha) in listed) assertEquals(path, sha, sha256(app.assets.open("${PackStore.DEFAULTS}/$path").use { it.readBytes() }))
        val total = listed.keys.sumOf { app.assets.open("${PackStore.DEFAULTS}/$it").use { s -> s.readBytes().size.toLong() } }
        assertTrue("at most 6 MB in the app: $total", total <= 6_000_000)
    }

    @Test
    fun thePacksAreInstalledWithNoNetwork() {
        val installed = PackStore.installed(app)
        val byPack = listed.keys.groupBy({ it.substringBefore('/') }, { it.substringAfter('/') })
        for ((id, files) in byPack) {
            val m = installed.firstOrNull { it.id == id }
            assertTrue("$id installed", m != null)
            assertEquals(id, files.toSet(), m!!.sounds.map { it.file }.toSet())
            // Version 0: the whole pack stays offered as an update.
            assertEquals(id, 0, m.version)
            for (f in files) assertTrue("$id/$f on disk", PackStore.file(app, id, PackSound(f, "", "")).isFile)
        }
    }

    @Test
    fun aRealPackIsNeverOverwritten() {
        val id = listed.keys.first().substringBefore('/')
        val real = File(PackStore.dir(app), id).apply { mkdirs() }
        File(real, "own_01.flac").writeBytes(ByteArray(10))
        File(real, "pack.json").writeText("""{"id":"$id","name":"Real","version":7,"sounds":[{"file":"own_01.flac","kind":"kick","name":"Own"}]}""")
        val m = PackStore.installed(app).first { it.id == id }
        assertEquals(7, m.version)
        assertEquals(listOf("own_01.flac"), m.sounds.map { it.file })
    }

    @Test
    fun aDeletedDefaultPackStaysDeleted() {
        val id = listed.keys.first().substringBefore('/')
        assertTrue(PackStore.installed(app).any { it.id == id })
        PackStore.delete(app, id)
        PackStore.resetDefaults(copy = true, forget = false)
        assertFalse(PackStore.installed(app).any { it.id == id })
    }

    /** Fresh review: a download in progress (<id>.part) is never touched, and the pack is copied on a later launch. */
    @Test
    fun aDownloadInProgressIsLeftAloneAndTheDefaultsComeLater() {
        val id = listed.keys.first().substringBefore('/')
        val part = File(PackStore.dir(app), "$id.part").apply { mkdirs() }
        File(part, "being_downloaded.flac").writeBytes(ByteArray(10))
        assertFalse(PackStore.installed(app).any { it.id == id })
        assertTrue("the download's files stay", File(part, "being_downloaded.flac").isFile)
        // The download went away (cancelled): the next launch brings the default sounds.
        part.deleteRecursively()
        PackStore.resetDefaults(copy = true, forget = false)
        assertTrue(PackStore.installed(app).any { it.id == id })
    }

    @Test
    fun offInTestsUnlessAsked() {
        PackStore.resetDefaults(copy = null)
        // Robolectric with no bench option: the screens and tests see no pack (deterministic captures).
        if (System.getProperty("ps.defaultSounds") != "1") assertTrue(PackStore.installed(app).isEmpty())
    }
}
