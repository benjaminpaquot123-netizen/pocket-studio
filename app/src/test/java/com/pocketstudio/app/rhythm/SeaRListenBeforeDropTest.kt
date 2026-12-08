package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.Tour5AppProof3Test
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * SEA-32: « Quand je touche « écouter juste avant le premier grand moment », la lecture part juste
 * avant ce moment, pas de l'intro. » Touched while the song already plays (the Guide's button), it
 * used to stop only; it restarts from before the Drop.
 */
@RunWith(RobolectricTestRunner::class)
class SeaRListenBeforeDropTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private val store = androidx.lifecycle.ViewModelStore()

    @After
    fun tearDown() {
        // The view model's coroutines end before the stand-in engine goes (none reaches the real one).
        store.clear()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    /** Twelve one-bar parts of A, then « Montée », then « Drop »: the lead-in starts at part 5. */
    private fun vmWithLateDrop(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = RhythmViewModel(app) as T
        }
        val vm = androidx.lifecycle.ViewModelProvider(store, factory)[RhythmViewModel::class.java]
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(0, 4)
        vm.duplicateScene()
        vm.toggleHit(0, 8)
        vm.renameScene(1, "Montée")
        vm.renameScene(2, "Drop")
        vm.selectScene(0)
        repeat(12) { vm.addSongPart(0) }
        vm.addSongPart(1)
        vm.addSongPart(2)
        return vm
    }

    @Test
    fun touchedWhilePlayingItRestartsJustBeforeTheDrop() {
        NativeEngine.sink = Tour5AppProof3Test.SongEngine()
        val vm = vmWithLateDrop()
        vm.toggleSong()
        assertTrue("the song plays from its intro", vm.transport.value.playing)
        vm.playStartsForTest = mutableListOf()
        vm.listenFromDrop()
        assertTrue("still playing after « écouter juste avant »", vm.transport.value.playing)
        assertEquals(listOf("listen 5"), vm.playStartsForTest)
        assertEquals(5, vm.playFrom.value)
        vm.togglePlay()
    }
}
