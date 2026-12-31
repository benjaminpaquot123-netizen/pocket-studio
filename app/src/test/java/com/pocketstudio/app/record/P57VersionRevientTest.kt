package com.pocketstudio.app.record

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** S-t1804-4: « Je supprime une version puis « Annuler » : elle revient, même après une prise ou un redémarrage. » */
@RunWith(RobolectricTestRunner::class)
class P57VersionRevientTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val id = "p57-" + System.nanoTime()

    @Before
    fun setUp() {
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(id, Project(name = id, songVersions = (1..3).map { version(it.toLong()) }).sanitized())
    }

    @After
    fun tearDown() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** Each its own music: [at] times the first brick. */
    private fun version(at: Long) = SongVersion(at = at, song = List(at.toInt()) { SongPart(0) })

    private fun idle(ms: Long = 300) = repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun open(): RhythmViewModel {
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 15_000
        while (vm.project.value.name != id) {
            assertTrue("never opened", System.currentTimeMillis() < until)
            idle(50)
        }
        return vm
    }

    private fun RhythmViewModel.ats() = project.value.songVersions.map { it.at }

    @Test
    fun itComesBackAfterATake() {
        val vm = open()
        vm.dropSongVersion(1)
        assertEquals("control: gone", listOf(1L, 3L), vm.ats())
        // What a take leaves: a version of before it first, and a song of its own.
        vm.session.edit { p -> p.copy(song = List(5) { SongPart(0) }, songVersions = listOf(version(9)) + p.songVersions) }
        vm.dropSongVersion(UNDO_DROP)
        idle()
        assertTrue("version 2 did not come back: ${vm.ats()}", 2L in vm.ats())
        assertEquals("the others are all there", setOf(9L, 1L, 2L, 3L), vm.ats().toSet())
        assertEquals("the take stays", 5, vm.project.value.song.size)
        vm.undo()
        assertEquals("one step of its own", listOf(9L, 1L, 3L), vm.ats())
    }

    @Test
    fun itComesBackAfterTheAppStartedAgain() {
        val vm = open()
        vm.dropSongVersion(1)
        idle()
        runBlocking { vm.session.flush() }
        ClosingSaves.awaitIdleBlocking(15_000)
        val again = open()
        assertEquals("control: gone in the file too", listOf(1L, 3L), again.ats())
        again.dropSongVersion(UNDO_DROP)
        idle()
        assertEquals("version 2 did not come back", listOf(1L, 2L, 3L), again.ats())
        // Once is enough: nothing comes a second time.
        again.dropSongVersion(UNDO_DROP)
        idle()
        assertEquals(listOf(1L, 2L, 3L), again.ats())
    }

    @Test
    fun control_takenBackByTheArrowItIsNotDoubled() {
        val vm = open()
        vm.dropSongVersion(1)
        vm.undo()
        assertEquals(listOf(1L, 2L, 3L), vm.ats())
        vm.dropSongVersion(UNDO_DROP)
        idle()
        assertEquals(listOf(1L, 2L, 3L), vm.ats())
    }

    @Test
    fun control_rightAfterItComesBack() {
        val vm = open()
        vm.dropSongVersion(1)
        vm.dropSongVersion(UNDO_DROP)
        idle()
        assertEquals(listOf(1L, 2L, 3L), vm.ats())
    }

    /** On a full list, the oldest of all cannot come back: it waits until there is room. */
    @Test
    fun theOldestWaitsForRoom() {
        val vm = open()
        vm.dropSongVersion(2)
        vm.session.edit { p -> p.copy(songVersions = (11L..18L).map(::version)) }
        vm.dropSongVersion(UNDO_DROP)
        idle()
        assertEquals("control: no room", SongVersion.MAX, vm.ats().size)
        assertTrue("control: not back", 3L !in vm.ats())
        vm.session.edit { p -> p.copy(songVersions = p.songVersions.dropLast(1)) }
        vm.dropSongVersion(UNDO_DROP)
        idle()
        assertTrue("version 3 did not come back once there was room: ${vm.ats()}", 3L in vm.ats())
    }

    /** Taken back by ↶, then made the song: it is not said « supprimée » any more, nor doubled. */
    @Test
    fun madeTheSongItIsNotOfferedAgain() {
        val vm = open()
        vm.dropSongVersion(1)
        vm.undo()
        vm.restoreSongVersion(1)
        idle()
        ClosingSaves.awaitIdleBlocking(15_000)
        assertEquals("control: it is the song", 2, vm.project.value.song.size)
        assertTrue("still offered in the sheet", !DroppedVersion.waits(app, vm.project.value))
        vm.dropSongVersion(UNDO_DROP)
        idle()
        assertTrue("there twice: ${vm.ats()}", 2L !in vm.ats())
    }
}
