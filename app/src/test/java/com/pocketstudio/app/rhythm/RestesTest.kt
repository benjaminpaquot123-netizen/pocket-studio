package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot RESTES: what was left of the composition and bench sorts. */
@RunWith(RobolectricTestRunner::class)
class RestesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Two scenes, the song A B, stopped. */
    private fun twoParts(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.duplicateScene()
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        return vm
    }

    /** R1 (C11): part B looping (« ▶ cette partie »), « ▶ le morceau » plays the song from bar 1, not from where it is. */
    @Test
    fun r1SongButtonDuringAPartLoopRestartsFromBarOne() {
        val vm = twoParts()
        vm.selectScene(1)
        vm.togglePart()
        assertTrue(vm.transport.value.playing)
        assertTrue(vm.loopPart.value)
        vm.playStartsForTest = mutableListOf()
        vm.toggleWholeSong()
        assertTrue("the song plays", vm.transport.value.playing)
        assertFalse("« ⟳ Partie » off", vm.loopPart.value)
        assertEquals("« ▶ le morceau » during B's loop: the song from its first part", listOf("song 0"), vm.playStartsForTest)
    }

    /** R1: after a « Jouer depuis… » choice, the part loop then « ▶ le morceau » start from the part chosen. */
    @Test
    fun r1PlayFromChoiceIsKeptAfterAPartLoop() {
        val vm = twoParts()
        vm.playSongPart(1)
        if (vm.transport.value.playing) vm.togglePlay()
        vm.selectScene(1)
        vm.togglePart()
        vm.playStartsForTest = mutableListOf()
        vm.toggleWholeSong()
        assertEquals("« Jouer depuis… › B » is a choice: kept", listOf("song 1"), vm.playStartsForTest)
    }
}
