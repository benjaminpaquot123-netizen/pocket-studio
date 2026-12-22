package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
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
class Cherche18MorceauSongLoopTest {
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

    /** A take from bar 3 of its part, « Tout le morceau », then back to « La partie A »: it starts at bar 3 again. */
    @Test
    fun aTakeKeepsItsBarThereAndBack() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p ->
                p.copy(song = listOf(SongPart(0, 4)), audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("a.wav", "Prise", seconds = 2.0, take = 1, start = 32, scene = 0))))
            }
        }
        fun clip() = h.vm.project.value.audioTracks.first().clip!!
        assertEquals(32, clip().start)
        h.vm.setAudioSong(0, true)
        assertEquals("on the song, still bar 3", 32, clip().start)
        h.vm.setAudioScene(0, 0)
        assertEquals("back in its part, its bar is lost", 32, clip().start)
    }
}
