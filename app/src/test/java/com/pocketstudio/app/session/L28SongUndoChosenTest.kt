package com.pocketstudio.app.session

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.Tour5AppProof3Test
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.switchScene
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * Lot L28, REV-82 and REV-81: while the song plays, the part chosen to come next (« ensuite ») is
 * followed through an insertion, and « Annuler » gives back exactly the state before it.
 */
@RunWith(RobolectricTestRunner::class)
class L28SongUndoChosenTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val stores = ArrayList<androidx.lifecycle.ViewModelStore>()

    @After
    fun clear() {
        stores.forEach { it.clear() }
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))

    /** Scenes 0, 1, 2 (one hit each) and the song 0 1 2, playing its first part. */
    private fun playing(): RhythmViewModel {
        NativeEngine.sink = Tour5AppProof3Test.SongEngine()
        val p = Project().let { it.copy(drums = it.drums.toggle(0, 0)) }
            .switchScene(1).let { it.copy(drums = it.drums.toggle(0, 4)) }
            .switchScene(2).let { it.copy(drums = it.drums.toggle(0, 8)) }
            .switchScene(0)
            .copy(song = listOf(SongPart(0), SongPart(1), SongPart(2)), tempoBpm = 120.0)
        val id = "l28-undo-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p)
        CurrentProject.set(app, id)
        val store = androidx.lifecycle.ViewModelStore().also { stores += it }
        val factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = RhythmViewModel(app) as T
        }
        val vm = androidx.lifecycle.ViewModelProvider(store, factory)[RhythmViewModel::class.java]
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.song.size != 3) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            idle(); Thread.sleep(5)
        }
        vm.togglePlay()
        idle()
        assertTrue(vm.transport.value.playing)
        assertEquals(0, vm.sessionUi.value.songIndex)
        return vm
    }

    @Test
    fun undoingAnInsertionGivesBackThePartChosenNext() {
        val vm = playing()
        vm.playSongPart(2)
        assertEquals("C chosen to come next", 2, vm.sessionUi.value.queued)
        vm.insertSongPart(0, 1)
        assertEquals(listOf(1, 0, 1, 2), vm.project.value.song.map { it.scene })
        assertEquals("C followed to its new place", 3, vm.sessionUi.value.queued)
        assertEquals(1, vm.sessionUi.value.songIndex)
        vm.undo()
        assertEquals(listOf(0, 1, 2), vm.project.value.song.map { it.scene })
        assertEquals("Annuler: the part playing as before", 0, vm.sessionUi.value.songIndex)
        assertEquals("Annuler: C is still the part chosen next", 2, vm.sessionUi.value.queued)
        vm.redo()
        assertEquals("Rétablir: C chosen at its place again", 3, vm.sessionUi.value.queued)
    }

    @Test
    fun undoingARemovalBeforeTheChosenPartKeepsIt() {
        val vm = playing()
        vm.playSongPart(2)
        vm.moveSongPart(0, 1)  // B A C, A playing (index 1), C chosen (index 2)
        assertEquals(2, vm.sessionUi.value.queued)
        vm.undo()
        assertEquals(listOf(0, 1, 2), vm.project.value.song.map { it.scene })
        assertEquals(2, vm.sessionUi.value.queued)
    }
}
