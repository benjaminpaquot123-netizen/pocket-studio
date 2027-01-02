package com.pocketstudio.app.mixer

import android.app.Application
import android.media.AudioFormat
import android.media.MediaFormat
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.MasterPro
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowMediaCodec
import org.robolectric.shadows.ShadowMediaExtractor
import org.robolectric.shadows.util.DataSource
import java.io.File
import kotlin.math.PI
import kotlin.math.sin

/** Lot C18T-N8: a reference song's file is never lost, never left behind, never heard under another's name. */
@RunWith(RobolectricTestRunner::class)
class C18tN8MasterProTest {
    private class Sink : CommandSink {
        /** InstallReference's loudness, in order (NaN: none). */
        val references = java.util.Collections.synchronizedList(ArrayList<Float>())
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            if (type == 191) references += value
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = 1
        override fun sampleFrames(handle: Long): Long = 0
        override fun sampleRelease(handle: Long) = Unit
        override fun exportCreate(): Long = 1
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, "references")
    private val projects = File(app.filesDir, "projects")
    private val store = ProjectStore(projects)
    private val project = MutableStateFlow(Project())
    private val scope = CoroutineScope(Job() + Dispatchers.Unconfined)
    private val sink = Sink()
    /** What happens while the phone reads the song. */
    @Volatile private var whileReading: () -> Unit = {}

    private val controller = MasterProController(
        scope, app, project,
        edit = { _, f -> project.value = project.value.copy(mixer = project.value.mixer.copy(pro = f(project.value.mixer.pro ?: MasterPro()))) },
        sync = {}, setInsertType = { _, _, _ -> }, setMonoBass = {}, projectId = { "p" },
    )

    @Before
    fun setUp() {
        val asItIs = ShadowMediaCodec.CodecConfig.Codec { input, output -> whileReading(); output.put(input) }
        ShadowMediaCodec.addDecoder(MediaFormat.MIMETYPE_AUDIO_FLAC, ShadowMediaCodec.CodecConfig(64 * 1024, 64 * 1024, asItIs))
        listOf(dir, projects, File(app.filesDir, "projects-trash")).forEach { it.deleteRecursively() }
        dir.mkdirs()
    }

    @After
    fun tearDown() {
        close()  // the reference held in the engine is shared by every controller: none left for the next test
        NativeEngine.sink = null
        ShadowMediaCodec.clearCodecs()
        ShadowMediaExtractor.reset()
    }

