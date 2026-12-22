package com.pocketstudio.app.rhythm

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.instruments.InstrumentLibrary
import com.pocketstudio.app.instruments.InstrumentPanel
import com.pocketstudio.app.instruments.InstrumentUi
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import java.io.RandomAccessFile
import java.time.Duration
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.sin

/**
 * CHERCHE-18, zone « rythme », the advice the app gives, followed to the letter: a sentence that sends to a place
 * must name one that is on screen, and what was done as advised must be seen as done. Red on the frozen code.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeConseilTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Stands in for the engine, with a 20 s song whose voice (stem 3) sings three phrases. */
    private class Sink : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        fun voice(f: Long): Float {
            val t = f / 48_000.0
            return if (t in 2.0..4.5 || t in 8.0..11.0 || t in 14.0..16.0) (0.5 * sin(2 * Math.PI * 220 * t)).toFloat() else 0f
        }
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
        override fun stemsLoad(paths: Array<String>): Long = 7L
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray =
            FloatArray(maxOf(0L, minOf(count, frames - start)).toInt() * 2) { i -> if (stem == 3) voice(start + i / 2) else 0.1f }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { k ->
            var peak = 0f
            var f = frames * k / buckets
            while (f < frames * (k + 1) / buckets) { peak = maxOf(peak, kotlin.math.abs(if (stem == 3) voice(f) else 0.1f)); f += 24 }
            peak
        }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 8L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    private fun simple(on: Boolean) = SettingsStore.update(app) { it.copy(simpleMode = on) }

    @After
    fun tearDown() {
        InstrumentLibrary.file(app, InstrumentLibrary.BANKS[0]).delete()
        simple(false)
        SettingsStore.forgetForTests()
        ShadowMediaCodec.clearCodecs()
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            idle()
            Thread.sleep(5)
        }
    }

    private fun open(p: Project = Project()): RhythmViewModel {
        val id = "c18-conseil-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        waitUntil("the project never opened") { vm.project.value.name == id }
        return vm
    }

    private fun bankOnThePhone() {
        val bank = InstrumentLibrary.BANKS[0]
        val file = InstrumentLibrary.file(app, bank).apply { parentFile!!.mkdirs() }
        RandomAccessFile(file, "rw").use { it.setLength(bank.sizeBytes) }
        assertTrue(InstrumentLibrary.isInstalled(app, bank))
    }

    /** The bank downloaded as « Kit ▾ » advises, the app opened again: the list looks into it (its kits are offered). */
    @Test
    fun theBankOnThePhoneIsLookedIntoWhenTheKitsOpen() {
        bankOnThePhone()
        val vm = open()
        vm.refreshPacks()  // what « Kit ▾ » runs as it opens
        repeat(40) { idle(); Thread.sleep(5) }
        assertFalse("the bank is on the phone, the kits say it is missing", vm.library.value == LibraryState.Missing)
    }

    /** The control: the instruments' own page does look into the same file. */
    @Test
    fun control_theInstrumentsPageLooksIntoTheBank() {
        bankOnThePhone()
        val vm = open()
        vm.openLibrary()
        assertFalse(vm.library.value == LibraryState.Missing)
    }

    private fun kitSheet() {
        val choices = open().kitChoices(emptyList(), LibraryState.Missing)
        compose.setContent { PocketStudioTheme { KitSheetContent("Studio", choices, {}, {}) } }
        compose.waitForIdle()
        assertEquals(1, compose.onAllNodesWithText("Plus de kits", substring = true).fetchSemanticsNodes().size)
    }

    private fun shown(text: String) = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    /** Mode simple has no tab « Sons »: « Kit ▾ » must not send there. */
    @Test
    fun theKitsOfTheModeSimpleDoNotSendToATabItHasNot() {
        simple(true)
        kitSheet()
        assertEquals("sent to « Sons › »", 0, shown("Sons ›"))
    }

    @Test
    fun control_theKitsOfTheModeProSendToSons() {
        simple(false)
        kitSheet()
        assertEquals(1, shown("Sons ›"))
    }

    private fun beat(full: Boolean = false): Project {
        val drums = (0 until DrumPattern.PAD_COUNT).fold(DrumPattern(steps = 16).toggle(0, 0)) { d, lane ->
            if (full) d.withSample(lane, PadSample("s$lane.wav", "Son $lane")).toggle(lane, 4) else d
        }
        return Project(tempoBpm = 120.0, drums = drums)
    }

    private fun splitIn(p: Project): RhythmViewModel {
        val vm = open(p)
        val dir = StemStore.dirFor(app, "song-c18").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)), null)
        waitUntil("the stems never loaded") { vm.stemOverview.value != null }
        vm.splitVoice()
        waitUntil("the voice was never cut") { vm.remixCut.value != null || vm.sampleTask.value is SampleTask.Failed }
        return vm
    }

    /** Mode simple: the pads are in « Rythme »; « Batterie » is on no screen. */
    @Test
    fun theVoiceCutInTheModeSimpleSendsToRythme() {
        simple(true)
        val said = splitIn(beat()).remixCut.value!!.message
        assertFalse("said: « $said »", said.contains("Batterie"))
        assertTrue("said: « $said »", said.contains("Rythme"))
    }

    @Test
    fun control_theVoiceCutInTheModeProSendsToBatterie() {
        simple(false)
        assertTrue(splitIn(beat()).remixCut.value!!.message.contains("Batterie"))
    }

    @Test
    fun noPadFreeInTheModeSimpleSendsToRythme() {
        simple(true)
        val said = (splitIn(beat(full = true)).sampleTask.value as SampleTask.Failed).message
        assertTrue("the case played: « $said »", said.contains("Tous les pads"))
        assertFalse("said: « $said »", said.contains("Batterie"))
        assertTrue("said: « $said »", said.contains("Rythme"))
    }

    /** « → Pad » with the sixteen pads taken: one is chosen, and the cut takes its place. */
    @Test
    fun theCutPutOnAPadInTheModeSimpleSendsToRythme() {
        simple(true)
        val vm = splitIn(beat(full = true))
        vm.stemToPad(3, 1)
        waitUntil("no pad asked") { vm.stemPadAsk.value != null }
        vm.confirmStemPad(5)
        waitUntil("the cut never landed") { vm.remixCut.value != null }
        val said = vm.remixCut.value!!.message
        assertTrue("the case played: « $said »", said.contains("remplace"))
        assertFalse("said: « $said »", said.contains("Batterie"))
        assertTrue("said: « $said »", said.contains("Rythme"))
    }

    /** Mode Pro: the pads' chip is « Batterie »; the sampled sound's panel must name it so. */
    @Test
    fun theSampledSoundPanelOfTheModeProNamesBatterie() {
        simple(false)
        compose.setContent { PocketStudioTheme { InstrumentPanel(InstrumentUi(LibraryState.Missing, null, synthEngine = 2)) } }
        compose.waitForIdle()
        assertEquals("the sentence is there", 1, shown("Jouer ce sample au clavier"))
        assertEquals("sent to « Rythme », a tab the Mode Pro has not", 0, shown("dans Rythme"))
    }

    /** A pack of [count] sounds the decoder can read. */
    private fun packOf(count: Int): Uri {
        val zip = File(app.cacheDir, "c18-conseil.zip")
        ZipOutputStream(zip.outputStream()).use { z ->
            (1..count).forEach { z.putNextEntry(ZipEntry("Son %02d.m4a".format(it))); z.write(ByteArray(16)); z.closeEntry() }
        }
        val pass = ShadowMediaCodec.CodecConfig.Codec { input, output ->
            val n = minOf(input.remaining(), output.remaining())
            output.put(input.duplicate().also { it.limit(it.position() + n) })
            input.position(input.position() + n)
        }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_AAC, ShadowMediaCodec.CodecConfig(16 * 1024, 16 * 1024, pass))
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, 48_000, 2).apply {
            setLong(MediaFormat.KEY_DURATION, 100_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
        }
        val data = ByteArray(4_800 * 4) { if (it % 2 == 1 && (it / 200) % 2 == 0) 0x40 else 0 }
        // The import writes the sounds under these same names.
        ZipPack.extractAudio(zip.inputStream(), File(app.cacheDir, "zip-pack"), count, setOf("m4a")).forEach { (file, _) ->
            ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, Uri.fromFile(file), null), format, data)
        }
        return Uri.fromFile(zip)
    }

    private fun import(vm: RhythmViewModel, count: Int): String {
        vm.importZip(packOf(count))
        waitUntil("the import never ended") { vm.sampleTask.value !is SampleTask.Busy }
        return listOfNotNull((vm.sampleTask.value as? SampleTask.Failed)?.message, vm.notice.value, vm.done.value).joinToString(" | ")
    }

    /** Twenty sounds from pad 10 on: seven land, the thirteen others are left out; that is said. */
    @Test
    fun aPackLongerThanThePadsLeftSaysWhatStayedOut() {
        val vm = open()
        vm.selectPad(9)
        val said = import(vm, 20)
        assertNotNull("the last pad got its sound ($said)", vm.project.value.drums.lanes[15].sample)
        assertTrue("13 sounds left out, said: « $said »", said.contains("13"))
    }

    @Test
    fun control_aPackThatFitsSaysNothing() {
        val vm = open()
        vm.selectPad(9)
        val said = import(vm, 7)
        assertNotNull("($said)", vm.project.value.drums.lanes[15].sample)
        assertEquals("", said)
    }
}
