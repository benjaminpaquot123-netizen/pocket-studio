package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.instruments.MultiBank
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.engine.NativeSample
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-33, « Geler la piste » from the screen: S-16-1, S-66-6, S-81-3, S-86-8, S-74-7. */
@RunWith(RobolectricTestRunner::class)
class P33GelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Renders a sound that lasts [rings] seconds past the song, noting the instrument each render was given for track 2. */
    private class Engine(val rings: Double) : CommandSink {
        val zones = java.util.concurrent.ConcurrentHashMap<Long, Long>()
        @Volatile var rendered = 0L
        @Volatile var song = 0L
        private var next = 1L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (kind == CommandSink.Install.TrackSample && index shr 8 == 1 && sample != 0L) zones[target] = sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            rendered = target
            song = frames
            val end = frames + (rings * 48_000).toLong()
            return FloatArray((frames + tailFrames).toInt() * 2) { if (it / 2 < end) 0.1f else 0f }
        }
        override fun exportDestroy(target: Long) = Unit
    }

    private var engine = Engine(0.0)

    @After
    fun tearDown() {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    private fun open(song: Boolean = true, change: (Project) -> Project = { it }): RhythmViewModel {
        val id = "p33-${System.nanoTime()}"
        val lanes = List(DrumPattern().lanes.size) { if (it == 0) DrumLane(mapOf(0 to Hit())) else DrumLane() }
        val base = Project(name = id, drums = DrumPattern(lanes = lanes), song = if (song) listOf(SongPart(0)) else emptyList()).addTrack()!!
        val p = change(base.withTrack(base.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 96, 60))))).sanitized())
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        NativeEngine.sink = engine
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id && vm.multiLoading.value.isEmpty() }
        return vm
    }

    /** Track 2 frozen, [meanwhile] done while the freeze waits for its sounds. */
    private fun RhythmViewModel.freeze(meanwhile: () -> Unit = {}): AudioTrack {
        holdMultiLoading("held")
        freezeTrack(1)
        assertEquals("the freeze goes on", 1, freezing.value)
        meanwhile()
        holdMultiLoading(null)
        waitUntil("the freeze never ends") { freezing.value == null }
        return Freeze.audioOf(project.value, 1)!!
    }

    /** « Mon morceau » is the tab's name in the Mode simple, and the message the export says there. */
    @Test
    fun withoutASongTheModeSimpleNamesItsOwnTab() {
        val vm = open(song = false)
        SettingsStore.update(app) { it.copy(simpleMode = true) }
        vm.freezeTrack(1)
        val said = vm.notice.value.orEmpty()
        assertTrue(said, tr("Mon morceau") in said)
        assertFalse(said, tr("Structure") in said)
    }

    @Test
    fun control_withoutASongTheModeProNamesStructure() {
        val vm = open(song = false)
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        vm.freezeTrack(1)
        assertTrue(vm.notice.value.orEmpty(), tr("Structure") in vm.notice.value.orEmpty())
    }

    /** Frozen over and over, a name never piles up its « ❄ » (each one doubled the time to read it). */
    @Test
    fun aNameNeverPilesUpItsSnowflakes() {
        val vm = open { p -> p.withTrack(p.track(1).copy(name = "❄ ❄ ❄ Basse")) }
        assertEquals("❄ " + tr("Basse"), vm.freeze().name)
    }

    @Test
    fun control_aFrozenTrackIsNamedAfterItsInstrument() {
        val vm = open { p -> p.withTrack(p.track(1).copy(name = "Basse")) }
        assertEquals("❄ " + tr("Basse"), vm.freeze().name)
    }

    /** The instrument the frozen sound was rendered with (null: the stand-in synth). */
    private fun zoneRendered(changed: Boolean): Long? {
        val instrument = MultiInstrument(memoryBytes = 1_000_000L, zones = listOf(MultiZone("z.wav")))
        val vm = open { p -> p.withTrack(p.track(1).copy(engine = InstrumentTrack.ENGINE_MULTI, multi = MultiPatch("pack-a", "A"))) }
        vm.multiManifest = { _, pack -> PackManifest(pack, pack, instrument = instrument) }
        vm.multiLoader = { _, pack -> MultiBank(pack, 1, instrument, listOf(NativeSample.createCompact(FloatArray(96), 1, 48_000)!!)) }
        vm.instrumentsChanged()
        waitUntil("the instrument is never heard") { vm.multiLoading.value.isEmpty() && engine.zones[0L] != null }
        vm.freeze {
            if (changed) {
                vm.selectTrack(1)
                vm.selectSynthEngine(0)
            }
        }
        assertFalse("nothing is held once frozen", changed && "pack-a" in vm.neededMulti())
        return engine.zones[engine.rendered]
    }

    @Test
    fun control_aFrozenTrackHasItsInstrument() = assertTrue(zoneRendered(changed = false) != null)

    @Test
    fun anInstrumentChangedDuringTheFreezeIsStillTheFrozenOne() =
        assertTrue("the frozen sound is the stand-in synth", zoneRendered(changed = true) != null)

    /** Seconds the frozen sound goes on past the song, when the track's last note rings for [rings]. */
    private fun tail(rings: Double, repeats: Int = 1): Double {
        engine = Engine(rings)
        val clip = open(change = { it.copy(song = listOf(SongPart(0, repeats = repeats))) }).freeze().clip!!
        return clip.seconds - engine.song / 48_000.0
    }

    @Test
    fun aFrozenTrackKeepsTheEndOfALongSound() {
        assertEquals("rounded up to a whole second", 4.0, tail(3.4), 1e-6)
        assertEquals("never past eight", 8.0, tail(30.0), 1e-6)
    }

    /** Past a minute, not eight seconds of nothing after every song (« Inverser » put them in front). */
    @Test
    fun aLongSongKeepsOnlyTheTailThatRings() {
        assertEquals("its last note over", 1.0, tail(0.3, repeats = 60), 1e-6)
        assertEquals("its last note ringing", 8.0, tail(3.4, repeats = 60), 1e-6)
    }

    @Test
    fun control_aShortSoundKeepsOneSecond() = assertEquals(1.0, tail(0.3), 1e-6)

    private fun ducked(p: Project): Project = p.copy(
        mixer = p.mixer.copy(sidechainKey = Mixer.padChannel(0), musicBus = MusicBus(members = setOf(InstrumentTrack.mixerChannel(1)), depth = 0.3f, lowDepth = 1f)),
    )

    @Test
    fun aKickMovedDuringTheFreezeIsSaid() {
        val vm = open(change = ::ducked)
        vm.freeze { vm.toggleHit(0, 6) }
        assertTrue("the frozen sound ducks under the old kick", Freeze.isStale(vm.project.value, 1))
    }

    @Test
    fun control_nothingChangedDuringTheFreeze() {
        val vm = open(change = ::ducked)
        vm.freeze()
        assertFalse(Freeze.isStale(vm.project.value, 1))
    }
}
