package com.pocketstudio.app.midi

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.midi.Controllers
import com.pocketstudio.model.midi.KnobSettings
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import java.io.File
import java.time.Duration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** Lot P-41, the MIDI controller: S-80-1, S-40-3, S-n8-6, S-62-1. */
@RunWith(RobolectricTestRunner::class)
class P41MidiTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val t = NoteClip.TICKS_PER_STEP

    /** Notes the engine is told to start and stop on the keyboard, in order: +60 starts, -60 stops. */
    private val heard = ArrayList<Int>()

    private inner class Ear(private val bench: BenchEngine = BenchEngine()) : CommandSink by bench {
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (target == 0L && type == 16) heard += a and 0xFFFF
            if (target == 0L && type == 17) heard += -(a and 0xFFFF)
            bench.post(target, type, value, a, b)
        }
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun MidiViewModel.send(vararg b: Int) {
        receiveForTest(ByteArray(b.size) { b[it].toByte() })
        pass()
    }

    // --- S-80-1: « Je lâche une touche tenue pendant qu'une autre sonne : seule la bonne s'arrête. »

    /** ● Keys, [a] pressed at step 0 and [b] at step 2, [first] let go at step 4 and the other at step 6. */
    private fun letGo(a: Int, b: Int, first: Int): List<Triple<Int, Int, Int>> {
        NativeEngine.sink = Ear()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.playingForTest = true }
        fun at(step: Double) { vm.recordPositionForTest = step; vm.playedClockForTest = step }
        val midi = MidiViewModel(app)
        midi.harmony = Harmony(0, Scale.Major, lock = true)
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch { midi.commands.collect { c -> if (c is MidiCommand.Note) vm.midiNote(c.channel, c.pitch, c.velocity, c.on) } }
        try {
            at(0.0)
            vm.recordTake(TakeSource.KEYS)
            midi.send(0x90, a, 100)
            at(2.0)
            midi.send(0x90, b, 100)
            heard.clear()
            at(4.0)
            midi.send(0x80, first, 0)
            stoppedFirst = heard.toList()
            at(6.0)
            midi.send(0x80, if (first == a) b else a, 0)
            at(8.0)
            vm.recordTake(TakeSource.KEYS)
            return vm.project.value.synthNotes.notes.map { Triple(it.pitch, it.start, it.length) }.sortedBy { it.second }
        } finally {
            scope.cancel()
        }
    }

    private var stoppedFirst = emptyList<Int>()

    @Test
    fun theFirstKeyLetGoIsTheOnlyOneToStop() {
        val written = letGo(60, 64, first = 60)
        assertEquals("only 60 stops", listOf(-60), stoppedFirst)
        assertEquals("then 64", listOf(-60, -64), heard)
        assertEquals(listOf(Triple(60, 0, 4 * t), Triple(64, 2 * t, 4 * t)), written)
    }

    @Test
    fun theLastKeyLetGoIsTheOnlyOneToStop() {
        val written = letGo(60, 64, first = 64)
        assertEquals("only 64 stops", listOf(-64), stoppedFirst)
        assertEquals("then 60", listOf(-64, -60), heard)
        assertEquals(listOf(Triple(60, 0, 6 * t), Triple(64, 2 * t, 2 * t)), written)
    }

    /** 61 snaps to 60 in C major: the note sounds until both keys are up. */
    @Test
    fun twoKeysOnOneNoteTheNoteSoundsUntilTheLastOneGoes() {
        val written = letGo(60, 61, first = 60)
        assertEquals("61 still holds the note", emptyList<Int>(), stoppedFirst)
        assertEquals(listOf(-60), heard)
        assertEquals("written until the last key goes", 6 * t, written.maxOf { it.second + it.third })
    }

    /** The keyboard unplugged with two keys on one note: the take hears both go, so the note ends there. */
    @Test
    fun allNotesOffEndsBothKeysOfOneNote() {
        NativeEngine.sink = Ear()
        val midi = MidiViewModel(app)
        midi.harmony = Harmony(0, Scale.Major, lock = true)
        val ends = ArrayList<Int>()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch { midi.commands.collect { c -> if (c is MidiCommand.Note && !c.on) ends += c.pitch } }
        try {
            midi.send(0x90, 60, 100)
            midi.send(0x90, 61, 100)
            midi.send(0xB0, 123, 0)
            assertEquals(listOf(60, 60), ends)
        } finally {
            scope.cancel()
        }
    }

    // --- S-40-3: « J'apprends un bouton du contrôleur : relâcher ce bouton ne déclenche rien. »

    private fun learnt(note: Int, asPad: Boolean): List<MidiCommand> {
        NativeEngine.sink = Ear()
        val midi = MidiViewModel(app)
        val got = ArrayList<MidiCommand>()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        scope.launch { midi.commands.collect { got += it } }
        try {
            midi.learnPads(true)
            midi.send(0x90, note, 100)
            assertTrue("witness: the pad is heard by the learning ($got)", got.single() is MidiCommand.PadLearnt)
            got.clear()
            heard.clear()
            // The last pad: the learning ends while the finger is still on it.
            midi.learnPads(false)
            if (asPad) {
                midi.pads = PadMap(learnt = listOf(Controllers.packPad(0, note)))
                midi.padsToDrums = false
            }
            midi.send(0x80, note, 0)
            return got
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun theLearntPadLetGoPlaysNothing() {
        for (asPad in listOf(false, true)) assertEquals("let go after the learning: no command (pad: $asPad)", emptyList<MidiCommand>(), learnt(70, asPad))
        assertEquals("and nothing asked of the sound", emptyList<Int>(), heard)
    }

    /** Two keyboards: the note held on one is pressed on the other to be learnt; the held one still ends. */
    @Test
    fun aNoteHeldBeforeEndsEvenPressedAgainToBeLearnt() {
        NativeEngine.sink = Ear()
        val midi = MidiViewModel(app)
        midi.send(0x90, 72, 100)
        midi.learnPads(true)
        midi.send(0x90, 72, 100)
        midi.send(0x80, 72, 0)
        midi.send(0x80, 72, 0)
        midi.learnPads(false)
        assertEquals("the note never stuck", listOf(72, -72), heard)
    }

    /** Control: a key pressed after the learning plays and stops. */
    @Test
    fun control_theNextTouchPlays() {
        NativeEngine.sink = Ear()
        val midi = MidiViewModel(app)
        midi.learnPads(true)
        midi.send(0x90, 70, 100)
        midi.learnPads(false)
        midi.send(0x80, 70, 0)
        heard.clear()
        midi.send(0x90, 70, 100)
        midi.send(0x80, 70, 0)
        assertEquals(listOf(70, -70), heard)
    }

    // --- S-n8-6: « Un gros bouton MIDI déjà réglé sur le panoramique ou la réverbe n'est pas proposé en double. »

    private fun project(model: Int) = Project().let { p -> p.withTrack(p.track(0).copy(engine = 1, plaits = PlaitsPatch(model = model))) }

    private fun synthe(p: Project, overrides: Map<Int, Long>) = KnobPages.resolved(KnobScreen.Synthe, p, 0, mixerStrips(p), overrides)

    private val ch = InstrumentTrack.mixerChannel(0)
    private val pan = KnobTarget(AutoTarget(AutoTarget.PAN, ch))
    private val reverb = KnobTarget(AutoTarget(AutoTarget.SEND, ch, 0))

    @Test
    fun aKnobAlreadyOnPanOrReverbIsNotOfferedTwice() {
        val p = project(21)
        val base = synthe(p, emptyMap())
        assertTrue("witness: the model's own page has both", base.map { it.target }.containsAll(listOf(pan, reverb)))
        for (choice in listOf(mapOf(0 to pan), mapOf(0 to reverb), mapOf(0 to pan, 1 to reverb), mapOf(7 to pan))) {
            val keys = synthe(p, choice.mapValues { it.value.key }).map { it.target.key }
            assertEquals("$choice: a setting on two knobs", keys.distinct(), keys)
            choice.forEach { (i, target) -> assertEquals("the user's choice stays", target.key, keys[i]) }
        }
    }

    /** The same on the tracks' strips and on the Mixeur of a controller with faders; the setting displaced takes the other's place. */
    @Test
    fun noPageOffersPanOrReverbTwice() {
        val p = project(21)
        val strips = mixerStrips(p)
        fun keys(screen: KnobScreen, o: Map<Int, Long>, faders: Int) = KnobPages.resolved(screen, p, 0, strips, o, faders).map { it.target.key }
        for ((screen, faders) in listOf(KnobScreen.Piste to 0, KnobScreen.Rythme to 0, KnobScreen.Mixeur to 8)) {
            val base = keys(screen, emptyMap(), faders)
            val twice = base.indices.filter { KnobTarget.of(base[it]).target.kind in setOf(AutoTarget.PAN, AutoTarget.SEND) }
            assertTrue("witness: $screen has them", twice.size >= 2)
            for (at in twice) for (i in base.indices) if (i != at) {
                val got = keys(screen, mapOf(i to base[at]), faders)
                assertEquals("$screen, knob $i on ${base[at]}: a setting on two knobs", got.distinct(), got)
                assertEquals("the user's choice stays", base[at], got[i])
                assertEquals("the displaced setting is still there", base.toSet(), got.toSet())
            }
        }
    }

    /** A choice made for another track's sound is not on this page: the setting of its knob stays there, and nowhere else. */
    @Test
    fun aChoiceOfAnotherTrackMakesNoSettingTwice() {
        val p = Project()
        val strips = mixerStrips(p)
        val other = KnobTarget(AutoTarget.synth(5, 3)).key
        val base = KnobPages.resolved(KnobScreen.Piste, p, 0, strips, emptyMap()).map { it.target.key }
        assertTrue("witness: not offered here", KnobPages.candidates(KnobScreen.Piste, p, 0, strips).none { it.target.key == other })
        val got = KnobPages.resolved(KnobScreen.Piste, p, 0, strips, mapOf(0 to other, 4 to pan.key)).map { it.target.key }
        assertEquals(got.distinct(), got)
        assertEquals(base.toSet(), got.toSet())
    }

    /** Controls: the other knobs keep their place; the replaced knob set by the user is left as chosen. */
    @Test
    fun control_theOtherKnobsKeepTheirPlace() {
        val p = project(21)
        val base = synthe(p, emptyMap()).map { it.target.key }
        val one = synthe(p, mapOf(0 to pan.key)).map { it.target.key }
        assertEquals(base.withIndex().filter { it.index != 0 && it.value != pan.key }.map { it.value }, one.filterIndexed { i, _ -> i != 0 && base[i] != pan.key })
        assertEquals(base, synthe(p, mapOf(3 to pan.key, 4 to reverb.key)).map { it.target.key })
    }

    // --- S-62-1: « Le bouton « Déclin » d'un contrôleur bouge bien le déclin du son que je joue. »

    @Test
    fun theDecayKnobMovesTheDecayOfTheSoundIPlay() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = Ear()
        val vm = RhythmViewModel(app)
        vm.session.edit { p -> p.withTrack(p.track(0).copy(engine = 1, plaits = PlaitsPatch(model = 8))) }
        pass()
        val k = AutoKnobs(rhythmKnobHost(vm), KnobSettings()).also { it.screen = KnobScreen.Synthe; it.profile = Controllers.MINILAB3 }
        val knob = k.slots().indexOfFirst { it.target == KnobTarget(AutoTarget.plaits(0, 4)) }
        assertTrue("« Déclin » is on the page", knob >= 0)
        val cc = Controllers.MINILAB3.knobs[knob]
        for (v in 0..100 step 4) k.control(cc, v, "Minilab3 MIDI")
        pass()
        assertEquals("the decay follows the knob", 100 / 127f, vm.project.value.track(0).plaits.decay, 0.01f)
    }

    /** A model that shapes its own decay has no « Déclin » knob: none is offered that would do nothing. */
    @Test
    fun noDecayKnobForASoundThatDoesNotHearIt() =
        assertTrue(synthe(project(21), emptyMap()).none { it.target == KnobTarget(AutoTarget.plaits(0, 4)) })
}
