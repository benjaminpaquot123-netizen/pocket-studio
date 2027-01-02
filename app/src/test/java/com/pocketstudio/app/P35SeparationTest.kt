package com.pocketstudio.app

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.AudioDecoder
import com.pocketstudio.app.download.VerifiedFile
import com.pocketstudio.app.generate.GenerationJob
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.app.remix.CutShelfStore
import com.pocketstudio.app.remix.SeparationJob
import com.pocketstudio.app.remix.SeparationModel
import com.pocketstudio.app.remix.SeparationService
import com.pocketstudio.app.remix.SeparationState
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemSet
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.separation.Demucs
import com.pocketstudio.separation.SeparationResult
import java.io.File
import java.io.IOException
import java.net.ServerSocket
import java.security.MessageDigest
import java.time.Duration
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController

/** S-30-1, S-30-3, S-49-4: one separation after another, on a full phone, and what the wait says. */
@RunWith(RobolectricTestRunner::class)
class P35SeparationTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val spec = SeparationModel.SPEC
    private val realWork = SeparationService.work
    private val model = ByteArray(5_000) { (it % 251).toByte() }
    private val watching = CoroutineScope(Dispatchers.Unconfined)
    private val work = Work()

    /** The decoder writes the bytes the address names; the song « lente » stays in it until let go, then fails. */
    private class Work : SeparationService.Work {
        val reading = CountDownLatch(1)
        val letGo = CountDownLatch(1)
        @Volatile var full = 0
        @Volatile var modelRuns = 0
        override val available = true

        override fun decode(context: Context, uri: Uri, target: File, maxSeconds: Double, isCancelled: () -> Boolean): AudioDecoder.RawAudio {
            if (uri.toString().endsWith("lente")) {
                reading.countDown()
                letGo.await(20, TimeUnit.SECONDS)
                throw IOException("the old song broke")
            }
            if (full > 0) {
                full--
                throw IOException("write failed: ENOSPC (No space left on device)")
            }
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

    @Before
    fun setUp() {
        val sha = MessageDigest.getInstance("SHA-256").digest(model).joinToString("") { "%02x".format(it) }
        SeparationModel.SPEC = VerifiedFile("http://127.0.0.1:1/htdemucs.onnx", "htdemucs.onnx", sha, model.size.toLong())
        SeparationModel.file(app).apply { parentFile!!.mkdirs() }.writeBytes(model)
        SeparationService.work = work
        SeparationJob.set(SeparationState.Idle)
        shadowOf(app).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
    }

    @After
    fun tearDown() {
        work.letGo.countDown()
        watching.cancel()
        SeparationService.work = realWork
        SeparationModel.SPEC = spec
        SeparationJob.set(SeparationState.Idle)
        CutShelfStore.forget()
        StemStore.pin(app, null)
        listOf("stems", "models", "separation", "projects", "projects-trash", "atelier").forEach { File(app.filesDir, it).deleteRecursively() }
    }

    private fun waitUntil(what: String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 30_000
        while (!check()) {
            assertTrue(what, System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun ask(song: String) = SeparationService.separate(app, Uri.parse("content://test/$song"), song)

    private fun newService(): ServiceController<SeparationService> =
        Robolectric.buildService(SeparationService::class.java, shadowOf(app).nextStartedService).create().startCommand(0, 1)

    /** Android stops the old separation while it reads; [again] asks for the next one, then the old one breaks. */
    private fun oldOneBreaksDuringTheNewOne(again: (ServiceController<SeparationService>) -> Unit) {
        ask("lente")
        val old = newService()
        waitUntil("the old song was never read") { work.reading.count == 0L }
        old.get().onTimeout(1, 0)
        ask("Neuve")
        again(old)
        waitUntil("the new song never started") { SeparationJob.state.value.busy }
        val said = Collections.synchronizedList(mutableListOf<SeparationState>())
        watching.launch { SeparationJob.state.collect { said += it } }
        work.letGo.countDown()
        waitUntil("the new song never ended: $said") { !SeparationJob.state.value.busy }
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20)); Thread.sleep(5) }
        assertTrue("the old song's failure is shown on the new one: $said", said.none { it is SeparationState.Failed })
        assertEquals("Neuve", (SeparationJob.state.value as? SeparationState.Done)?.set?.name)
    }

    @Test
    fun theOldFailureIsNotShownOnTheNewSeparation() = oldOneBreaksDuringTheNewOne { old ->
        old.withIntent(shadowOf(app).nextStartedService).startCommand(0, 2)
    }

    /** The same when Android has made the service anew in between, as it does. */
    @Test
    fun theOldFailureIsNotShownOnANewService() = oldOneBreaksDuringTheNewOne { old ->
        old.destroy()
        newService()
    }

    /** The sound model's download asked for while the old separation stops: shown, cancellable, and no lost song is left behind. */
    @Test
    fun aDownloadWaitingForTheOldSeparationIsShownAndCancelled() {
        ask("lente")
        val service = newService()
        waitUntil("the old song was never read") { work.reading.count == 0L }
        service.get().onTimeout(1, 0)
        GenerationJob.set(ModelDownload.Idle)
        try {
            SeparationService.downloadGenerationModel(app)
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 2)
            waitUntil("the wait is not shown") { GenerationJob.download.value is ModelDownload.Running }
            SeparationService.cancelGenerationDownload(app)
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 3)
            work.letGo.countDown()
            waitUntil("the cancelled download never ended") { GenerationJob.download.value == ModelDownload.Idle }
            SeparationJob.set(SeparationState.Idle)
            SeparationJob.recover(app)
            assertEquals("a song is said cut off at the next start", SeparationState.Idle, SeparationJob.state.value)
        } finally {
            GenerationJob.set(ModelDownload.Idle)
        }
    }

    private fun choose(song: String): StemSet {
        SeparationJob.set(SeparationState.Idle)
        ask(song)
        val service = newService().get()
        waitUntil("the job never ended") { shadowOf(service).isStoppedBySelf }
        return (SeparationJob.state.value as SeparationState.Done).set
    }

    @Test
    fun onAFullPhoneASongAlreadySeparatedIsFoundAgain() {
        val old = choose("Ancienne")
        val catalog = projectCatalog(app)
        val id = catalog.create(Project(name = "Mon remix", remix = Remix(setId = old.id, name = old.name)))
        listOf("Un", "Deux", "Trois").forEach(::choose)
        catalog.deleteForever(catalog.delete(id))
        val before = work.modelRuns
        work.full = 1
        choose("Ancienne")
        assertEquals("the song in the list was wiped, then separated all over again", before, work.modelRuns)
    }

    private fun shown(service: ServiceController<SeparationService>): String =
        (shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications + shadowOf(service.get()).lastForegroundNotification)
            .joinToString(" / ") { "${it.extras.getCharSequence(Notification.EXTRA_TITLE)} : ${it.extras.getCharSequence(Notification.EXTRA_TEXT)}" }

    @Test
    fun theWaitForACancelledSeparationSaysWhy() {
        ask("lente")
        val service = newService()
        waitUntil("the old song was never read") { work.reading.count == 0L }
        SeparationService.cancel(app)
        service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 2)
        ask("Neuve")
        service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 3)
        val said = shown(service)
        assertTrue(said, "La séparation annulée finit de s'arrêter : « Neuve » passe juste après." in said)
    }

    /** The song waiting for a cancelled download is given up from the notification, or by Android: nothing is said to be read any more. */
    @Test
    fun aSongGivenUpWhileItWaitsForTheDownloadIsNoLongerShown() {
        givenUpWhileWaiting { service ->
            SeparationService.cancel(app)
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 4)
        }
        assertEquals(SeparationState.Idle, SeparationJob.state.value)
        givenUpWhileWaiting { it.get().onTimeout(1, 0) }
        assertTrue("${SeparationJob.state.value}", SeparationJob.state.value is SeparationState.Failed)
    }

    private fun givenUpWhileWaiting(giveUp: (ServiceController<SeparationService>) -> Unit) {
        @Suppress("UNCHECKED_CAST") val specs = GenerationModel.SPECS as MutableList<VerifiedFile>
        val first = specs[0]
        val silent = ServerSocket(0)
        specs[0] = VerifiedFile("http://127.0.0.1:${silent.localPort}/${first.fileName}", first.fileName, "0", 50_000L)
        try {
            SeparationService.downloadGenerationModel(app)
            val service = newService()
            val line = silent.accept()
            SeparationService.cancelGenerationDownload(app)
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 2)
            ask("Neuve")
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 3)
            assertTrue("the song waits", SeparationJob.state.value.busy)
            giveUp(service)
            line.close()
            silent.close()
            waitUntil("the download never ended") { shadowOf(service.get()).isStoppedBySelf }
        } finally {
            silent.close()
            specs[0] = first
            GenerationJob.set(ModelDownload.Idle)
        }
    }

    @Test
    fun theWaitForACancelledDownloadSaysWhy() {
        @Suppress("UNCHECKED_CAST") val specs = GenerationModel.SPECS as MutableList<VerifiedFile>
        val first = specs[0]
        // A server that never answers: the download stays on its way until the socket closes.
        val silent = ServerSocket(0)
        specs[0] = VerifiedFile("http://127.0.0.1:${silent.localPort}/${first.fileName}", first.fileName, "0", 50_000L)
        try {
            SeparationService.downloadGenerationModel(app)
            val service = newService()
            val line = silent.accept()
            SeparationService.cancelGenerationDownload(app)
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 2)
            ask("Neuve")
            service.withIntent(shadowOf(app).nextStartedService).startCommand(0, 3)
            val said = shown(service)
            line.close()
            silent.close()
            assertTrue(said, "Le téléchargement annulé finit de s'arrêter : « Neuve » passe juste après." in said)
            waitUntil("the song never had its turn") { SeparationJob.state.value is SeparationState.Done }
        } finally {
            silent.close()
            specs[0] = first
            GenerationJob.set(ModelDownload.Idle)
        }
    }
}
