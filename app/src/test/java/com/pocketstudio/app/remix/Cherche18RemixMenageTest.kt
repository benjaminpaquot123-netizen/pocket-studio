package com.pocketstudio.app.remix

import android.app.Application
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectSession
import com.pocketstudio.model.Remix
import com.pocketstudio.separation.Demucs
import com.pocketstudio.separation.SeparationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.security.MessageDigest
import java.time.Duration

/**
 * CHERCHE-18, zone remix (red test, nothing repaired): what the app's own clean-up of the separated songs takes
 * away without a word. Bytes stand for the audio: no song here.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixMenageTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val spec = SeparationModel.SPEC
    private val realWork = SeparationService.work
    private val modelBytes = ByteArray(5_000) { (it % 251).toByte() }
    private var modelRuns = 0

    @After
    fun tearDown() {
        SeparationService.work = realWork
        SeparationModel.SPEC = spec
        SeparationJob.set(SeparationState.Idle)
        CutShelfStore.forget()
        StemStore.pin(app, null)
        listOf("stems", "models", "separation", "projects", "projects-trash", "atelier").forEach { File(app.filesDir, it).deleteRecursively() }
    }

    /** The decoder writes the bytes the address names: one address, one song. */
    private inner class FakeWork : SeparationService.Work {
        override val available = true

        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio {
            target.parentFile?.mkdirs()
            target.writeText(uri.toString())
            return AudioDecoder.RawAudio(target, 2, 44_100, 12L * 44_100)
        }

        override fun separate(model: File, raw: AudioDecoder.RawAudio, outDir: File, progress: Demucs.Progress): Pair<SeparationResult, String> {
            modelRuns++
            outDir.mkdirs()
            Demucs.STEMS.forEach { File(outDir, "$it.wav").writeBytes(ByteArray(64)) }
            return SeparationResult.Ok to ""
        }

        override fun analyse(dir: File) = SongInfo(bpm = 124.0)

        override fun availableMemory(context: Context) = Long.MAX_VALUE
    }

    private fun ready() {
        val sha = MessageDigest.getInstance("SHA-256").digest(modelBytes).joinToString("") { "%02x".format(it) }
        SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:1/htdemucs.onnx", "htdemucs.onnx", sha, modelBytes.size.toLong())
        SeparationModel.file(app).apply { parentFile!!.mkdirs() }.writeBytes(modelBytes)
        SeparationService.work = FakeWork()
    }

    /** « Choisir une chanson » : [song] through the real service, to its end. */
    private fun choose(song: String): StemSet {
        SeparationJob.set(SeparationState.Idle)
        SeparationService.separate(app, Uri.parse("content://test/$song"), song)
        val service = Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1).get()
        val until = System.currentTimeMillis() + 30_000
        while (!shadowOf(service).isStoppedBySelf) {
            assertTrue("the job never ended", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
        return (SeparationJob.state.value as SeparationState.Done).set
    }

    private fun kept() = StemStore.list(app).map { it.name }.toSet()

    /** A saved project playing [song], then a new session of it that takes the song out and is saved. */
    private fun takeOut(song: StemSet, thenSaveAgain: Boolean = false): String {
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Mon remix", remix = Remix(setId = song.id, name = song.name)))
        repeat(if (thenSaveAgain) 2 else 1) { n ->
            val session = ProjectSession(id, catalog.store.load(id)!!, catalog.store, CoroutineScope(Dispatchers.Unconfined), Dispatchers.IO)
            session.edit { it.copy(remix = Remix(), name = "Mon remix ${n + 1}") }
            assertTrue(runBlocking { session.flush() })
        }
        return id
    }

    @Test
    fun theSongOfTheCopyBeforeTheSessionStaysOnThePhone() {
        ready()
        val id = takeOut(choose("Ancienne"))
        listOf("Un", "Deux", "Trois").forEach(::choose)
        val catalog = projectCatalog(app)
        val copy = catalog.store.load(catalog.restoreOpening(id, "Mon remix (avant)"))!!
        assertEquals("the copy still names its song", "Ancienne", copy.remix.name)
        assertTrue("the copy came back and its song was thrown away: ${kept()}", "Ancienne" in kept())
    }

    /** Control: once no copy plays it any more, the old song follows the usual rule. */
    @Test
    fun controlTheSongNoCopyPlaysAnyMoreGoes() {
        ready()
        takeOut(choose("Ancienne"), thenSaveAgain = true)
        listOf("Un", "Deux", "Trois").forEach(::choose)
        assertEquals(setOf("Un", "Deux", "Trois"), kept())
    }

    @Test
    fun aSongStillInTheListIsFoundAgainWithoutSeparatingItAgain() {
        ready()
        val old = choose("Ancienne")
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Mon remix", remix = Remix(setId = old.id, name = old.name)))
        listOf("Un", "Deux", "Trois").forEach(::choose)
        catalog.deleteForever(catalog.delete(id))
        assertTrue("the list still shows it: ${kept()}", "Ancienne" in kept())
        val before = modelRuns
        choose("Ancienne")
        assertEquals("the song in the list was separated all over again", before, modelRuns)
    }

    /** Control: chosen again while it is one of the last three, the song is there at once. */
    @Test
    fun controlARecentSongIsFoundAgainAtOnce() {
        ready()
        choose("Ancienne")
        choose("Un")
        val before = modelRuns
        choose("Ancienne")
        assertEquals(before, modelRuns)
    }
}
