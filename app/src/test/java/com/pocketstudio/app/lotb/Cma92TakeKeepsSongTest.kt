package com.pocketstudio.app.lotb

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.Tour5AppProof3Test
import com.pocketstudio.app.rhythm.ClosingSaves
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot B, CMA-92: « Quand je choisis une prise pendant la lecture du morceau entier, la lecture continue sur tout le
 * morceau. » A seat touched « Prise 1 » while the whole song played (1/104) and was left looping the Intro (1/8).
 */
@RunWith(RobolectricTestRunner::class)
class Cma92TakeKeepsSongTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = androidx.lifecycle.ViewModelStore()

    @After
    fun tearDown() {
        store.clear()
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun clip(file: String, take: Int) = AudioClip(file, "Prise 12:00", seconds = 4.0, take = take)

    @Test
    fun choosingATakeKeepsTheWholeSongPlaying() {
        NativeEngine.sink = Tour5AppProof3Test.SongEngine()
        File(app.filesDir, "projects").deleteRecursively()
        val factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T = RhythmViewModel(app) as T
        }
        val vm = androidx.lifecycle.ViewModelProvider(store, factory)[RhythmViewModel::class.java]
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(0, 4)
        vm.renameScene(0, "Intro")
        vm.selectScene(0)
        repeat(3) { vm.addSongPart(0) }
        vm.addSongPart(1)
        vm.addAudioTrack()
        vm.session.edit { p -> p.copy(audioTracks = p.audioTracks.map { it.copy(clip = clip("b.wav", 2), previous = clip("a.wav", 1)) }) }
        val id = vm.project.value.audioTracks.first().id

        vm.toggleSong()
        assertTrue("the whole song plays", vm.transport.value.playing)
        assertTrue("the whole song plays", vm.sessionUi.value.songIndex >= 0)
        assertFalse(vm.loopPart.value)

        vm.chooseTake(id, 0)
        assertEquals("a.wav", vm.project.value.audioTracks.first().clip?.file)
        assertTrue("still playing after a take is chosen", vm.transport.value.playing)
        assertTrue("still the whole song, not a part in a loop: ${vm.sessionUi.value}", vm.sessionUi.value.songIndex >= 0)
        assertFalse("not one part in a loop", vm.loopPart.value)
        vm.togglePlay()
    }
}
