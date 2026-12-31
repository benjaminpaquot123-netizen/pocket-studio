package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.midi.KnobHost
import com.pocketstudio.app.midi.KnobTarget
import com.pocketstudio.app.midi.KnobsViewModel
import com.pocketstudio.app.midi.LiveKnobs
import com.pocketstudio.app.midi.MidiCommand
import com.pocketstudio.app.midi.MidiViewModel
import com.pocketstudio.app.mixer.StripInfo
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.controllerMoved
import com.pocketstudio.app.ui.mixerStrips
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.MidiMapping
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.midi.Control
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot T18-15, C18-notes-20: a control the app already uses can be learnt, and then does what it was learnt for. */
@RunWith(RobolectricTestRunner::class)
class T1815MidiLearnTest {
    private class Host : KnobHost {
        override val project: Project = Project()
        override val track: Int = 0
        override val live: LiveKnobs = LiveKnobs()
        override val strips: List<StripInfo> get() = mixerStrips(project)
        val moved = mutableListOf<KnobTarget>()
        override fun apply(t: KnobTarget, value: Float) { moved += t }
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val host = Host()
    private lateinit var rhythm: RhythmViewModel
    private lateinit var knobs: KnobsViewModel
    private val volume = MidiMapping(22, AutoTarget(AutoTarget.VOLUME, 1))

    @Before
    fun setUp() {
        val id = "t18-15-midi-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = id, midiMap = listOf(volume)))
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        rhythm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (rhythm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
        knobs = KnobsViewModel(app)
        knobs.attach(host)
    }

    @After
    fun tearDown() = com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)

    private fun turn(cc: Int, value: Int) = controllerMoved(rhythm, knobs, MidiCommand.Control(0, cc, value), "Clavier")

    /** From one end to the other: a fader or a knob picks its setting up on the way. */
    private fun sweep(cc: Int) {
        host.moved.clear()
        for (v in 0..127) turn(cc, v)
    }

    @Test
    fun theWheelLearntAsAFaderThenMovesTheVolume() {
        sweep(MidiViewModel.CC_MOD_WHEEL)
        assertTrue("not learnt: the wheel plays the notes only", host.moved.isEmpty())
        knobs.learnControl(Control.Fader(0))
        turn(MidiViewModel.CC_MOD_WHEEL, 64)
        assertEquals(null, knobs.learningControl.value)
        sweep(MidiViewModel.CC_MOD_WHEEL)
        assertTrue("learnt, the wheel moves the first volume", host.moved.isNotEmpty())
    }

    @Test
    fun aKnobTheSongUsesLearntAsAFaderLeavesItsOldSetting() {
        knobs.learnControl(Control.Fader(0))
        turn(22, 64)
        assertFalse("the last « Apprendre » wins", rhythm.project.value.midiMap.any { it.controller == 22 })
        sweep(22)
        assertTrue(host.moved.isNotEmpty())
    }

    @Test
    fun theKnobsOwnLearnButtonHearsAUsedControlToo() {
        knobs.open("Clavier")
        knobs.learn(2)
        turn(MidiViewModel.CC_MOD_WHEEL, 64)
        assertEquals("the knob is learnt", null, knobs.hint.value!!.learning)
        assertEquals(MidiViewModel.CC_MOD_WHEEL, knobs.hint.value!!.ccs[2])
    }

    /** Nothing learnt by the controller: the song's own use of the knob is kept. */
    @Test
    fun aKnobTheSongUsesKeepsItsSetting() {
        sweep(22)
        assertTrue(host.moved.isEmpty())
        assertEquals(listOf(volume), rhythm.project.value.midiMap)
    }
}
