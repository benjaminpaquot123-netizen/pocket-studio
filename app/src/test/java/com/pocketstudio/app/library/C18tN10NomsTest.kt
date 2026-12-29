package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.FlacEncoder
import com.pocketstudio.app.human.BenchFlac
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectJson
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** Lot C18T-N10, point 1: « Un nom long coupé ne casse jamais un emoji. » The sounds the assistant puts in a new song. */
@RunWith(RobolectricTestRunner::class)
class C18tN10NomsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    @After
    fun noPack() {
        PackStore.dir(app).deleteRecursively()
    }

    /** 39 letters, then an emoji of two halves: cut at 40, half of it stays. */
    private fun long(letter: String) = letter.repeat(39) + "\uD83D\uDE00"

    /** The pack [id] on the phone: [files] (file to kind), each with a long name. */
    private fun put(id: String, vararg files: Pair<String, String>) {
        val wav = File(app.cacheDir, "n10-src.wav")
        FloatWav.write(wav, Pcm(FloatArray(2 * 4800) { k -> 0.4f * kotlin.math.sin(k * 0.05f) * (1f - k / 9600f) }, 2, 48_000))
        val flac = File(app.cacheDir, "n10-src.flac").also { FlacEncoder.encode(wav, it) }.readBytes()
        val folder = File(PackStore.dir(app), id).apply { mkdirs() }
        files.forEach { (f, _) -> File(folder, f).writeBytes(flac) }
        val sounds = files.joinToString(",") { (f, kind) -> """{"file":"$f","kind":"$kind","name":"${long(f.take(1))}"}""" }
        File(folder, "pack.json").writeText("""{"id":"$id","name":"Pack $id","bpm":174.0,"sounds":[$sounds],"version":1}""")
    }

    private fun waitFor(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!done() && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    /** The song [style] makes with its downloaded sounds. */
    private fun song(style: String): Project {
        BenchFlac(app, PackStore.dir(app)).register()
        val vm = SoundLibraryViewModel(app)
        vm.refreshPacks()
        waitFor { vm.packs.value.installed.isNotEmpty() }
        vm.chooseStyle(style)
        // The built-in kit is not rendered on this bench: only the lines with a sound of the pack.
        vm.wizard.value.rows.filterValues { it.sound?.ref !is SoundRef.Pack }.keys.forEach { vm.setRowEnabled(it, false) }
        var made: Project? = null
        vm.create { p, _, _ -> made = p }
        waitFor { made != null || vm.wizard.value.error != null }
        assertNull(vm.wizard.value.error)
        return made!!
    }

    /** The names cut in the song, each whole; [first] letters of the sounds that must be there. */
    private fun assertWholeNames(p: Project, vararg first: String) {
        val text = ProjectJson.encode(p)
        for (letter in first) {
            assertTrue("control: the sound « $letter » is in the song", letter.repeat(39) in text)
            assertEquals("half an emoji after « $letter »", emptyList<String>(), Regex(letter.repeat(39) + "(.{0,6})").findAll(text).map { it.groupValues[1] }.filter { it.isNotEmpty() && (it[0].isSurrogate() || it.startsWith("\\ud", true) || it[0] == '?') }.toList())
        }
    }

    @Test
    fun theLinesAndTheLoop() {
        put("sel_dnb", "Kick_1.flac" to "kick", "Snare_1.flac" to "snare", "Hat_1.flac" to "hat", "break.flac" to "loop", "Perc_1.flac" to "perc")
        assertWholeNames(song("dnb"), "S", "b")
    }

    @Test
    fun theVoice() {
        put("sel_drill", "Hat_1.flac" to "hat")
        put("voix_adlib", "brrr.flac" to "vocal")
        assertWholeNames(song("drill"), "b")
    }
}
