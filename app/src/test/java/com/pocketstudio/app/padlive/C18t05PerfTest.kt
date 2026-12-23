package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.lifecycle.viewModelScope
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.SampleTask
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadLiveSet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import kotlin.math.abs

/** Lot C18T-05: « Partager ma perf », its files, its words, its take (C18-live-81 to 84, 86, 121) (set-up as in [PerfStemsStripVolumeTest]). */
@RunWith(RobolectricTestRunner::class)
class C18t05PerfTest {
    private val app: Application = ApplicationProvider.getApplicationContext()


    /** In the engine's place: the sounds made, the audio clips an export installs. */
    private class Sink : CommandSink {
        private var next = 1L
        val created = HashMap<Long, Int>()
        val exportClips = ArrayList<Long>()
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        @Synchronized override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) {
            if (target != 0L && kind == CommandSink.Install.AudioClip && sample != 0L) exportClips += sample
        }
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++.also { created[it] = data.size }
        @Synchronized override fun sampleFrames(handle: Long): Long = (created[handle] ?: 96_000).toLong() / 2
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        /** The transport's step (sixteenths since ▶) and where the engine marked the take's start. */
        @Volatile var step = -1
        @Volatile var mark = -1
        override fun transportStep(): Int = step
        override fun transportPosition(): Double = step.toDouble()
        override fun songMarkStep(): Int = mark
    }

    private val sink = Sink()

    private fun waitFor(what: String, done: () -> Boolean) {
        val until = System.currentTimeMillis() + 20_000
        while (!done()) {
            assertTrue("never: $what", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(5)
        }
    }

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = sink
    }

    @After
    fun tearDown() {
        NativeEngine.sink = null
    }
    /** A « Live » project with two pads whose sounds are on disk: a loop (A1) and a hit (A9) with a « Fin ». */
    private fun liveWithSounds(): RhythmViewModel {
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        var files: Pair<String, String>? = null
        vm.viewModelScope.launch {
            val loop = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(FloatArray(2 * 24_000) { k -> 0.3f * kotlin.math.sin(k * 0.01f) }, 2, 48_000), "Basse") }
            val hit = withContext(Dispatchers.IO) { vm.padSamples.add(Pcm(FloatArray(2 * 12_000) { k -> 0.5f * kotlin.math.exp(-k / 9000f) }, 2, 48_000), "Klaxon") }
            vm.padSamples.register(loop.second)
            vm.padSamples.register(hit.second)
            files = loop.first.file to hit.first.file
        }
        waitFor("the pads' sounds") { files != null }
        vm.session.edit { p ->
            PadLive.newProject().let { n ->
                p.copy(
                    name = "Ma soirée", tempoBpm = 120.0, padLive = PadLiveSet(home = true),
                    live = n.live.withAt(0, LiveClip(files!!.first, "Basse", 4)).withAt(8, LiveClip(files!!.second, "Klaxon", 1, oneShot = true, release = 0.3f)),
                )
            }
        }
        return vm
    }

    /** ● REC, the loop and the hit played, Fin: the take written, its pads kept on their track. */
    private fun take(vm: RhythmViewModel) {
        vm.togglePlay()
        sink.step = 5
        vm.togglePerformance()
        sink.step = 16
        sink.mark = 16
        vm.tickPerformance()
        assertTrue("recording: ${vm.take.value}", vm.take.value is TakeUi.Recording)
        sink.step = 18
        vm.toggleLive(0)  // a loop: waits for its bar line (step 32)
        sink.step = 36
        vm.toggleLive(8)  // a hit: on its beat (step 36)
        sink.step = 40
        vm.toggleLive(0)  // the loop stopped
        sink.step = 60
        vm.togglePerformance()  // ends at the bar line after: 64
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        waitFor("the pads' track") { vm.project.value.padLive.take != null }
    }

    private fun settleShort() = repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    /** A pad whose sound is lost: the sheet does not say « C'est prêt » as if nothing were missing. */
    @Test
    fun aPadWithoutItsSoundIsNamed() {
        val vm = liveWithSounds()
        take(vm)
        val record = PerfExport.takeOf(vm.project.value)!!
        val lost = record.clips[record.pads.last()]!!.file
        val file = File(app.filesDir, "projects").walk().first { it.isFile && it.name == lost }
        assertTrue(file.delete())
        vm.padLive.perf.shareForTest = {}
        vm.padLive.perf.shareStems(app)
        waitFor("the end") { vm.padLive.perf.stems.value.let { it is PerfStemsUi.Done || it is PerfStemsUi.Failed } }
        val end = vm.padLive.perf.stems.value
        assertTrue("${record.pads.size} pads played, said: ${(end as? PerfStemsUi.Done)?.files?.size ?: end}", end !is PerfStemsUi.Done || end.files.size == record.pads.size)
    }

    /** The files of the first perf, ready while the sheet was closed, are not shown as those of the next one. */
    @Test
    fun aNewPerfDoesNotShowTheFilesOfTheOld() {
        val vm = liveWithSounds()
        take(vm)
        vm.padLive.perf.shareForTest = {}
        vm.padLive.perf.shareStems(app)
        vm.padLive.perf.reset()  // the sheet closed while they are written
        waitFor("the files") { vm.padLive.perf.stems.value is PerfStemsUi.Done }
        sink.step = 80
        vm.padLive.record { vm.togglePerformance() }
        sink.step = 96
        sink.mark = 96
        vm.tickPerformance()
        sink.step = 100
        vm.toggleLive(8)
        sink.step = 110
        vm.padLive.record { vm.togglePerformance() }
        assertTrue("written: ${vm.take.value}", vm.take.value is TakeUi.Done)
        settleShort()
        assertTrue("the sheet of the new perf: ${vm.padLive.perf.stems.value}", vm.padLive.perf.stems.value is PerfStemsUi.Idle)
    }

    /** The phone full while the pads' files are written: said in French words, not the system's own line. */
    @Test
    fun aFullPhoneIsSaidInWords() {
        val vm = liveWithSounds()
        take(vm)
        val exports = File(app.cacheDir, "exports")
        exports.deleteRecursively()
        exports.writeText("not a folder")
        try {
            vm.padLive.perf.shareForTest = {}
            vm.padLive.perf.shareStems(app)
            waitFor("the end") { vm.padLive.perf.stems.value.let { it is PerfStemsUi.Done || it is PerfStemsUi.Failed } }
            val said = (vm.padLive.perf.stems.value as PerfStemsUi.Failed).message
            assertTrue("said: $said", "/" !in said && "java" !in said)
            assertEquals("Le fichier n'a pas pu être créé.", said)
        } finally {
            exports.delete()
        }
    }

    /** The take's track deleted: nothing to share. Then a sound of another kind takes its number. */
    @Test
    fun aTakeWhoseTrackIsGoneIsNotSharedOnceAnotherSoundTakesItsNumber() {
        val vm = liveWithSounds()
        take(vm)
        val track = PerfExport.takeOf(vm.project.value)!!.track
        vm.removeAudioTrack(track)
        assertNull("its track gone, no separate files", PerfExport.takeOf(vm.project.value))
        vm.placeOnAudioTrack(Pcm(FloatArray(2 * 48_000) { k -> 0.2f * kotlin.math.sin(k * 0.02f) }, 2, 48_000), "Voix")
        waitFor("the new sound on a track") { vm.project.value.audioTracks.any { it.clip != null } && vm.sampleTask.value == SampleTask.Idle }
        val record = PerfExport.takeOf(vm.project.value)
        val names = vm.project.value.audioTracks.map { it.name to it.clip?.name }
        assertNull("the pads of a deleted take are offered again (tracks: $names)", record)
    }

    /** « Pistes séparées »: a pad named in Hindi keeps its vowel signs in the file's name. */
    @Test
    fun aHindiNameStaysWholeInTheFileName() {
        val label = PerfExport.label(0, LiveClip("k.wav", "मेरी ताली", 4))
        assertTrue(label, label.endsWith("मेरी-ताली"))
    }

    /** The stems' two sides, « Pads live » moved to [pan] in the mixer. */
    private fun sides(pan: Float): Pair<Double, Double> {
        val vm = liveWithSounds()
        take(vm)
        val strip = AudioTrack.mixerChannel(PerfExport.takeOf(vm.project.value)!!.track)
        vm.session.edit { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == strip) c.copy(pan = pan) else c })) }
        assertEquals(pan, vm.project.value.mixer.channels[strip].pan)
        var files: List<File>? = null
        vm.padLive.perf.shareForTest = { files = it }
        vm.padLive.perf.shareStems(app)
        waitFor("the files") { files != null }
        val pcm = FloatWav.read(files!!.first())
        var l = 0.0
        var r = 0.0
        for (k in 0 until pcm.frames) { l += abs(pcm.data[2 * k]); r += abs(pcm.data[2 * k + 1]) }
        return l to r
    }

    /** Witness: in the middle, both sides are the same. */
    @Test
    fun inTheMiddleTheStemHasBothSides() {
        val (l, r) = sides(0f)
        assertTrue("$l / $r", l > 1 && abs(l - r) < l * 0.01)
    }

    /** « As heard »: the strip on the left, the stems are on the left as in the song. */
    @Test
    fun theStemsKeepTheSideOfTheStrip() {
        val (l, r) = sides(-1f)
        assertTrue("left $l, right $r", l > r * 1.2)
    }

    /** The missing pad is called by its name, and the pads whose sound is there are still handed over. */
    @Test
    fun theMissingPadIsSaidAndTheOthersAreReady() {
        val vm = liveWithSounds()
        take(vm)
        val record = PerfExport.takeOf(vm.project.value)!!
        val pad = record.pads.last()
        assertTrue(File(app.filesDir, "projects").walk().first { it.isFile && it.name == record.clips[pad]!!.file }.delete())
        var files: List<File>? = null
        vm.padLive.perf.shareForTest = { files = it }
        vm.padLive.perf.shareStems(app)
        waitFor("the end") { vm.padLive.perf.stems.value.let { it is PerfStemsUi.Done || it is PerfStemsUi.Failed } }
        val said = (vm.padLive.perf.stems.value as? PerfStemsUi.Failed)?.message.orEmpty()
        assertTrue("${padName(pad)} named in: $said", padName(pad) in said)
        assertEquals("the other pads' files", record.pads.size - 1, files?.size)
    }

    /** Another sound put in place of the pads on their own track: their separate files are not offered any more. */
    @Test
    fun aTakeWhoseSoundWasReplacedIsNotShared() {
        val vm = liveWithSounds()
        take(vm)
        val track = PerfExport.takeOf(vm.project.value)!!.track
        vm.session.edit { p -> p.copy(audioTracks = p.audioTracks.map { t -> if (t.id == track) t.copy(clip = t.clip!!.copy(file = "voix.wav", name = "Voix")) else t }) }
        assertNull(PerfExport.takeOf(vm.project.value))
    }

    /** Moved, turned down or faded, the pads' own sound is still the take's. */
    @Test
    fun controlATakeMovedIsStillShared() {
        val vm = liveWithSounds()
        take(vm)
        val track = PerfExport.takeOf(vm.project.value)!!.track
        vm.setAudioGain(track, 0.5f)
        assertTrue(PerfExport.takeOf(vm.project.value) != null)
    }

    /** A long name is shortened, never between a letter and its sign, wherever the cut falls. */
    @Test
    fun aLongNameIsNeverCutInsideALetter() {
        for (lead in 0..6) {
            val name = "k".repeat(lead) + "मेरी" + "कि".repeat(20)
            val label = PerfExport.label(0, LiveClip("k.wav", name, 4)).removePrefix("a1-")
            assertTrue("shortened: $label", label.length in 10..20)
            assertTrue("the start of the name: $label", name.startsWith(label))
            val next = name[label.length]
            assertTrue("cut before a sign (lead $lead): $label", Character.getType(next) !in setOf(Character.NON_SPACING_MARK.toInt(), Character.COMBINING_SPACING_MARK.toInt()))
        }
    }
}
