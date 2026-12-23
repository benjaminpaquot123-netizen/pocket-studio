package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18T-40: a MIDI keyboard unplugged or read while learning leaves nothing ringing (C18-notes-13, 17, 18). */
@RunWith(RobolectricTestRunner::class)
class C18t40KeyboardTest {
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

    /** A key pressed to be learnt, let go while learning: it never sounded, nothing is said of it (witness). */
    @Test
    fun witnessAKeyPressedToBeLearntPlaysNothing() {
        val m = midi()
        m.learnPads(true)
        m.send(0x90, 62, 100)
        m.send(0x80, 62, 0)
        assertEquals("nothing is sent to the synth", emptyList<Sink.Post>(), sink.posts.filter { it.type == 16 || it.type == 17 })
        m.learnPads(false)
        m.send(0x90, 62, 100)
        assertEquals("then it plays again", setOf(62), sink.sounding())
        m.send(0x80, 62, 0)
        assertEquals(emptySet<Int>(), sink.sounding())
    }

    /** A « tenir » pad of Pad Live held while « Apprendre mes pads » starts, or while the keyboard is unplugged: let go too. */
    @Test
    fun aHeldPadIsLetGoWhileLearningAndWhenUnplugged() {
        val m = midi()
        m.padsToDrums = false
        val heard = java.util.Collections.synchronizedList(ArrayList<MidiCommand>())
        scope.launch { m.commands.collect { heard += it } }
        m.send(0x99, 36, 100)
        val pad = heard.filterIsInstance<MidiCommand.Pad>().single().index
        m.learnPads(true)
        m.send(0x89, 36, 0)
        m.learnPads(false)
        assertEquals("let go while learning", listOf(pad), heard.filterIsInstance<MidiCommand.PadUp>().map { it.index })
        m.send(0x99, 36, 100)
        m.disconnect()
        assertEquals("let go when unplugged", listOf(pad, pad), heard.filterIsInstance<MidiCommand.PadUp>().map { it.index })
    }

    /** The wheels and the pedal at rest: unplugging sends nothing to the synth (the screen's own wheel is left alone). */
    @Test
    fun witnessUnpluggingAtRestTouchesNothing() {
        val m = midi()
        m.send(0xB0, 1, 90)
        m.send(0xB0, 1, 0)
        sink.posts.clear()
        m.disconnect()
        assertEquals(emptyList<Sink.Post>(), sink.posts.filter { it.type == 60 })
    }
}
