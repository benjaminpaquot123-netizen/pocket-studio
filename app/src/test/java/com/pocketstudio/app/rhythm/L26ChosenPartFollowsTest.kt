package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot L26, LOT-RESTES-1: « Jouer depuis la partie choisie » follows the chosen part after a removal, a move or
 * another version of the song (the raw index used to point at whatever part took its place).
 */
@RunWith(RobolectricTestRunner::class)
class L26ChosenPartFollowsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Three scenes (different hits), the song A B C, stopped. */
    private fun threeParts(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.toggleHit(0, 1)
        vm.duplicateScene()
        vm.toggleHit(0, 2)
        vm.selectScene(0)
        listOf(0, 1, 2).forEach(vm::addSongPart)
        assertEquals(3, vm.project.value.song.size)
        return vm
    }

    private fun startOf(vm: RhythmViewModel): List<String> {
        vm.playStartsForTest = mutableListOf()
        vm.toggleWholeSong()
        return vm.playStartsForTest!!.toList()
    }

    @Test
    fun aPartRemovedBeforeTheChosenOneKeepsTheChosenPart() {
        val vm = threeParts()
        vm.playSongPart(2)  // C
        vm.removeSongPart(0)
        assertEquals("C is now the 2nd part: the song starts there", listOf("song 1"), startOf(vm))
    }

    @Test
    fun theChosenPartRemovedStartsFromTheTop() {
        val vm = threeParts()
        vm.playSongPart(1)  // B
        vm.removeSongPart(1)
        assertEquals("B is gone: not C in its place, the song from bar 1", listOf("song 0"), startOf(vm))
    }

    @Test
    fun theChosenPartMovedIsFollowed() {
        val vm = threeParts()
        vm.playSongPart(0)  // A
        vm.moveSongPart(0, 2)
        assertEquals("A moved to the end: the song starts there", listOf("song 2"), startOf(vm))
    }

    @Test
    fun aPartInsertedBeforeTheChosenOneIsFollowed() {
        val vm = threeParts()
        vm.playSongPart(1)  // B
        vm.insertSongPart(0, 2)
        assertEquals("B is now the 3rd part", listOf("song 2"), startOf(vm))
    }

    @Test
    fun undoAfterAMoveFindsTheChosenPartAgain() {
        val vm = threeParts()
        vm.moveSongPart(0, 2)  // B C A
        vm.playSongPart(2)  // A
        vm.undo()  // A B C
        assertEquals("Annuler: A is first again, and still the one chosen", listOf("song 0"), startOf(vm))
    }
}
