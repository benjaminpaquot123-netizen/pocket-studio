package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * CHERCHE-18, zone « rythme »: what a private render (freeze, « Capturer tout le morceau », the Guide's
 * « Écouter ») is told, against what the song plays. Red on the frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeRenduFideleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private data class Cmd(val target: Long, val type: Int, val value: Float, val a: Int, val b: Int)

    /** Keeps every command sent to a private engine, and what had been said when each render started. */
    private class Recorder : CommandSink {
        private val lock = Any()
        private val said = ArrayList<Cmd>()
        val rendered = ArrayList<List<Cmd>>()
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target != 0L) synchronized(lock) { said += Cmd(target, type, value, a, b) }
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = synchronized(lock) { next++ }
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = synchronized(lock) { next++ }
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            keep(target)
            return ExportResult.Ok
        }
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            keep(target)
            return FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        }
        override fun exportDestroy(target: Long) = Unit
        private fun keep(target: Long) = synchronized(lock) { rendered += said.filter { it.target == target }; Unit }
        fun renders() = synchronized(lock) { rendered.toList() }
    }

    private val sink = Recorder()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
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
        val id = "faithful-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        return RhythmViewModel(app).also { vm -> waitUntil("the project never opened") { vm.project.value.name == id } }
    }

    /** What the last private engine was told when it rendered. */
    private fun last(what: String): List<Cmd> {
        waitUntil("$what: nothing was rendered") { sink.renders().isNotEmpty() }
        return sink.renders().last()
    }

    private val notes = NoteClip(notes = listOf(Note(0, 96, 60)))

    // --- « Geler la piste »

    private fun frozen(p: Project): List<Cmd> {
        val vm = open(p)
        vm.freezeTrack(0)
        val said = last("freeze")
        waitUntil("the track was never frozen") { vm.freezing.value == null && Freeze.isFrozen(vm.project.value, 0) }
        return said
    }

    @Test
    fun theFrozenSoundIsNotTurnedDownByTheGeneralVolume() {
        val said = frozen(Project(mixer = Mixer(masterDb = -6f), song = listOf(SongPart(0)), synthNotes = notes))
        // The frozen sound plays through the master again: its general volume must not be in it.
        assertEquals(1f, said.last { it.type == CMD_MASTER && it.a == 0 }.value, 0.001f)
    }

    @Test
    fun theFrozenSoundDoesNotHoldTheWholeMixsFilterCurve() {
        val target = AutoTarget.live(AutoTarget.LIVE_FILTER)
        val said = frozen(
            Project(song = listOf(SongPart(0)), synthNotes = notes, automation = listOf(AutomationLane(target, songValues = List(16) { 0.2f }))),
        )
        assertEquals(emptyList<Cmd>(), said.filter { it.type == CMD_AUTOMATION_TARGET && it.b == target.pack() })
    }

    @Test
    fun control_atZeroDbTheFrozenSoundIsWhole() {
        val said = frozen(Project(song = listOf(SongPart(0)), synthNotes = notes))
        assertEquals(1f, said.last { it.type == CMD_MASTER && it.a == 0 }.value, 0.001f)
    }

    @Test
    fun control_theWholeMixsVolumeCurveIsLeftOut() {
        val target = AutoTarget(AutoTarget.VOLUME, Mixer.MASTER)
        val said = frozen(
            Project(song = listOf(SongPart(0)), synthNotes = notes, automation = listOf(AutomationLane(target, songValues = List(16) { 0.2f }))),
        )
        assertEquals(emptyList<Cmd>(), said.filter { it.type == CMD_AUTOMATION_TARGET && it.b == target.pack() })
    }

    // --- « Capturer tout le morceau »

    private fun twoScenes(shown: Int) = Project(
        scenes = listOf(Scene("A", synthNotes = notes), Scene("B", label = "Drop", synthNotes = NoteClip(notes = listOf(Note(0, 96, 72))))),
        scene = shown,
        synthNotes = if (shown == 1) NoteClip(notes = listOf(Note(0, 96, 72))) else notes,
        song = listOf(SongPart(0), SongPart(1)),
    )

    private val fade = AutoTarget(AutoTarget.VOLUME, Mixer.MASTER)

    /** A song that fades in, then comes back to full: heard in the song only, at its own bars. */
    private fun fadedIn() = twoScenes(shown = 1).copy(automation = listOf(AutomationLane(fade, songValues = List(32) { minOf(1f, it / 16f) })))

    /** The song's fade is in the private engine, which starts at the song's bar 1 unless told to leave the song. */
    private fun outsideTheSong(said: List<Cmd>): Boolean {
        assertTrue("the song's curve is not there: nothing to hear", said.any { it.type == CMD_AUTOMATION_TARGET && it.b == fade.pack() })
        return said.any { it.type == CMD_ARM_SCENE_SWAP && it.a == -1 && it.b == 3 }
    }

    @Test
    fun capturingAPartOfASongLeavesTheSongsPlace() {
        val vm = open(fadedIn())
        vm.resampleSong(1)
        assertTrue("the part shown is captured under the song's first bar", outsideTheSong(last("capture")))
    }

    @Test
    fun control_theLoopsExportLeavesTheSong() {
        val vm = open(fadedIn())
        vm.setExportWhat(ExportWhat.Loop)
        vm.exportWav()
        assertTrue("the loop is exported under the song's first bar", outsideTheSong(last("export")))
    }

    private fun multi() = Project(
        synthEngine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("piano-test", "Piano test"), synthNotes = notes, song = listOf(SongPart(0)),
    )

    @Test
    fun capturingWaitsForTheInstrumentBeingRead() {
        val vm = open(multi())
        waitUntil("the first reading never ended") { vm.multiLoading.value.isEmpty() }
        vm.holdMultiLoading("piano-test")
        vm.resampleSong(1)
        idle(3000)
        val early = sink.renders().size
        vm.holdMultiLoading(null)
        assertEquals("rendered before the instrument was in", 0, early)
    }

    @Test
    fun control_capturingRendersOnceTheInstrumentIsIn() {
        val vm = open(multi())
        waitUntil("the first reading never ended") { vm.multiLoading.value.isEmpty() }
        vm.resampleSong(1)
        last("capture")
    }

    // --- The Guide's « Écouter »

    private fun effectOfTheDrop(shown: Int): Float {
        val p = twoScenes(shown)
        val ch = InstrumentTrack.mixerChannel(0)
        val effect = Insert(EffectType.entries[1].ordinal, EffectType.entries[1].defaults, scenes = setOf(1))
        val withEffect = p.copy(
            mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(inserts = listOf(effect) + c.inserts.drop(1)) else c }),
        )
        val vm = open(withEffect)
        CoroutineScope(Dispatchers.Main).launch { vm.renderGuideAB(vm.project.value, vm.project.value) }
        waitUntil("nothing rendered") { sink.renders().size >= 2 }
        return sink.renders().last().last { it.type == CMD_INSERT_ON && it.a == ch * NativeEngine.INSERTS }.value
    }

    @Test
    fun theGuidePlaysTheDropWithItsOwnEffectWhateverSceneIsShown() = assertEquals(1f, effectOfTheDrop(shown = 0), 0f)

    @Test
    fun control_theGuidePlaysTheDropsEffectWhenTheDropIsShown() = assertEquals(1f, effectOfTheDrop(shown = 1), 0f)

    private companion object {
        // engine/NativeEngine.kt, private there.
        const val CMD_AUTOMATION_TARGET = 37
        const val CMD_ARM_SCENE_SWAP = 40
        const val CMD_MASTER = 67
        const val CMD_INSERT_ON = 69
    }
}
