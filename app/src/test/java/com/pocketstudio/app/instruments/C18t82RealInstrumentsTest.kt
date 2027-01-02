package com.pocketstudio.app.instruments

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.*
import com.sun.net.httpserver.HttpServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.io.RandomAccessFile
import java.net.InetSocketAddress
import java.time.Duration

/** Lot C18T-82: what the search found, played again on the repaired screen model. */
@RunWith(RobolectricTestRunner::class)
class C18t82RealInstrumentsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val piano = MultiInstruments.KNOWN.first()
    private lateinit var server: HttpServer
    private val bankFile get() = InstrumentLibrary.file(app, InstrumentLibrary.bank("generaluser"))

    @Before
    fun start() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex -> ex.sendResponseHeaders(404, -1); ex.close() }
        server.start()
        PackStore.releasesBase = "http://127.0.0.1:${server.address.port}/"
        PackStore.dir(app).deleteRecursively()
        bankFile.delete()
    }

    @After
    fun stop() {
        server.stop(0)
        PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/"
        bankFile.delete()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long = 100) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(10)
    }

    // The bank's file, damaged.

    private fun openedWithBank(damaged: Boolean): RhythmViewModel {
        if (damaged) {
            bankFile.parentFile!!.mkdirs()
            RandomAccessFile(bankFile, "rw").use { it.setLength(InstrumentLibrary.bank("generaluser").sizeBytes) }
        }
        val id = "c18i-${System.nanoTime()}"
        val p = Project(name = id, tempoBpm = 100.0)
        ProjectStore(File(app.filesDir, "projects")).save(id, p.withTrack(p.track(0).copy(instrument = InstrumentChoice(0, 0, "Piano", "generaluser"))))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) { assertTrue("never opened", System.currentTimeMillis() < until); idle() }
        repeat(60) { idle() }
        assertNotNull(vm.project.value.track(0).instrument)
        return vm
    }

    @Test
    fun aDamagedBankIsSaidWhenTheProjectOpens() {
        val vm = openedWithBank(damaged = true)
        assertTrue("said: ${vm.notice.value}", vm.notice.value.orEmpty().contains("abîmée"))
    }

    // The name a kept sound gives its track.

    private fun namedAfterTheKeptSound(deleted: Boolean): String {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        while (vm.favorites.value.synth.isNotEmpty()) vm.deleteSynthFavorite(0)
        idle(300)
        vm.setSynthParam(SynthPatch.RESONANCE, 0.8f)
        vm.saveSynthFavorite("Zorglub")
        vm.addTrack()
        val track = vm.project.value.instrumentTracks.last().id
        vm.selectTrack(track)
        vm.applySynthFavorite(0)
        assertEquals("Zorglub", vm.project.value.track(track).name)
        if (deleted) vm.deleteSynthFavorite(0)
        vm.useMultiInstrument(piano.pack, piano.name, piano.fallback, track)
        return vm.project.value.track(track).name
    }

    @Test
    fun aTrackNamedByADeletedKeptSoundTakesTheNameOfItsNewSound() = assertEquals(piano.name, namedAfterTheKeptSound(deleted = true))

    @Test
    fun control_aTrackNamedByAKeptSoundTakesTheNameOfItsNewSound() = assertEquals(piano.name, namedAfterTheKeptSound(deleted = false))
}
