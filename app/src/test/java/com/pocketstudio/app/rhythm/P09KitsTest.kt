package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadLayer
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Scene
import com.pocketstudio.model.addAudioTrack
import com.pocketstudio.model.withAudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.math.abs

/** Lot P-09: small defects of the pads, the kits and the sounds brought in. */
@RunWith(RobolectricTestRunner::class)
class P09KitsTest {
    private data class Cmd(val target: Long, val type: Int, val value: Float, val a: Int, val b: Int)

    /** Stands in for the engine: keeps what it is told and what each private engine knew when it rendered. */
    private class Sink : CommandSink {
        private var next = 1L
        private val said = ArrayList<Cmd>()
        private val rendered = ArrayList<List<Cmd>>()

        /** Set: a sound being put in the engine waits there. */
        @Volatile var gate: CountDownLatch? = null

        /** A sound waits at [gate]. */
        @Volatile var held = false

        @Synchronized override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) { said += Cmd(target, type, value, a, b) }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long {
            gate?.let { held = true; it.await(30, TimeUnit.SECONDS) }
            return synchronized(this) { next++ }
        }
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult {
            keep(target)
            return ExportResult.Ok
        }
        /** The length asked of the last capture. */
        @Volatile var asked = 0L

        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray {
            asked = frames
            keep(target)
            return FloatArray(2 * 4800) { 0.1f * kotlin.math.sin(it * 0.05f) }
        }
        override fun exportDestroy(target: Long) = Unit
        @Synchronized private fun keep(target: Long) { rendered += said.filter { it.target == target } }
        @Synchronized fun renders() = rendered.toList()
        @Synchronized fun live(type: Int) = said.filter { it.target == 0L && it.type == type }
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val sink = Sink()