    /** Two seconds of a tone, read by the phone's decoder (stood in for: it hands the samples over as they are). */
    private fun song(name: String, hz: Double): Uri {
        val uri = Uri.fromFile(File(app.cacheDir, name).apply { writeBytes(ByteArray(8)) })
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_FLAC, RATE, 1).apply {
            setLong(MediaFormat.KEY_DURATION, 2_000_000L)
            setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_8BIT)
        }
        val tone = ByteArray(RATE * 2) { i -> (128 + 40 * sin(i * 2.0 * PI * hz / RATE)).toInt().toByte() }
        ShadowMediaExtractor.addTrack(DataSource.toDataSource(app, uri, null), format, tone)
        return uri
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            if (System.currentTimeMillis() > end) error("waited in vain: $what")
            Thread.sleep(5)
        }
    }

    /** Imports a song; the name of its file. */
    private fun import(uri: Uri): String {
        controller.importReference(uri)
        until("the import") { !controller.live.value.busy }
        assertEquals(null, controller.live.value.error)
        return project.value.mixer.pro!!.reference!!
    }

    private fun close() {
        controller.close()
        ClosingSaves.awaitIdleBlocking(20_000)
    }

    private fun files() = dir.list()!!.toSet()

    /** The closing save fails: the file still says the first reference, whose sound must be there at the next opening. */
    @Test
    fun aClosingSaveThatFailsLeavesTheReferenceTheFileNames() {
        val first = import(song("low.wav", 100.0))
        store.save("p", project.value)
        val second = import(song("high.wav", 5_000.0))
        close()
        assertEquals(first, store.load("p")!!.mixer.pro!!.reference)
        assertEquals(setOf(first, second), files())
    }

    /** « La version d'avant cette séance » keeps its reference too. */
    @Test
    fun theVersionBeforeTheSessionKeepsItsReference() {
        val first = import(song("low.wav", 100.0))
        store.save("p", project.value)
        store.keepOpening("p")
        val second = import(song("high.wav", 5_000.0))
        repeat(2) { store.save("p", project.value) }
        close()
        assertEquals(setOf(first, second), files())
    }

    /** Witness: once no file of the project names a reference, it goes at the closing. */
    @Test
    fun aReferenceNoFileNamesGoes() {
        import(song("low.wav", 100.0))
        val second = import(song("high.wav", 5_000.0))
        repeat(2) { store.save("p", project.value) }
        close()
        assertEquals(setOf(second), files())
    }

    /** The unreadable project was set aside, a blank one opened under its id: its references wait for its repair. */
    @Test
    fun anUnreadableProjectSetAsideKeepsItsReferences() {
        val theirs = File(dir, "p~1.wav").apply { writeBytes(ByteArray(8)); setLastModified(System.currentTimeMillis() - 60_000) }
        File(projects, "p-illisible-${System.currentTimeMillis() - 30_000}").apply { mkdirs() }.resolve("project.json").writeText("{ half a fi")
        val mine = import(song("low.wav", 100.0))
        controller.clearReference()
        repeat(2) { store.save("p", project.value) }
        close()
        assertTrue("the set aside project's", theirs.isFile)
        assertTrue("the blank one's own, that nobody names", mine !in files())
    }

    /** The same when it could not be set aside: its files are still there, unreadable. */
    @Test
    fun anUnreadableProjectLeftInPlaceKeepsItsReferences() {
        val theirs = File(dir, "p~1.wav").apply { writeBytes(ByteArray(8)) }
        File(projects, "p").apply { mkdirs() }.resolve("project.json").writeText("{ half a fi")
        close()
        assertTrue(theirs.isFile)
    }

    /** The same when the song came back from its copy: the damaged file is kept beside it. */
    @Test
    fun anUnreadableProjectBackFromItsCopyKeepsItsReferences() {
        val theirs = File(dir, "p~1.wav").apply { writeBytes(ByteArray(8)); setLastModified(System.currentTimeMillis() - 60_000) }
        store.save("p", project.value)
        File(projects, "p/project.json.illisible-${System.currentTimeMillis()}").writeText("{ half a fi")
        close()
        assertTrue(theirs.isFile)
    }

    /** The project closes while a song is being read: its file, that nobody names, does not stay. */
    @Test
    fun closingDuringAnImportLeavesNoFile() {
        var closed = false
        whileReading = {
            if (!closed) {
                closed = true
                scope.cancel()
                controller.close()
            }
        }
        controller.importReference(song("low.wav", 100.0))
        until("the reading stops") { closed && !controller.live.value.busy }
        ClosingSaves.awaitIdleBlocking(20_000)
        assertEquals(null, project.value.mixer.pro?.reference)
        assertEquals(emptySet<String>(), files())
    }

    /** A reference whose file cannot be read: said, and the one before it is no longer in the engine. */
    @Test
    fun anUnreadableReferenceIsSaidAndTheOneBeforeIsNotHeard() {
        NativeEngine.sink = sink
        val good = import(song("low.wav", 100.0))
        until("the first one installed") { sink.references.lastOrNull()?.isNaN() == false }
        controller.setListen(NativeEngine.LISTEN_REFERENCE)
        File(dir, "p~9.wav").writeBytes(ByteArray(8))
        val withGood = project.value
        project.value = Project(mixer = Mixer(pro = MasterPro(reference = "p~9.wav", referenceName = "B", referenceLufs = -8f)))
        controller.attach()
        until("said") { controller.live.value.error != null }
        // S-n8-4 (P-37): « Un fichier de référence illisible : le message dit qu'il s'agit de la référence. »
        assertEquals("Impossible de lire ce fichier de référence.", controller.live.value.error)
        assertTrue("nothing in the engine", sink.references.last().isNaN())
        assertEquals("the master is heard, not a silence", NativeEngine.LISTEN_MASTER, controller.live.value.listen)
        // « Annuler »: the readable one is heard again, and nothing is said any more.
        project.value = withGood
        controller.attach()
        until("$good again") { !sink.references.last().isNaN() }
        assertEquals(null, controller.live.value.error)
    }

    /** While another reference is being read, the one before it is already out of the engine. */
    @Test
    fun theOneBeforeIsNotHeardWhileTheNextIsRead() {
        NativeEngine.sink = sink
        val first = import(song("low.wav", 100.0))
        until("the first one installed") { sink.references.lastOrNull()?.isNaN() == false }
        val withFirst = project.value
        import(song("high.wav", 2_000.0))
        until("the second one installed") { sink.references.last().let { !it.isNaN() && it == project.value.mixer.pro!!.referenceLufs } }
        sink.references.clear()
        project.value = withFirst
        controller.attach()
        until("$first again") { sink.references.lastOrNull()?.isNaN() == false }
        assertTrue("the engine still held the second one while the first was read", sink.references.first().isNaN())
    }

    /** The file named is gone: the project's older one never plays under its name. */
    @Test
    fun aReferenceGoneNeverPlaysAnotherFile() {
        NativeEngine.sink = sink
        import(song("low.wav", 100.0)).let { File(dir, it).renameTo(File(dir, "p.wav")) }
        until("installed") { sink.references.isNotEmpty() }
        sink.references.clear()
        project.value = Project(mixer = Mixer(pro = MasterPro(reference = "p~9.wav", referenceName = "B", referenceLufs = -8f)))
        controller.attach()
        until("said") { controller.live.value.error != null }
        assertTrue(sink.references.all { it.isNaN() })
        assertEquals(null, controller.referenceBands())
    }

    /** A song's long name never ends on half an emoji. */
    @Test
    fun theReferencesNameKeepsItsEmojiWhole() {
        import(song("a".repeat(39) + "\uD83C\uDFB9b.wav", 100.0))
        assertEquals("a".repeat(39), project.value.mixer.pro!!.referenceName)
    }

    private companion object {
        const val RATE = 48_000
    }
}
