package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * F14, DIALOG-34 (tour 6 F a #8, tour 5): « Quand j'ajoute une partie, le morceau garde toutes ses parties d'avant dans
 * le même ordre. » The part header's « + Nouvelle partie (copie de …) » (Mode simple), on an empty song and on a song
 * already made.
 */
@RunWith(RobolectricTestRunner::class)
class F14NewPartKeepsTheSongTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun fresh(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.toggleHit(0, 0) }
    }

    @Test
    fun aNewPartAfterAPartLoopingAloneKeepsItFirst() {
        val vm = fresh()
        vm.newSongPart(copy = true)
        val b = vm.project.value.scene
        vm.selectScene(b)
        vm.newSongPart(copy = true)
        val c = vm.project.value.scene
        assertEquals("A, B, then C", listOf(0, b, c), vm.project.value.song.map { it.scene })
    }

    @Test
    fun aNewPartKeepsEveryPartBeforeItInItsOrder() {
        val vm = fresh()
        vm.addSongPart(0)
        vm.newSongPart(copy = true)
        val b = vm.project.value.scene
        vm.addSongPart(0)
        vm.addSongPart(b)
        val before = vm.project.value.song.map { it.scene }
        vm.selectScene(0)
        vm.newSongPart(copy = true)
        val c = vm.project.value.scene
        assertEquals("the parts before, in their order, then the new one", before + c, vm.project.value.song.map { it.scene })
    }
}
