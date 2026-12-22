package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: suspicions read in the code, played. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeSoupconsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun vm(prepare: (Project) -> Project = { it }): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.playingForTest = true; it.session.edit { p -> prepare(p) } }
    }

    private fun waitUntil(what: () -> String, seconds: Int = 60, check: () -> Boolean) {
        val until = System.currentTimeMillis() + seconds * 1000L
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    /** A take from a MIDI keyboard unplugged with (or without) its pedal down, then a short note on the screen's keys. */
    private fun shortNoteAfterUnplugging(pedal: Boolean): Note {
        NativeEngine.sink = BenchEngine()
        val vm = vm()
        val midi = MidiViewModel(app)
        // As AppRoot hands them over.
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch {
            midi.commands.collect { c ->
                when (c) {
                    is MidiCommand.Note -> vm.midiNote(c.channel, c.pitch, c.velocity, c.on)
                    is MidiCommand.Control -> vm.midiControl(c.channel, c.controller, c.value)
                    else -> Unit
                }
            }
        }
        try {
            vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
            fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
            at(0.0)
            if (pedal) midi.receiveForTest(byteArrayOf(0xB0.toByte(), 64, 127))
            midi.receiveForTest(byteArrayOf(0x90.toByte(), 60, 100))
            pass(50)
            at(1.0)
            midi.disconnect()
            pass(50)
            at(4.0); vm.synthNoteOn(67, 0.8f)
            at(5.0); vm.synthNoteOff(67)
            at(12.0)
            vm.recordTake(com.pocketstudio.app.record.TakeSource.KEYS)
            val notes = vm.project.value.synthNotes.notes
            return notes.firstOrNull { it.pitch == 67 } ?: throw AssertionError("not recorded: $notes")
        } finally {
            scope.cancel()
        }
    }

    /** The keyboard unplugged with its pedal down: the keys of the screen are not held by a pedal that is gone. */
    @Test
    fun aPedalHeldWhenTheKeyboardIsUnpluggedIsLetGo() =
        assertEquals("ticks of the short note", NoteClip.TICKS_PER_STEP, shortNoteAfterUnplugging(pedal = true).length)

    @Test
    fun control_unpluggedWithoutThePedal() =
        assertEquals("ticks of the short note", NoteClip.TICKS_PER_STEP, shortNoteAfterUnplugging(pedal = false).length)

    /** « Accords » after « Arpège » on the same track: chords, no longer an arpeggio. */
    @Test
    fun chordsMadeAfterAnArpeggioArePlayedAsChords() {
        val vm = vm()
        vm.applyArpeggio(Progression.Pop)
        assertEquals("the arpeggio", ArpMode.UpDown, vm.project.value.synthNotes.performance.arp)
        vm.applyProgression(Progression.Pop)
        assertEquals("still arpeggiated", ArpMode.Off, vm.project.value.synthNotes.performance.arp)
    }

    @Test
    fun control_chordsMadeFirstArePlayedAsChords() {
        val vm = vm()
        vm.applyProgression(Progression.Pop)
        assertEquals(ArpMode.Off, vm.project.value.synthNotes.performance.arp)
    }

    /** A sound whose name holds a dot and no extension keeps its whole name. */
    @Test
    fun aNameWithADotAndNoExtensionIsKeptWhole() = assertEquals("v1.2 kick", PadSamples.nameFrom("v1.2 kick"))

    @Test
    fun control_theExtensionLeaves() = assertEquals("v1.2 kick", PadSamples.nameFrom("v1.2 kick.wav"))

    private fun open(p: Project, files: List<String>): RhythmViewModel {
        val id = "c18s-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(4 * 48_000) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == MARK }
        return vm
    }

    /** « Refaire » a bar on a track holding eight takes: which take was forgotten is said, as for a plain take. */
    private fun ninthTake(punch: Boolean): Pair<List<String>, String?> {
        val files = List(AudioTrack.MAX_TAKES) { "t$it.wav" }
        val clips = files.mapIndexed { i, f -> AudioClip(f, "Voix ${i + 1}", 4.0, loopSteps = 32, bpm = 120.0, take = i + 1) }
        val base = Project(tempoBpm = 120.0).addAudioTrack("Voix")!!
        val t = base.audioTracks.last()
        val vm = open(base.withAudioTrack(t.copy(clip = clips.last(), previous = clips[6], older = clips.dropLast(2).reversed())), files)
        val said = java.util.concurrent.CopyOnWriteArrayList<String>()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch { vm.done.collect { it?.let(said::add) } }
        try {
            fun track() = vm.project.value.audioTracks.first { it.id == t.id }
            assertEquals("eight takes to start with", 7, track().otherTakes.size)
            if (punch) vm.recordPunch(t.id, 1, 1) else vm.recordAudio(t.id)
            assertNotNull("recording", vm.audioRecording.value)
            if (!punch) {
                waitUntil({ "never recorded" }) { (vm.audioRecording.value?.seconds ?: 0f) > 3f }
                vm.stopAudioRecording()
            }
            waitUntil({ "never placed: ${vm.notice.value} $said" }) { !vm.takeSaving.value && track().clip?.file != "t7.wav" }
            pass(200)
            assertTrue("the oldest take left", (track().otherTakes + track().clip!!).none { it.file == "t0.wav" })
            return files to said.firstOrNull { "Voix 1" in it }
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun aRedoneBarThatPushesOutTheOldestTakeSaysSo() = assertNotNull("nothing said", ninthTake(punch = true).second)

    @Test
    fun control_aNinthTakeSaysWhichOneIsForgotten() = assertNotNull("nothing said", ninthTake(punch = false).second)

    private companion object { const val MARK = "c18-suspicions" }
}
