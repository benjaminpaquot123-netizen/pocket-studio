package com.pocketstudio.app.song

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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * REV-80: the song's logic in the view model while it plays (it was only tested stopped): the part
 * playing keeps playing, at its new place, when parts are added, moved, copied or removed around it.
 */
@RunWith(RobolectricTestRunner::class)
class SongEditWhilePlayingTest {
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
        val id = "song-edit-${System.nanoTime()}"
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
        assertEquals("the song plays its first part", 0, vm.sessionUi.value.songIndex)
        return vm
    }

    private fun RhythmViewModel.scenes() = project.value.song.map { it.scene }
    private fun RhythmViewModel.playingScene() = project.value.song[sessionUi.value.songIndex].scene

    @Test
    fun aPartInsertedBeforeThePlayingOneMovesItsPlace() {
        val vm = playing()
        vm.insertSongPart(0, 2)
        assertEquals(listOf(2, 0, 1, 2), vm.scenes())
        assertEquals("the part playing is still scene 0, now second", 1, vm.sessionUi.value.songIndex)
        vm.insertSongPart(3, 1)
        assertEquals(1, vm.sessionUi.value.songIndex)
        assertEquals(0, vm.playingScene())
    }

    @Test
    fun movingAndCopyingFollowThePlayingPart() {
        val vm = playing()
        vm.moveSongPart(0, 2)
        assertEquals(listOf(1, 2, 0), vm.scenes())
        assertEquals("moved down: it keeps playing at its new place", 2, vm.sessionUi.value.songIndex)
        vm.moveSongPart(1, 0)
        assertEquals(listOf(2, 1, 0), vm.scenes())
        assertEquals(2, vm.sessionUi.value.songIndex)
        vm.duplicateSongPart(0)
        assertEquals(listOf(2, 2, 1, 0), vm.scenes())
        assertEquals(3, vm.sessionUi.value.songIndex)
        assertEquals(0, vm.playingScene())
    }

    @Test
    fun removingAPartBeforeItOrItselfKeepsTheSongGoing() {
        val vm = playing()
        vm.moveSongPart(0, 1)
        assertEquals(listOf(1, 0, 2), vm.scenes())
        assertEquals(1, vm.sessionUi.value.songIndex)
        vm.removeSongPart(0)
        assertEquals(listOf(0, 2), vm.scenes())
        assertEquals("a part before it removed: one place up", 0, vm.sessionUi.value.songIndex)
        // The part playing removed: it finishes, then the part that followed it comes next.
        vm.removeSongPart(0)
        assertEquals(listOf(2), vm.scenes())
        val ui = vm.sessionUi.value
        assertNotNull("the removed part finishes", ui.removed)
        assertEquals(-1, ui.shownSongIndex)
        assertEquals("the part that followed it comes next", 0, ui.queued)
        assertTrue(vm.transport.value.playing)
    }
}