    @After
    fun tearDown() {
        sink.gate?.countDown()
        repeat(10) { pass(50) }
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = repeat((ms / 50).toInt().coerceAtLeast(1)) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            pass(50)
        }
    }

    private fun open(p: Project, vararg files: String): RhythmViewModel {
        val id = "p09-${System.nanoTime()}"
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save(id, p.copy(name = MARK))
        files.forEach { f ->
            val folder = File(store.folder(id), "samples").apply { mkdirs() }
            FloatWav.write(File(folder, f), Pcm(FloatArray(48_000) { 0.5f }, 1, 48_000))
        }
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == MARK }
        files.forEach { f -> waitUntil("the sound never loaded") { vm.padSamples.native(f) != null } }
        return vm
    }

    private fun tone(seconds: Double = 0.5) = Pcm(FloatArray((seconds * 48_000).toInt()) { kotlin.math.sin(it * 0.05).toFloat() * 0.5f }, 1, 48_000)

    private fun withClip(clip: AudioClip, base: Project = Project()): Project {
        val p = base.addAudioTrack("Voix")!!
        return p.withAudioTrack(p.audioTracks.last().copy(clip = clip))
    }

    private val clip = AudioClip("a.wav", "Voix", 1.0, loopSteps = 16, bpm = 120.0)

    /** A file named [name] with [seconds] of sound, that the decoder can read. */
    private fun soundFile(seconds: Double, name: String = "p09.m4a", rate: Int = 8_000): Uri {
        val copy = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, copy))
        val file = File(app.cacheDir, name).apply { writeBytes(ByteArray(16)) }
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, rate, 1).apply {
            setLong(MediaFormat.KEY_DURATION, (seconds * 1_000_000).toLong())
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray((seconds * rate).toInt() * 2) { if (it % 2 == 1 && (it / 50) % 2 == 0) 0x40 else 0 }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        return Uri.fromFile(file)
    }

    @Suppress("UNCHECKED_CAST")
    private fun task(vm: RhythmViewModel, now: SampleTask) {
        val f = RhythmViewModel::class.java.getDeclaredField("_sampleTask").apply { isAccessible = true }
        (f.get(vm) as MutableStateFlow<SampleTask>).value = now
    }

    /** V2-182: « Je touche « Effacer » : un message dit combien de coups sont partis, avec Annuler. » */
    @Test
    fun clearingAPadSaysHowManyHitsWentWithUndo() {
        val vm = open(Project().let { it.copy(drums = it.drums.toggle(0, 0).toggle(0, 4).toggle(0, 8)) })
        vm.selectPad(0)
        vm.clearPad()
        assertEquals("Coups effacés : 3", vm.done.value)
        vm.undoDone()
        assertEquals("hits back", 3, vm.project.value.drums.lanes[0].hits.size)
        vm.selectPad(5)
        vm.clearPad()
        assertEquals("a pad already empty says nothing", null, vm.done.value)
    }

    /** C18-rythme-231: « L'erreur d'un pad ne s'affiche plus quand je passe sur un autre pad. » */
    @Test
    fun anotherPadLeavesTheErrorBehind() {
        val vm = open(Project())
        vm.selectPad(0)
        task(vm, SampleTask.Failed("illisible"))
        vm.selectPad(1)
        assertEquals("chosen", SampleTask.Idle, vm.sampleTask.value)
        task(vm, SampleTask.Failed("illisible"))
        vm.hitPad(2)
        assertEquals("hit", SampleTask.Idle, vm.sampleTask.value)
        val busy = SampleTask.Busy("Lecture…")
        task(vm, busy)
        vm.selectPad(3)
        vm.hitPad(4)
        assertEquals("a work going on stays shown", busy, vm.sampleTask.value)
        task(vm, SampleTask.Idle)
    }

    /** C18-rythme-67: « J'ajoute une couche au-dessus d'une couche à 127 : l'appli dit qu'il n'y a plus de place. » */
    @Test
    fun aLayerAboveOneAt127IsSaidToHaveNoRoom() {
        val pad = PadSample("a.wav", "Caisse", layers = listOf(PadLayer("b.wav", "Fort", PadLayer.FROM_RANGE.last)))
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, pad)) }, "a.wav", "b.wav")
        assertTrue("the screen would say that a sound is being placed", vm.addPadLayer(0, tone(), "Neuf"))
        pass(2_000)
        assertEquals(listOf("Fort"), vm.project.value.drums.lanes[0].sample!!.layers.map { it.name })
        assertTrue("said: ${vm.notice.value}", vm.notice.value.orEmpty().startsWith("Plus de place"))
    }

    /** C18-rythme-67: the « Couches » sheet is a window over the page: the page's notice alone was hidden behind it. */
    @Test
    fun noRoomForALayerIsSaidOverThePadSheet() {
        val pad = PadSample("a.wav", "Caisse", layers = listOf(PadLayer("b.wav", "Fort", PadLayer.FROM_RANGE.last)))
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, pad)) }, "a.wav", "b.wav")
        org.robolectric.shadows.ShadowToast.reset()
        vm.addPadLayer(0, tone(), "Neuf")
        pass(2_000)
        val said = org.robolectric.shadows.ShadowToast.getTextOfLatestToast().orEmpty()
        assertTrue("said over the windows: « $said »", said.startsWith("Plus de place"))
    }

    /** C18-rythme-424: « J'importe un son long : le nombre de mesures annoncé est le vrai. » In 5/4 a loop holds 51 bars. */
    @Test
    fun theBarsSaidAreTheLongestLoops() {
        val vm = open(Project(tempoBpm = 200.0, beatsPerBar = 5).addAudioTrack()!!)
        vm.importAudio(vm.project.value.audioTracks[0].id, soundFile(80.0))
        waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip != null }
        val bars = vm.project.value.audioTracks[0].clip!!.loopSteps / vm.project.value.stepsPerBar
        assertEquals("control: the loop's own bars", 51, bars)
        val said = vm.notice.value.orEmpty()
        assertTrue("said: $said", "51" in said && "64" !in said)
    }

    /** C18-rythme-98: « Un seul ↶ enlève le son et la piste audio créée pour lui. » */
    @Test
    fun oneUndoTakesTheSoundAndTheTrackMadeForIt() {
        val vm = open(Project())
        vm.placeOnAudioTrack(tone(), "Vent")
        waitUntil("the sound was never placed") { vm.project.value.audioTracks.any { it.clip?.name == "Vent" } }
        vm.undo()
        assertEquals("audio tracks left", 0, vm.project.value.audioTracks.size)
    }

    /** The user's own change while the sound arrives keeps its own step. */
    @Test
    fun aChangeWhileTheSoundArrivesKeepsItsOwnStep() {
        val vm = open(Project())
        sink.gate = CountDownLatch(1)
        vm.placeOnAudioTrack(tone(), "Vent")
        waitUntil("the sound never came to the engine") { sink.held }
        vm.selectPad(0)
        vm.toggleStep(2)
        sink.gate!!.countDown()
        waitUntil("the sound was never placed") { vm.project.value.audioTracks.any { it.clip?.name == "Vent" } }
        vm.undo()
        assertEquals("audio tracks left", 0, vm.project.value.audioTracks.size)
        assertEquals("the hit put meanwhile", 1, vm.project.value.drums.lanes[0].hits.size)
    }

    /** C18-rythme-313: « Je touche une case pendant « Montre-moi » : la démonstration ne s'entend plus. » */
    @Test
    fun aCellTouchedDuringTheDemonstrationSilencesIt() {
        val vm = open(Project(tempoBpm = 120.0))
        vm.tutoDemo(vm.project.value.copy(tempoBpm = 77.0))
        assertEquals("control: the demonstration is heard", 77f, sink.live(CMD_SET_TEMPO).last().value, 0.01f)
        vm.selectPad(0)
        vm.toggleStep(1)
        assertEquals("shown", 120.0, vm.project.value.tempoBpm, 0.0)
        assertEquals("heard", 120f, sink.live(CMD_SET_TEMPO).last().value, 0.01f)
    }

    /** The next pictures of the same demonstration do not bring it back; the next demonstration is shown and heard. */
    @Test
    fun theNextPicturesOfADemonstrationTouchedStayAway() {
        val vm = open(Project(tempoBpm = 120.0))
        vm.tutoDemo(vm.project.value.copy(tempoBpm = 77.0))
        vm.selectPad(0)
        vm.toggleStep(1)
        val mine = vm.project.value
        vm.tutoDemo(mine.copy(tempoBpm = 78.0))
        assertEquals("shown", 120.0, vm.project.value.tempoBpm, 0.0)
        assertEquals("heard", 120f, sink.live(CMD_SET_TEMPO).last().value, 0.01f)
        vm.tutoDemo(null)
        assertEquals("the project after it", mine, vm.project.value)
        vm.tutoDemo(mine.copy(tempoBpm = 79.0))
        assertEquals("control: the next demonstration is heard", 79f, sink.live(CMD_SET_TEMPO).last().value, 0.01f)
        vm.tutoDemo(null)
        assertEquals("heard after it", 120f, sink.live(CMD_SET_TEMPO).last().value, 0.01f)
    }

    /** C18-rythme-441: « Je capture le morceau : la capture attend que l'instrument soit chargé. » */
    @Test
    fun theCaptureWaitsForTheInstrument() {
        val vm = open(Project())
        vm.holdMultiLoading("piano")
        vm.resampleSong(1)
        pass(1_500)
        assertEquals("captured without its instrument", 0, sink.renders().size)
        vm.holdMultiLoading(null)
        waitUntil("never captured: ${vm.sampleTask.value}") { sink.renders().size == 1 }
    }

    /** « Annuler » while the capture waits: nothing is captured. */
    @Test
    fun aCaptureCancelledWhileItWaitsNeverComes() {
        val vm = open(Project())
        vm.holdMultiLoading("piano")
        vm.resampleSong(1)
        pass(500)
        vm.cancelResample()
        waitUntil("still at work: ${vm.sampleTask.value}") { vm.sampleTask.value !is SampleTask.Busy }
        vm.holdMultiLoading(null)
        pass(1_000)
        assertEquals("captures", 0, sink.renders().size)
        assertEquals("sounds put on the pad", null, vm.project.value.drums.lanes[0].sample)
    }

    /** C18-rythme-375: « Je garde un son d'une piste audio : il se rejoue avec le volume et les fondus de la piste. » */
    @Test
    fun aKeptClipHasItsVolumeAndItsFades() {
        val vm = open(withClip(clip.copy(gain = 0.5f, fadeIn = 0.4f, fadeOut = 0.2f)), "a.wav")
        val before = MySoundLibrary.sounds.value.map { it.id }.toSet()
        assertTrue(vm.keepAudioClipInLibrary(vm.project.value.audioTracks[0].id))
        waitUntil("never kept: ${vm.notice.value}") { MySoundLibrary.sounds.value.any { it.id !in before } }
        val id = MySoundLibrary.sounds.value.first { it.id !in before }.id
        var kept: Pcm? = null
        CoroutineScope(Dispatchers.Main).launch { kept = MySoundLibrary.load(app, id) }
        waitUntil("never read back") { kept != null }
        val at = { seconds: Double -> kept!!.data[(seconds * 48_000).toInt() * kept!!.channels] }
        // The file holds 0.5 everywhere.
        assertEquals("start, half the fade in, middle, half the fade out", listOf(0f, 0.125f, 0.25f, 0.125f), listOf(0.0, 0.2, 0.6, 0.9).map { s -> Math.round(at(s) * 1000) / 1000f })
    }

    /** S-72-1: « Un son nommé « Mr. Oizo » ou « v1.2 » garde son nom entier. » */
    @Test
    fun aReferenceKeepsItsWholeName() {
        val vm = open(Project())
        val names = listOf("Mr. Oizo", "v1.2", "v1.2.m4a", "Oizo.mp3").map { file ->
            var read: Boolean? = null
            CoroutineScope(Dispatchers.Main).launch { read = vm.loadGuideReference(soundFile(4.0, file, 48_000)) }
            waitUntil("never read") { read != null }
            assertTrue("control: « $file » reads", read!!)
            vm.guideReference.value!!.name
        }
        assertEquals(listOf("Mr. Oizo", "v1.2", "v1.2", "Oizo"), names)
    }

    /** S-88-1: « Un fichier de presque deux minutes, pris en entier, n'est pas dit trop long. » */
    @Test
    fun aFileOfAlmostTwoMinutesIsNotSaidTooLong() {
        assertTrue("control: cut at two minutes", isFileCut(Pcm(FloatArray(120 * 8_000), 1, 8_000)))
        val vm = open(Project())
        vm.selectPad(0)
        vm.importSample(soundFile(119.7))
        waitUntil("never landed: ${vm.sampleTask.value}") { vm.project.value.drums.lanes[0].sample != null && vm.sampleTask.value !is SampleTask.Busy }
        assertFalse("said: ${vm.notice.value}", "seul le début" in vm.notice.value.orEmpty())
    }

    /** The same on an audio track, which holds five minutes. */
    @Test
    fun aFileOfAlmostFiveMinutesIsNotSaidTooLongOnATrack() {
        val vm = open(Project().addAudioTrack()!!)
        vm.importAudio(vm.project.value.audioTracks[0].id, soundFile(299.7))
        waitUntil("never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip != null }
        assertFalse("said: ${vm.notice.value}", "seul le début" in vm.notice.value.orEmpty())
    }

    /** S-91-8: « Je remplace le fichier d'un clip de boucle ou de scène : son volume, ses fondus et sa scène restent. » */
    @Test
    fun aFileInPlaceOfALoopKeepsItsSettings() {
        val two = Project(scenes = listOf(Scene("A", DrumPattern()), Scene("B", DrumPattern())), scene = 0)
        for (old in listOf(clip.copy(scene = 1, start = 16, once = true), clip)) {
            val vm = open(withClip(old.copy(gain = 0.4f, fadeIn = 0.2f, fadeOut = 0.3f), two), "a.wav")
            vm.importAudio(vm.project.value.audioTracks[0].id, soundFile(1.0))
            waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
            val now = vm.project.value.audioTracks[0].clip!!
            assertEquals("gain, fades", listOf(0.4f, 0.2f, 0.3f), listOf(now.gain, now.fadeIn, now.fadeOut))
            assertEquals("scene, start, once", listOf(old.scene, old.start, old.once), listOf(now.scene, now.start, now.once))
        }
    }

    /** S-91-12: « Je déplace ou règle un clip pendant qu'un son arrive : mon réglage reste. » */
    @Test
    fun aSettingMadeWhileTheFileArrivesStays() {
        val song = Project(song = List(4) { com.pocketstudio.model.SongPart(0) })
        val vm = open(withClip(clip.copy(song = true, start = 16), song), "a.wav")
        val id = vm.project.value.audioTracks[0].id
        sink.gate = CountDownLatch(1)
        vm.importAudio(id, soundFile(1.0))
        waitUntil("the sound never came to the engine") { sink.held }
        vm.setAudioGain(id, 0.3f)
        vm.setAudioStart(id, 3)
        val moved = vm.project.value.audioTracks[0].clip!!.start
        assertTrue("control: moved", moved != 16)
        sink.gate!!.countDown()
        waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        val now = vm.project.value.audioTracks[0].clip!!
        assertEquals("gain, start", 0.3f to moved, now.gain to now.start)
    }

    /** C18-rythme-60: « Une coupe posée pendant la recherche des attaques est gardée. », and one taken away stays away. */
    @Test
    fun theCutsTouchedDuringTheSearchStayAsLeft() {
        val vm = open(Project().let { it.copy(drums = it.drums.withSample(0, PadSample("a.wav", "Boucle"))) }, "a.wav")
        vm.selectPad(0)
        vm.openSlicer()
        waitUntil("the attacks never came") { !vm.slicer.value!!.busy }
        vm.toggleSliceMarker(0.7f)
        vm.setSliceSensitivity(0.8f)
        assertTrue("control: searching", vm.slicer.value!!.busy)
        vm.toggleSliceMarker(0.4f)
        vm.toggleSliceMarker(0.7f)
        waitUntil("the attacks never came back") { !vm.slicer.value!!.busy }
        val cuts = vm.slicer.value!!.markers
        assertTrue("the cut placed during the search is gone: $cuts", 0.4f in cuts)
        assertTrue("the cut taken away during the search is back: $cuts", cuts.none { abs(it - 0.7f) < 0.01f })
    }

    /** C18-rythme-440: « Une partie capturée sur un pad sonne comme la même partie exportée. »: both engines are told the same. */
    @Test
    fun aCaptureIsToldWhatTheExportIs() {
        val vm = open(Project().let { it.copy(drums = it.drums.toggle(0, 0).toggle(3, 6)) })
        vm.setExportWhat(ExportWhat.Loop)
        vm.exportWav()
        waitUntil("nothing exported") { sink.renders().size == 1 }
        pass(1_000)
        vm.resampleSong(1)
        waitUntil("nothing captured: ${vm.sampleTask.value}") { sink.renders().size == 2 }
        val (export, capture) = sink.renders().map { r -> r.map { it.copy(target = 0) } }
        assertTrue("control: something is told", export.size > 100)
        assertEquals("told to the export only", emptyList<Cmd>(), (export - capture.toSet()).take(5))
        assertEquals("told to the capture only", emptyList<Cmd>(), (capture - export.toSet()).take(5))
        assertEquals("the same order", export, capture)
    }

    private companion object {
        const val MARK = "P-09"

        // engine/NativeEngine.kt, private there.
        const val CMD_SET_TEMPO = 6
    }

    /** The tempo changed while the capture waits: its length is the bars at the tempo captured. */
    @Test
    fun theTempoChangedWhileTheCaptureWaitsGivesItsLength() {
        val vm = open(Project(tempoBpm = 120.0))
        vm.holdMultiLoading("piano")
        vm.resampleSong(1)
        pass(500)
        vm.setTempo(60.0)
        vm.holdMultiLoading(null)
        waitUntil("never captured: ${vm.sampleTask.value}") { sink.renders().size == 1 }
        assertEquals("tempo captured", 60f, sink.renders()[0].last { it.type == CMD_SET_TEMPO }.value, 0.01f)
        assertEquals("frames", OfflineExport.framesFor(1, 60.0, 4).toLong(), sink.asked)
    }

    /** « Montre-moi » begun while the sound arrives: the demonstration never becomes the project. */
    @Test
    fun aSoundLandingDuringTheDemonstrationLandsInTheProject() {
        val vm = open(Project(tempoBpm = 120.0))
        sink.gate = CountDownLatch(1)
        vm.placeOnAudioTrack(tone(), "Vent")
        waitUntil("the sound never came to the engine") { sink.held }
        vm.tutoDemo(vm.project.value.copy(tempoBpm = 77.0))
        sink.gate!!.countDown()
        waitUntil("the sound was never placed") { vm.project.value.audioTracks.any { it.clip?.name == "Vent" } }
        assertEquals("the project's tempo", 120.0, vm.project.value.tempoBpm, 0.0)
    }

    /** A clip played once per part never loops: a long file there is not said too long for a loop. */
    @Test
    fun aLongFileInPlaceOfAClipPlayedOnceIsNotSaidTooLongForALoop() {
        val fast = Project(tempoBpm = 240.0)
        val vm = open(withClip(clip.copy(once = true), fast), "a.wav")
        vm.importAudio(vm.project.value.audioTracks[0].id, soundFile(70.0))
        waitUntil("the file never landed: ${vm.sampleTask.value}") { vm.project.value.audioTracks[0].clip?.file != "a.wav" }
        assertTrue("control: longer than the longest loop", vm.project.value.audioTracks[0].clip!!.seconds > vm.maxLoopSteps() * 15.0 / 240.0)
        assertEquals("said", null, vm.notice.value)
    }
}
