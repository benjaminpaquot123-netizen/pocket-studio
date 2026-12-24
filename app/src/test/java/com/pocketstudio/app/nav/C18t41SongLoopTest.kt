package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone « morceau »: what is tied to a part follows that part. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t41SongLoopTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun song() = h.start(simple = false) {
        songWithTracks()
        session.edit { it.copy(song = listOf(SongPart(0, 1), SongPart(0, 2), SongPart(0, 3), SongPart(0, 4))) }
    }

    /** The part of the song the loop covers, told by its repeats (each part has its own here). */
    private fun looped(): List<Int> = h.vm.songLoop.value?.let { r -> h.vm.project.value.song.slice(r).map { it.repeats } }.orEmpty()

    @Test
    fun theLoopStaysOnItsPartWhenAnEarlierOneIsRemoved() {
        song()
        h.vm.setSongLoop(1..1)
        assertEquals(listOf(2), looped())
        h.vm.removeSongPart(0)
        compose.waitForIdle()
        assertEquals("the loop moved to another part", listOf(2), looped())
    }

    @Test
    fun theLoopStaysOnItsPartWhenAnEarlierOneIsCopied() {
        song()
        h.vm.setSongLoop(1..1)
        h.vm.duplicateSongPart(0)
        compose.waitForIdle()
        assertEquals("the loop moved to another part", listOf(2), looped())
    }

    @Test
    fun theLoopStaysOnItsPartWhenOneIsAdded() {
        song()
        h.vm.setSongLoop(1..1)
        h.vm.insertSongPart(0, 0)
        compose.waitForIdle()
        assertEquals("the loop moved to another part", listOf(2), looped())
    }
}
