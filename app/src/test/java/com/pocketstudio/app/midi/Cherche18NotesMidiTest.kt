package com.pocketstudio.app.midi

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.instrumentTracks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone « notes »: defects of a MIDI keyboard, each proven by a red test (nothing repaired here). */
@RunWith(RobolectricTestRunner::class)
class Cherche18NotesMidiTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()
    private val scope = CoroutineScope(Dispatchers.Unconfined)

    /** What the live engine is told: note on / off and the keyboard's expression, per track. */
    private class Sink : CommandSink {
        data class Post(val type: Int, val value: Float, val a: Int)
        val posts = java.util.Collections.synchronizedList(ArrayList<Post>())
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit

        /** The last value of expression [kind] on [track] (0 when never set: the engine's own start). */
        fun expression(kind: Int, track: Int = 0): Float = synchronized(posts) { posts.lastOrNull { it.type == 60 && it.a == ((track shl 16) or kind) }?.value ?: 0f }
        /** The notes still sounding on [track], as the engine counts them. */
        fun sounding(track: Int = 0): Set<Int> = synchronized(posts) {
            val on = HashSet<Int>()
            posts.forEach { if (it.a shr 16 == track) { if (it.type == 16) on += it.a and 0xFFFF; if (it.type == 17) on -= it.a and 0xFFFF } }
            on
        }
    }

    private val sink = Sink()

    @Before
    fun engine() { NativeEngine.sink = sink; NativeEngine.liveTrack = 0 }

    @After
    fun close() {
        scope.cancel()
        try { screens.closeAll() } finally { NativeEngine.sink = null }
    }

    private fun midi(): MidiViewModel = screens.open { MidiViewModel(app) }
    private fun MidiViewModel.send(vararg b: Int) = receiveForTest(ByteArray(b.size) { b[it].toByte() })

    private fun open(p: Project = Project(name = "Midi").sanitized()): RhythmViewModel {
        val id = "midi-c18-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        return screens.open { RhythmViewModel(app) }
    }

    /** As AppRoot wires them (the part these tests need). */
    private fun wire(midi: MidiViewModel, vm: RhythmViewModel) {
        scope.launch {
            midi.commands.collect { c ->
                when (c) {
                    is MidiCommand.Note -> vm.midiNote(c.channel, c.pitch, c.velocity, c.on)
                    is MidiCommand.Control -> vm.midiControl(c.channel, c.controller, c.value)
                    else -> Unit
                }
            }
        }
    }

    /** The keyboard unplugged with the pedal down: the pedal is up (else every key played next rings on). */
    @Test
    fun unpluggingWithThePedalDownLetsThePedalUp() {
        val m = midi()
        m.send(0xB0, 64, 127)
        assertEquals("witness: the pedal is down", 1f, sink.expression(NativeEngine.EXPR_SUSTAIN), 0f)
        m.disconnect()
        assertEquals("the pedal stays down without a keyboard", 0f, sink.expression(NativeEngine.EXPR_SUSTAIN), 0f)
    }

    /** The keyboard unplugged with the pitch wheel pushed: the notes are in tune again. */
    @Test
    fun unpluggingWithTheWheelPushedPutsTheKeysInTune() {
        val m = midi()
        m.send(0xE0, 0x7F, 0x7F)
        assertTrue("witness: the wheel is pushed", sink.expression(NativeEngine.EXPR_BEND) > 1.9f)
        m.disconnect()
        assertEquals("every key stays two semitones up", 0f, sink.expression(NativeEngine.EXPR_BEND), 1e-3f)
    }

    /** A key held while « Apprendre mes pads » starts: letting it go ends its note. */
    @Test
    fun aKeyLetGoWhileLearningPadsEndsItsNote() {
        val m = midi()
        m.send(0x90, 62, 100)
        assertEquals("witness: the key sounds", setOf(62), sink.sounding())
        m.learnPads(true)
        m.send(0x80, 62, 0)
        m.learnPads(false)
        assertEquals("the note rings on with no key down", emptySet<Int>(), sink.sounding())
    }

    /** « Associe un bouton » with the modulation wheel: the link shown in the list works. */
    @Test
    fun theModWheelLinkedToASettingMovesIt() {
        val vm = open()
        val target = AutoTarget(AutoTarget.VOLUME, ch = 0)
        vm.learn(target)
        vm.midiControl(0, MidiViewModel.CC_MOD_WHEEL, 64)
        assertNotNull("witness: the link is listed", vm.project.value.midiMap.firstOrNull { it.controller == MidiViewModel.CC_MOD_WHEEL && it.target == target })
        vm.midiControl(0, MidiViewModel.CC_MOD_WHEEL, 0)
        val low = vm.project.value.mixer.channels[0].volume
        vm.midiControl(0, MidiViewModel.CC_MOD_WHEEL, 127)
        assertTrue("the wheel linked to the volume does not move it", vm.project.value.mixer.channels[0].volume > low)
    }

    /** The same with an ordinary knob: moves it (the scaffolding is right). */
    @Test
    fun witnessAKnobLinkedToASettingMovesIt() {
        val vm = open()
        vm.learn(AutoTarget(AutoTarget.VOLUME, ch = 0))
        vm.midiControl(0, 21, 64)
        vm.midiControl(0, 21, 0)
        val low = vm.project.value.mixer.channels[0].volume
        vm.midiControl(0, 21, 127)
        assertTrue(vm.project.value.mixer.channels[0].volume > low)
    }

    /** Pedal down on a track, another track chosen, pedal up: no track keeps its pedal down (witness). */
    @Test
    fun witnessChangingTrackLetsThePedalUp() {
        val vm = open(Project(name = "Midi").addTrack("Deux")!!.sanitized())
        val m = midi()
        wire(m, vm)
        m.send(0xB0, 64, 127)
        vm.selectTrack(vm.project.value.instrumentTracks.last().id)
        m.send(0xB0, 64, 0)
        for (id in 0 until InstrumentTrack.MAX) assertEquals("track $id", 0f, sink.expression(NativeEngine.EXPR_SUSTAIN, id), 0f)
    }
}
