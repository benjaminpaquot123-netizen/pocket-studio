package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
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

/**
 * C18-rythme, one way out of a function that forgets what the others do.
 * Red on purpose: each test says what the user should get. The `control_` tests are green.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeOublisTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private class Sink : CommandSink {
        private var next = 1L
        @Volatile var swaps = 0
        /** The velocity last sent for each (pad, step). */
        val hits = java.util.concurrent.ConcurrentHashMap<Pair<Int, Int>, Float>()
        override fun sceneSwaps(): Int = swaps
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) {
            // CMD_SET_DRUM_HIT (10): velocity in value, pad in a, step in b's low 16 bits.
            if (target == 0L && type == 10) hits[a to (b and 0xFFFF)] = value
        }
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult = ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(0)
        override fun exportDestroy(target: Long) = Unit
    }

    private val sink = Sink()
    private var opened: RhythmViewModel? = null

    @After
    fun tearDown() {
        opened?.let { if (it.transport.value.playing) it.togglePlay() }
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
        Thread.sleep(5)
    }

    private fun open(p: Project): RhythmViewModel {
        val id = "c18o-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        opened = vm
        val until = System.currentTimeMillis() + 40_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(50)
        }
        idle(300)
        return vm
    }

    private fun song(): Project {
        val p = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }.copySceneTo(1)
        return p.copy(song = listOf(SongPart(0, bars = 1), SongPart(1, bars = 1)))
    }

    /** The song plays, a new empty part is added: « Suivre » goes off for it. */
    private fun newPartWhilePlaying(): RhythmViewModel {
        val vm = open(song())
        assertTrue("« Suivre » is on at first", vm.followSong.value)
        vm.toggleWholeSong()
        assertTrue(vm.transport.value.playing)
        vm.newSongPart(copy = false)
        assertFalse("« Suivre » is off while the new part is filled", vm.followSong.value)
        return vm
    }

    @Test
    fun followIsBackAfterTheStructurePageStop() {
        val vm = newPartWhilePlaying()
        vm.toggleSong()
        assertFalse(vm.transport.value.playing)
        assertTrue("the screens no longer follow the song", vm.followSong.value)
    }

    @Test
    fun followIsBackOnceTheSongHasEnded() {
        val vm = newPartWhilePlaying()
        var turns = 0
        while (vm.transport.value.playing && turns++ < 40) { sink.swaps++; idle(300) }
        assertFalse("the song never ended", vm.transport.value.playing)
        assertTrue("the screens no longer follow the song", vm.followSong.value)
    }

    @Test
    fun control_followIsBackAfterTheGeneralStop() {
        val vm = newPartWhilePlaying()
        vm.togglePlay()
        assertFalse(vm.transport.value.playing)
        assertTrue(vm.followSong.value)
    }

    /** « Ma basse » kept, then another sound: [again] keeps it over « Ma basse », or renames another kept sound to it. */
    private fun replaced(byRename: Boolean) {
        val vm = open(Project())
        vm.saveSynthFavorite("Ma basse")
        val first = vm.favorites.value.synth.single { it.name == "Ma basse" }.sound
        vm.setSynthParam(0, if (first.with(0, 0.41f) == first) 0.73f else 0.41f)
        vm.saveSynthFavorite(if (byRename) "Autre basse" else "Ma basse")
        if (byRename) vm.renameSynthFavorite(vm.favorites.value.synth.indexOfFirst { it.name == "Autre basse" }, "Ma basse")
        assertEquals("the app asks", "Ma basse", vm.keptNameClash.value?.name)
        vm.resolveKeptNameClash("Ma basse")
        assertFalse("replaced", first == vm.favorites.value.synth.single { it.name == "Ma basse" }.sound)
        assertTrue("no « Annuler » after « Remplacer »: the first sound is lost", vm.canUndoFavoriteDelete)
        vm.undoFavoriteDelete()
        assertEquals(first, vm.favorites.value.synth.single { it.name == "Ma basse" }.sound)
    }

    @Test
    fun aKeptSoundReplacedByAnotherCanBeBroughtBack() = replaced(byRename = false)

    @Test
    fun control_aKeptSoundReplacedByARenameCanBeBroughtBack() = replaced(byRename = true)

    /** « Montre-moi » shows a hit on pad 7; [edit]: another pad touched before it closes. What the engine then plays there. */
    private fun shownHitLeft(edit: Boolean): Float {
        val vm = open(Project())
        val p = vm.project.value
        vm.tutoDemo(p.copy(drums = p.drums.toggle(6, 1)))
        assertTrue("the demonstration is heard", (sink.hits[6 to 1] ?: 0f) > 0f)
        if (edit) vm.toggleHit(9, 2)
        vm.tutoDemo(null)
        assertTrue("the grid is right", vm.project.value.drums.lanes[6].hits[1] == null)
        vm.togglePlay()
        idle(200)
        return sink.hits[6 to 1] ?: 0f
    }

    @Test
    fun aDemonstrationCutByAnEditIsNoLongerHeard() = assertEquals("the shown hit still plays", 0f, shownHitLeft(edit = true), 0f)

    @Test
    fun control_aDemonstrationClosedIsNoLongerHeard() = assertEquals(0f, shownHitLeft(edit = false), 0f)
}
