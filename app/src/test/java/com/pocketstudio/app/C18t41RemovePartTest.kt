package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.renameScene
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-41, V1-108: a part taken out of the song: its neighbour is shown, and the part taken out is named. */
@RunWith(RobolectricTestRunner::class)
class C18t41RemovePartTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Intro, Refrain, Drop, one part each; stopped. */
    private fun song(shown: Int): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(0, 1)
        vm.duplicateScene()
        vm.toggleHit(0, 2)
        vm.session.edit { p ->
            p.renameScene(0, "Intro").renameScene(1, "Refrain").renameScene(2, "Drop").switchScene(shown)
                .copy(song = listOf(SongPart(0), SongPart(1), SongPart(2)))
        }
        return vm
    }

    @Test
    fun removingThePartShownShowsItsNeighbourAndNamesIt() {
        val vm = song(shown = 1)
        vm.removeSongPart(1)
        assertEquals("the part that took its place", 2, vm.project.value.scene)
        assertTrue("which part was taken out: ${vm.done.value}", vm.done.value.orEmpty().contains("Refrain"))
        vm.undo()
        assertEquals("one ↶ brings all back", 3 to 1, vm.project.value.song.size to vm.project.value.scene)
    }

    @Test
    fun removingTheLastPartShowsTheOneBefore() {
        val vm = song(shown = 2)
        vm.removeSongPart(2)
        assertEquals(1, vm.project.value.scene)
        assertTrue("${vm.done.value}", vm.done.value.orEmpty().contains("Drop"))
    }

    /** Another part shown: it stays shown. */
    @Test
    fun controlRemovingAnotherPartKeepsTheOneShown() {
        val vm = song(shown = 0)
        assertNull(vm.done.value)
        vm.removeSongPart(2)
        assertEquals(0, vm.project.value.scene)
    }

    /** A B A C: the brick shown still plays in the song after one of its parts is taken out: it stays shown. */
    @Test
    fun removingAPartWhoseBrickPlaysElsewhereKeepsItShown() {
        val vm = song(shown = 0)
        vm.session.edit { it.copy(song = listOf(SongPart(0), SongPart(1), SongPart(0), SongPart(2))) }
        vm.removeSongPart(2)
        assertEquals(listOf(0, 1, 2), vm.project.value.song.map { it.scene })
        assertEquals("brick A stays shown", 0, vm.project.value.scene)
    }
}
