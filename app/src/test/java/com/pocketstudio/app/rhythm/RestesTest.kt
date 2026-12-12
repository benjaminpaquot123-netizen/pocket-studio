package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot RESTES: what was left of the composition and bench sorts. */
@RunWith(RobolectricTestRunner::class)
class RestesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Two scenes, the song A B, stopped. */
    private fun twoParts(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        return vm
    }

    /** R1 (C11): part B looping (« ▶ cette partie »), « ▶ le morceau » plays the song from bar 1, not from where it is. */
    @Test
    fun r1SongButtonDuringAPartLoopRestartsFromBarOne() {
        val vm = twoParts()
        vm.selectScene(1)
        vm.togglePart()
        assertTrue(vm.transport.value.playing)
        assertTrue(vm.loopPart.value)
        vm.playStartsForTest = mutableListOf()
        vm.toggleWholeSong()
        assertTrue("the song plays", vm.transport.value.playing)
        assertFalse("« ⟳ Partie » off", vm.loopPart.value)
        assertEquals("« ▶ le morceau » during B's loop: the song from its first part", listOf("song 0"), vm.playStartsForTest)
    }

    /** R1: after a « Jouer depuis… » choice, the part loop then « ▶ le morceau » start from the part chosen. */
    @Test
    fun r1PlayFromChoiceIsKeptAfterAPartLoop() {
        val vm = twoParts()
        vm.playSongPart(1)
        if (vm.transport.value.playing) vm.togglePlay()
        vm.selectScene(1)
        vm.togglePart()
        vm.playStartsForTest = mutableListOf()
        vm.toggleWholeSong()
        assertEquals("« Jouer depuis… › B » is a choice: kept", listOf("song 1"), vm.playStartsForTest)
    }

    /** R2 (S-g21): in a drill course, the unstyled tutorial project aims at drill's target (−8,5), not the default (−9). */
    @Test
    fun r2TutorialProjectAimsAtItsCourseStyle() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val p0 = vm.project.value.copy(style = null)
        val p = p0.copy(mixer = com.pocketstudio.model.LoudnessTargets.withTarget(p0.mixer, com.pocketstudio.model.LoudnessTarget.AUTO))
        assertEquals(com.pocketstudio.model.LoudnessTargets.DEFAULT_LUFS, vm.targetLufsOf(p)!!, 0f)
        vm.setCourseStyle("drill")
        assertEquals(-8.5f, vm.targetLufsOf(p)!!, 0f)
        assertEquals(-8.5f, com.pocketstudio.app.mixer.TargetPick.of(p, vm.courseStyleForTest).styleLufs, 0f)
        vm.setCourseStyle(null)
        assertEquals(com.pocketstudio.model.LoudnessTargets.DEFAULT_LUFS, vm.targetLufsOf(p)!!, 0f)
    }

    /** R3 (B4): a seat's acid draw is seeded: two runs with the same seed get the same acid sound (« un rejeu refait le même morceau »). */
    @Test
    fun r3SeededAcidDrawIsReplayable() {
        fun draw(): Any {
            File(app.filesDir, "projects").deleteRecursively()
            val vm = RhythmViewModel(app)
            vm.acidRandomForTest = kotlin.random.Random(1)
            repeat(3) { vm.randomAcid() }
            return vm.project.value.acid.sound
        }
        assertEquals("same seed, same acid", draw(), draw())
    }

    /** R4 (B7): the bench's M4A (raw 16-bit samples, the shadow muxer's) becomes a file that opens and plays. */
    @Test
    fun r4BenchM4aOpensAndPlays() {
        val dir = kotlin.io.path.createTempDirectory("r4").toFile()
        val m4a = File(dir, "morceau.m4a")
        val rate = 48_000
        val pcm = java.nio.ByteBuffer.allocate(rate * 2 * 2).order(java.nio.ByteOrder.LITTLE_ENDIAN)
        for (k in 0 until rate) { val v = (8000 * kotlin.math.sin(k * 2 * Math.PI * 440 / rate)).toInt().toShort(); pcm.putShort(v).putShort(v) }
        m4a.writeBytes(pcm.array())
        val made = com.pocketstudio.app.human.HumanTester.readableM4a(m4a, rate, 2)
        val out = if (made) m4a else File(dir, "morceau.wav")
        assertTrue("$out written", out.isFile)
        if (made) {
            // ffmpeg there (the bench machines): the real M4A passes the bench's own check.
            val script = listOf(File("../scripts/bench/m4a_check.py"), File("scripts/bench/m4a_check.py")).first { it.isFile }
            val p = ProcessBuilder("python3", script.path, "--readable", out.path).redirectErrorStream(true).start()
            val said = p.inputStream.bufferedReader().readText()
            p.waitFor()
            assertEquals("m4a_check --readable: $said", 0, p.exitValue())
        } else {
            // No ffmpeg (CI shards): the WAV fallback opens as audio, holds the whole second, and is not silent.
            javax.sound.sampled.AudioSystem.getAudioInputStream(out).use { a ->
                assertEquals(rate.toFloat(), a.format.sampleRate, 0f)
                assertEquals(2, a.format.channels)
                val bytes = a.readAllBytes()
                assertEquals(rate * 4, bytes.size)
                assertTrue("not silent", bytes.any { it != 0.toByte() })
            }
        }
        dir.deleteRecursively()
    }
}
