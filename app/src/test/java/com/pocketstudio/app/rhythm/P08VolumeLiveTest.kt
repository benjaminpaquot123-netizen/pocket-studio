package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.TargetChoice
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-08 (C18-rythme-396, S-81-4): what makes the live gain found again on its own. */
@RunWith(RobolectricTestRunner::class)
class P08VolumeLiveTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Counts the private engines and their renders; reports a Drop-aimed render with a +3.5 dB drive. */
    private class EstimateSink : CommandSink {
        @Volatile var exports = 0
        /** The private engines aimed at the whole song: their report knows no loud part (OfflineRenderer). */
        val whole: MutableSet<Long> = java.util.Collections.synchronizedSet(mutableSetOf())
        @Volatile var reportOnly = 0
        @Volatile var arrays = 0
        @Volatile var knownDrive: Float? = null
        @Volatile var knownLevels = 0
        @Volatile var knownLevel: Float? = null
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == CMD_MASTER && a == 8) knownDrive = value
            if (target != 0L && type == CMD_MASTER_PRO && a == 2) if (value > 0.5f) whole.add(target) else whole.remove(target)
            if (target == 0L && type == CMD_MASTER && a == 10) {
                knownLevels++
                knownLevel = value
            }
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long {
            exports++
            return next++
        }
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            arrays++
            return FloatArray(2 * 4800)
        }
        override fun exportRenderReportOnly(target: Long, frames: Long, tailFrames: Long): Boolean {
            reportOnly++
            return true
        }
        override fun exportReport(target: Long): FloatArray = 
            if (target in whole) floatArrayOf(-14f, -1.2f, 8f, 48000f, -3f, 0f, -1000f, 0f)
            else floatArrayOf(-9f, -1.2f, 8f, 48000f, 3.5f, 0.5f, -8f, 1f)
        override fun exportDestroy(target: Long) = Unit
        override fun sceneSwaps(): Int = 0
    }

    private val sink = EstimateSink()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "drive-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.song.size == p.song.size && vm.project.value.mixVersion == p.mixVersion }
        return vm
    }

    /** An assistant's song (a style, a song) of mix version [mix]. */
    private fun song(mix: Int) = Project(
        style = "techno",
        mixVersion = mix,
        synthNotes = NoteClip(notes = listOf(Note(0, 4, 60))),
        song = listOf(SongPart(0), SongPart(0)),
    )

    private fun estimate(vm: RhythmViewModel) {
        val done = Thread { runBlocking { vm.awaitLiveDriveForTest() } }
        done.start()
        waitUntil("the estimate never ended") { !done.isAlive }
    }

    private fun key(p: Project) = RhythmViewModel(app).liveSoundKeyOf(p)

    /** S-81-4: from one free value to another, the song started right after. */
    @Test
    fun aFreeTargetChangedIsHeardFromTheFirstBar() {
        fun free(lufs: Float) = song(Project.MIX_V4).let { it.copy(mixer = LoudnessTargets.choose(it.mixer, TargetChoice.FREE, lufs)) }
        val vm = open(free(-9f))
        assertTrue("another free value is another sound", vm.liveSoundKeyOf(free(-9f)) != vm.liveSoundKeyOf(free(-14f)))
        val counted = sink.exports
        vm.chooseLoudnessTarget(TargetChoice.FREE, -14f)
        waitUntil("the gain was not looked for again") { sink.exports > counted }
        estimate(vm)  // ended before the engine's stand-in goes
    }

    /** C18-rythme-396. */
    @Test
    fun anotherKitMakesTheGainFoundAgain() {
        val p = song(Project.MIX_V4)
        val pad = p.drums.lanes[0]
        assertTrue("the kit", key(p) != key(p.copy(kitVersion = p.kitVersion + 1)))
        assertTrue("a pad's voice", key(p) != key(p.copy(padVoices = mapOf(0 to PadVoice(PadVoice.BASS_808)))))
        assertTrue("a pad's own sound", key(p) != key(p.copy(drums = p.drums.copy(lanes = listOf(pad.copy(sample = PadSample("kick.wav", "Kick"))) + p.drums.lanes.drop(1)))))
    }

    /** DECISIONS.md: never on a fader, a mute or a solo; nor on a hit written. */
    @Test
    fun control_aFaderOrAHitKeepsTheGain() {
        val p = song(Project.MIX_V4)
        val ch = p.mixer.channels
        assertEquals("fader", key(p), key(p.copy(mixer = p.mixer.copy(channels = listOf(ch[0].copy(volume = 0.3f, mute = true, solo = true)) + ch.drop(1)))))
        assertEquals("hit", key(p), key(p.copy(drums = p.drums.toggle(0, 3))))
    }

    private companion object {
        /** NativeEngine's CMD_MASTER (setKnownDrive: its a = 8) and CMD_MASTER_PRO (setTargetWholeSong: a = 2). */
        const val CMD_MASTER = 67
        const val CMD_MASTER_PRO = 190
    }
}
