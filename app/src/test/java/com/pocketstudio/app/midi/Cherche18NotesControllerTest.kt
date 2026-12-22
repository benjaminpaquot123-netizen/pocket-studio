package com.pocketstudio.app.midi

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « notes »: « Contrôleur MIDI » (Plus › Clavier MIDI) and its « Apprendre », in the whole app. */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18NotesControllerTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    private class Sink : CommandSink {
        val on = java.util.Collections.synchronizedList(ArrayList<Int>())
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L && type == 16) on += a and 0xFFFF }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()

    @Before
    fun engine() { NativeEngine.sink = sink; NativeEngine.liveTrack = 0 }

    @After
    fun end() { try { h.finish() } finally { NativeEngine.sink = null } }

    private lateinit var midi: MidiViewModel
    private fun send(vararg b: Int) {
        midi.receiveForTest(ByteArray(b.size) { b[it].toByte() })
        org.robolectric.shadows.ShadowLooper.idleMainLooper()
        compose.waitForIdle()
    }
    private fun shown(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** Plus › Clavier MIDI, a keyboard plugged in (it has just sent a key). */
    private fun midiPage() {
        h.start()
        midi = ViewModelProvider(com.pocketstudio.app.projects.AppViewModels.of(h.app))[MidiViewModel::class.java]
        // The phone can MIDI (the test machine has no MidiManager: the page would be greyed).
        val state = MidiViewModel::class.java.getDeclaredField("_state").apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        (state.get(midi) as kotlinx.coroutines.flow.MutableStateFlow<MidiUi>).let { it.value = it.value.copy(available = true) }
        compose.onNodeWithTag("tab_Plus").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("tool_Midi").performScrollTo().performClick()
        compose.waitForIdle()
        send(0x90, 60, 100)
        send(0x80, 60, 0)
        assertTrue("witness: the key sounds (${sink.on})", 60 in sink.on)
        assertTrue("witness: the controller is shown", shown("controller_learn_pads"))
        sink.on.clear()
    }

    /** Witness: « Terminé » ends the learning, the keys sound again. */
    @Test
    fun witnessDoneGivesTheKeysBack() {
        midiPage()
        compose.onNodeWithTag("controller_learn_pads").performScrollTo().performClick()
        compose.waitForIdle()
        assertNotNull(midi.state.value.learningPads)
        compose.onNodeWithTag("controller_pads_done").performScrollTo().performClick()
        compose.waitForIdle()
        send(0x90, 62, 100)
        assertTrue(62 in sink.on)
    }

    /** « Apprendre mes pads », then another space of the app without « Terminé »: the keyboard plays there. */
    @Test
    fun leavingThePageGivesTheKeysBack() {
        midiPage()
        compose.onNodeWithTag("controller_learn_pads").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("tab_Sons").performClick()
        compose.waitForIdle()
        compose.onAllNodesWithTag("controller_card", useUnmergedTree = true).assertCountEquals(0)
        send(0x90, 62, 100)
        assertTrue("the MIDI keyboard is mute in Sons, nothing says why", 62 in sink.on)
    }

    private fun learnTheFader(knobsOn: Boolean) {
        midiPage()
        val knobs = ViewModelProvider(compose.activity)[KnobsViewModel::class.java]
        compose.runOnIdle { knobs.setEnabled(knobsOn) }
        compose.onNodeWithTag("controller_learn_fader_0").performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        compose.waitForIdle()
        assertTrue("witness: it waits for the fader", shown("controller_learning"))
        send(0xB0, 82, 64)
        send(0xB0, 82, 70)
    }

    @Test
    fun witnessTheFaderMovedIsLearnt() {
        learnTheFader(knobsOn = true)
        assertTrue(!shown("controller_learning"))
    }

    /** « Potards automatiques » off: « Bouge maintenant « Fader 1 »… » hears the fader all the same (or is not offered). */
    @Test
    fun aFaderIsLearntWithTheAutomaticKnobsOff() {
        learnTheFader(knobsOn = false)
        assertTrue("the fader moves, the app still waits for it", !shown("controller_learning"))
    }

    /** A fader « MIDI learn » already gave to a track's volume, then taught as « Fader 1 »: the card hears it (or says it is taken). */
    @Test
    fun aFaderAlreadyLinkedToASettingIsHeardByTheCard() {
        midiPage()
        compose.runOnIdle { h.vm.learn(com.pocketstudio.model.AutoTarget(com.pocketstudio.model.AutoTarget.VOLUME, ch = 0)) }
        send(0xB0, 82, 64)
        assertTrue("witness: the fader is linked", h.vm.project.value.midiMap.any { it.controller == 82 })
        compose.onNodeWithTag("controller_learn_fader_0").performScrollTo().performSemanticsAction(androidx.compose.ui.semantics.SemanticsActions.OnClick)
        compose.waitForIdle()
        assertTrue("witness: it waits for the fader", shown("controller_learning"))
        send(0xB0, 82, 70)
        assertTrue("the fader moves, the app still waits for it", !shown("controller_learning"))
    }
}
