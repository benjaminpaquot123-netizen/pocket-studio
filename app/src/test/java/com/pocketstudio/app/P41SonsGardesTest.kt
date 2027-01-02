package com.pocketstudio.app

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.library.troubleNotice
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.favoritesBackWith
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-41: « gardé » is said once the sound is written (S-21-5); a take cut short is not a kept sound (S-n3-6). */
@RunWith(RobolectricTestRunner::class)
class P41SonsGardesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dir = File(app.filesDir, MySoundStore.DIR)
    private val index = File(dir, MySoundStore.INDEX)
    private val favorites = File(app.filesDir, "favorites.json")
    private val blocked = File(app.filesDir, "favorites.json.tmp")

    private class Sink : CommandSink {
        private var next = 100L
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 48_000L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int) = ExportResult.Ok
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(2 * 48_000)
        override fun exportDestroy(target: Long) = Unit
    }

    @Before
    fun setUp() {
        I18n.lang = Lang.FR
        dir.deleteRecursively()
        runBlocking { MySoundLibrary.refresh(app) }
        MySoundLibrary.troubleRead()
        favorites.delete()
        blocked.deleteRecursively()
    }

    @After
    fun tearDown() {
        wait(20)
        NativeEngine.sink = null
        setUp()
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun wait(turns: Int) = repeat(turns) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(10) }

    /** Everything said from the touch on « Garder ». */
    private fun saidAsIKeep(meanwhile: (RhythmViewModel) -> Unit = {}): List<String> {
        val id = "p41-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = "Nuit").addTrack("Lead")!!)
        CurrentProject.set(app, id)
        NativeEngine.sink = Sink()
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != "Nuit") { assertTrue("the project never opened", System.currentTimeMillis() < until); wait(1) }
        val said = java.util.Collections.synchronizedList(ArrayList<String>())
        val ear = CoroutineScope(Dispatchers.Unconfined)
        try {
            ear.launch { vm.notice.collect { if (it != null) said += it } }
            said.clear()
            vm.saveSynthFavorite("Mon lead")
            meanwhile(vm)
            wait(40)
        } finally {
            ear.cancel()
        }
        return said.toList()
    }

    @Test
    fun aSoundThatCouldNotBeWrittenIsNeverSaidKept() {
        blocked.mkdirs()
        File(blocked, "x").writeText("in the way")
        val said = saidAsIKeep()
        assertTrue("said: $said", said.any { "n'ont pas pu être écrits" in it })
        assertEquals("said before: $said", emptyList<String>(), said.filter { "n'ont pas pu être écrits" !in it })
    }

    /** Control: written, it is said kept. */
    @Test
    fun control_aSoundWrittenIsSaidKept() {
        val said = saidAsIKeep()
        assertTrue("on the phone", "Mon lead" in favorites.readText())
        assertTrue("said: $said", said.any { "Mon lead" in it })
    }

    /** What was said while the sound was being written stays: « gardé » comes late and never covers it. */
    @Test
    fun aWordSaidMeanwhileIsNotCoveredByKept() {
        val said = saidAsIKeep { it._notice.value = "Autre chose" }
        assertTrue("on the phone", "Mon lead" in favorites.readText())
        assertEquals(listOf("Autre chose"), said)
    }

    /** Another sound on the track shown. */
    private fun other(vm: RhythmViewModel) = vm.session.edit { p ->
        val t = p.track(vm.selectedTrack.value)
        p.withTrack(t.copy(synth = t.synth.with(com.pocketstudio.model.SynthPatch.CUTOFF, 0.123f)))
    }

    /** « Remplacer » a kept sound: the same, « gardé » only once it is written. */
    @Test
    fun aSoundReplacedThatCouldNotBeWrittenIsNeverSaidKept() {
        val said = ArrayList<String>()
        saidAsIKeep { vm ->
            wait(40)
            favorites.delete()
            blocked.mkdirs()
            File(blocked, "x").writeText("in the way")
            other(vm)
            val ear = CoroutineScope(Dispatchers.Unconfined)
            ear.launch { vm.notice.collect { if (it != null) said += it } }
            vm.saveSynthFavorite("Mon lead")
            assertTrue("witness: « Remplacer » is offered", vm.keptNameClash.value != null)
            said.clear()
            vm.resolveKeptNameClash("Mon lead")
            wait(40)
            ear.cancel()
        }
        assertTrue("said: $said", said.any { "n'ont pas pu être écrits" in it })
        assertEquals("said before: $said", emptyList<String>(), said.filter { "n'ont pas pu être écrits" !in it })
    }

    /** A kept 303 sound taken out: said at once with its « Annuler », it is no « Remplacer ». */
    @Test
    fun aKept303SoundTakenOutIsSaidAtOnce() {
        saidAsIKeep { vm ->
            vm.saveAcidFavorite("Mon acide")
            wait(40)
            vm.deleteAcidFavorite(0)
            assertEquals("Favori « Mon acide » supprimé.", vm.notice.value)
            assertTrue("« Annuler » comes with it", vm.favoritesBackWith(vm.notice.value))
        }
    }

    /** Two sounds kept one after the other, faster than they are written: the second is told too. */
    @Test
    fun theSecondOfTwoSoundsKeptQuicklyIsToldToo() {
        val said = saidAsIKeep { other(it); it.saveSynthFavorite("Mon autre lead") }
        assertTrue("on the phone", "Mon autre lead" in favorites.readText())
        assertTrue("said: $said", said.any { "Mon autre lead" in it })
    }

    private fun keep(name: String): File = runBlocking {
        File(dir, MySoundLibrary.keep(app, Pcm(FloatArray(960), 2, 48_000), name, "vocal").file)
    }

    /** What the library says as it opens, hours later. */
    private fun open(): String? {
        dir.listFiles()!!.forEach { it.setLastModified(System.currentTimeMillis() - 2 * MySoundStore.STALE_MS) }
        runBlocking { MySoundLibrary.refresh(app) }
        return MySoundLibrary.trouble.value?.let(::troubleNotice)
    }

    private fun refuse(sound: File) = index.writeText(index.readText().replace("\"id\":\"${sound.nameWithoutExtension}\"", "\"id\":\"../x\""))

    private fun takeCutShort(from: File) = from.copyTo(File(dir, "0123456789abcdef.wav"))

    @Test
    fun aTakeCutShortIsNotAKeptSoundOfAListReadInPart() {
        val refused = keep("Voix")
        val other = keep("Boucle")
        refuse(refused)
        assertNotNull("control: the sound refused is told", open())
        MySoundLibrary.troubleRead()
        takeCutShort(other)
        assertNull("a take never kept is told as a kept sound", open())
    }

    /** The same once the list was written again (its copy read in part is put aside). */
    @Test
    fun aTakeCutShortIsNotAKeptSoundOnceTheListIsWrittenAgain() {
        val refused = keep("Voix")
        keep("Boucle")
        refuse(refused)
        assertNotNull(open())
        MySoundLibrary.troubleRead()
        val other = keep("Refrain")
        takeCutShort(other)
        assertNull("a take never kept is told as a kept sound", open())
    }

    /** Control: with a take cut short beside it, a sound the list refuses is still told. */
    @Test
    fun control_theSoundRefusedIsStillTold() {
        val refused = keep("Voix")
        val other = keep("Boucle")
        refuse(refused)
        takeCutShort(other)
        assertNotNull("nothing said", open())
    }

    /** Control: no list at all, nobody knows which were kept: they are all told. */
    @Test
    fun control_soundsWithoutAnyListAreTold() {
        keep("Voix")
        assertTrue(index.delete())
        assertNotNull("nothing said", open())
    }
}
