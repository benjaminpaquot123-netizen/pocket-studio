package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LayerRole
import com.pocketstudio.model.LayerSound
import com.pocketstudio.model.Layers
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PlaitsPatch
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.addLayer
import com.pocketstudio.model.addTrack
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

/**
 * CHERCHE-18, zone « rythme »: what the engine was last told against what the project (and the screen) says, while it
 * plays. Red on the frozen code, the controls green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeMoteurTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Post(val type: Int, val value: Float, val a: Int)

    private class Sink : CommandSink {
        val posts = ArrayList<Post>()
        private var next = 1L
        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { if (target == 0L) posts += Post(type, value, a) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 0L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = 1000L + next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
        @Synchronized fun last(type: Int, a: Int) = posts.lastOrNull { it.type == type && it.a == a }?.value
        @Synchronized fun clear() = posts.clear()
    }

    private val sink = Sink()
    private var vm: RhythmViewModel? = null

    @After
    fun tearDown() {
        vm?.let { if (it.transport.value.playing) it.togglePlay() }
        idle()
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun open(p: Project): RhythmViewModel {
        val id = "c18-engine-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val v = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 60_000
        while (v.project.value.tracks.size != p.tracks.size || v.project.value.drums != p.drums) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
        v.engineStarted()
        idle()
        vm = v
        return v
    }

    private fun kick() = Project().let { it.copy(drums = it.drums.setHit(0, 0, true).setHit(0, 8, true)) }

    private fun bass() = kick().addTrack("Basse")!!.let { p -> p.copy(tracks = p.tracks.map { it.copy(notes = NoteClip(notes = listOf(Note(0, 48, 40)))) }) }

    // A pad heard alone, an ambience held on it then let go.

    private val pad = Mixer.padChannel(0)

    @Test
    fun aPadHeardAloneIsStillHeardOnceTheAmbienceIsLetGo() {
        val v = open(kick())
        v.toggleAlone(AloneTarget.ofKey("pad:0")!!)
        idle()
        assertEquals("heard alone: soloed", 1f, sink.last(CHANNEL_SOLO, pad))
        assertEquals("on its own strip", 1f, sink.last(PAD_STRIP, 0))
        v.auditionFx(pad, "cathedral")
        idle()
        assertEquals("the ambience is heard", 1f, sink.last(PAD_STRIP, 0))
        v.auditionFx(pad, null)
        idle()
        assertNotNull("the screen still says « seul »", v.alone.value)
        assertEquals("still soloed", 1f, sink.last(CHANNEL_SOLO, pad))
        assertEquals("but sent back to the drums' bus, which a pad's solo mutes", 1f, sink.last(PAD_STRIP, 0))
    }

    /** Control: not heard alone, the pad goes back to the drums' bus and nothing is soloed. */
    @Test
    fun control_withoutTheListeningThePadGoesBackToTheDrums() {
        val v = open(kick())
        v.auditionFx(pad, "cathedral")
        idle()
        v.auditionFx(pad, null)
        idle()
        assertEquals(0f, sink.last(PAD_STRIP, 0))
        assertTrue(sink.last(CHANNEL_SOLO, pad) != 1f)
    }

    // A curve taken away while it plays: the knob goes back to its saved value, in the engine too.

    private fun acidCurve(): RhythmViewModel {
        val v = open(kick())
        v.setAcidSound(0, 0.8f)
        v.addAutomation(AutoTarget.acid(0))
        v.setAutomationPoint(0, 0, 0f)
        v.togglePlay()
        idle()
        sink.clear()
        return v
    }

    @Test
    fun a303KnobComesBackWhenItsCurveIsRemoved() {
        val v = acidCurve()
        v.removeAutomation(0)
        idle()
        assertEquals("the 303's knob, as the screen shows it", 0.8f, sink.last(ACID_PARAM, 0) ?: -1f, 0.001f)
    }

    @Test
    fun a303KnobComesBackWhenItsCurveIsEmptied() {
        val v = acidCurve()
        v.clearAutomation(0)
        idle()
        assertEquals("the 303's knob, as the screen shows it", 0.8f, sink.last(ACID_PARAM, 0) ?: -1f, 0.001f)
    }

    /** The engine packs a track's sound (its number) above the parameter. */
    private fun onTrack(param: Int) = param or (1 shl 16)

    /** A curve on [target] of the bass, playing, then removed: what the engine was last told of the knob. */
    private fun removedWhilePlaying(p: Project, target: AutoTarget, type: Int): Float {
        val v = open(p)
        v.addAutomation(target)
        assertEquals("the curve is there", 1, v.project.value.automation.size)
        v.setAutomationPoint(0, 0, 0f)
        v.togglePlay()
        idle()
        sink.clear()
        v.removeAutomation(0)
        idle()
        return sink.last(type, onTrack(target.param)) ?: -1f
    }

    @Test
    fun aSynthsKnobComesBackWhenItsCurveIsRemoved() {
        val p = bass().let { p -> p.copy(tracks = p.tracks.map { it.copy(synth = SynthPatch().with(CUTOFF, 0.7f)) }) }
        assertEquals("the synth's knob, as the screen shows it", 0.7f, removedWhilePlaying(p, AutoTarget.synth(1, CUTOFF), SYNTH_PARAM), 0.001f)
    }

    @Test
    fun aPlaitsKnobComesBackWhenItsCurveIsRemoved() {
        val p = bass().let { p -> p.copy(tracks = p.tracks.map { it.copy(engine = InstrumentTrack.ENGINE_PLAITS, plaits = PlaitsPatch(harmonics = 0.7f)) }) }
        assertEquals("Plaits's knob, as the screen shows it", 0.7f, removedWhilePlaying(p, AutoTarget.plaits(1, 1), PLAITS_PARAM), 0.001f)
    }

    private fun volumeCurve(): RhythmViewModel {
        val v = open(bass())
        v.setChannelVolume(ch, 0.8f)
        v.addAutomation(AutoTarget(AutoTarget.VOLUME, ch))
        v.setAutomationPoint(0, 0, 0f)
        v.togglePlay()
        idle()
        sink.clear()
        return v
    }

    private val ch = InstrumentTrack.mixerChannel(1)

    /** Control: a volume comes back when its curve is removed. */
    @Test
    fun control_aVolumeComesBackWhenItsCurveIsRemoved() {
        val v = volumeCurve()
        v.removeAutomation(0)
        idle()
        assertEquals(0.8f, sink.last(CHANNEL_VOLUME, ch) ?: -1f, 0.001f)
    }

    /** « Deux touches rapides effacent un point »: the last one gone, the curve no longer says anything. */
    @Test
    fun aVolumeComesBackWhenTheLastPointOfItsCurveIsErased() {
        val v = volumeCurve()
        v.setAutomationPoint(0, 0, null)
        idle()
        assertTrue("the curve is empty", v.project.value.automation[0].values.none { it != null && it >= 0f })
        assertEquals("the fader, as the screen shows it", 0.8f, sink.last(CHANNEL_VOLUME, ch) ?: -1f, 0.001f)
    }

    /** The same on a curve along the song (what a volume gets once the project has a song). */
    @Test
    fun aVolumeComesBackWhenTheLastPointOfItsSongCurveIsErased() {
        val v = open(bass().copy(song = listOf(SongPart(0))))
        v.setChannelVolume(ch, 0.8f)
        v.addAutomation(AutoTarget(AutoTarget.VOLUME, ch))
        assertEquals("along the song", AutomationLane.SONG, v.project.value.automation[0].mode)
        v.setAutomationSongPoint(0, 0, 0f)
        v.togglePlay()
        idle()
        sink.clear()
        v.setAutomationSongPoint(0, 0, null)
        idle()
        assertEquals("the fader, as the screen shows it", 0.8f, sink.last(CHANNEL_VOLUME, ch) ?: -1f, 0.001f)
    }

    // A layer heard alone, then its sound changed: the chip goes off, everything must be heard.

    private fun layered() = bass().addLayer(1, LayerSound.synth(SynthPatch()), LayerRole.AIR)!!.addLayer(1, LayerSound.synth(SynthPatch()), LayerRole.SUB)!!

    @Test
    fun aLayersNewSoundLetsGoOfItsListening() {
        val v = open(layered())
        v.soloLayer(1, 0)
        assertEquals(Layers.only(0), v.listeningForTest(1))
        v.editLayer(1, 0) { it.copy(sound = LayerSound.synth(SynthPatch().with(CUTOFF, 0.11f)), label = "Autre") }
        idle()
        assertEquals("the engine still plays that layer alone", NativeEngine.LISTEN_ALL, v.listeningForTest(1))
    }

    /** Control: a layer taken away lets go of the listening. */
    @Test
    fun control_aLayerRemovedLetsGoOfTheListening() {
        val v = open(layered())
        v.soloLayer(1, 0)
        v.removeLayer(1, 1)
        idle()
        assertEquals(NativeEngine.LISTEN_ALL, v.listeningForTest(1))
    }

    private companion object {
        const val ACID_PARAM = 15
        const val SYNTH_PARAM = 18
        const val PLAITS_PARAM = 43
        const val CHANNEL_VOLUME = 20
        const val CHANNEL_SOLO = 23
        const val PAD_STRIP = 66
        const val CUTOFF = 1
    }
}
