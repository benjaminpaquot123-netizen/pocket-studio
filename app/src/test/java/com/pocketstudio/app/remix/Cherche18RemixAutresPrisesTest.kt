package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red tests, nothing repaired): the other takes of a voice track when the song or its metre changes. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixAutresPrisesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** One brick of one bar, played twice. */
    private fun song(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        repeat(2) { vm.addSongPart(0) }
        return vm
    }

    private fun RhythmViewModel.put(track: AudioTrack) = session.edit { it.copy(audioTracks = listOf(track)) }

    private fun takeAt(file: String, start: Int) = AudioClip(file, file, seconds = 1.0, start = start, song = true, bpm = 120.0)

    @Test
    fun theOtherTakesFollowThePartsPutBefore() {
        val vm = song()
        vm.put(AudioTrack(0, "Voix", clip = takeAt("new.wav", 16), previous = takeAt("old.wav", 16)))
        vm.insertSongPart(1, 0)
        assertEquals("the take heard follows its part", 32, vm.project.value.audioTracks[0].clip!!.start)
        vm.chooseTake(0, 0)
        assertEquals("old.wav", vm.project.value.audioTracks[0].clip!!.file)
        assertEquals("the other take is still where the song was", 32, vm.project.value.audioTracks[0].clip!!.start)
    }

    @Test
    fun theOtherTakesFollowTheMetre() {
        val vm = song()
        vm.put(AudioTrack(0, "Voix", clip = takeAt("new.wav", 16), previous = takeAt("old.wav", 16)))
        vm.setBeatsPerBar(3)
        assertEquals(12, vm.project.value.audioTracks[0].clip!!.start)
        vm.chooseTake(0, 0)
        assertEquals("the other take starts in the middle of a bar", 12, vm.project.value.audioTracks[0].clip!!.start)
    }

    /** Control: nothing moved, both takes start at the same place. */
    @Test
    fun theOtherTakeStartsWhereTheFirstDid() {
        val vm = song()
        vm.put(AudioTrack(0, "Voix", clip = takeAt("new.wav", 16), previous = takeAt("old.wav", 16)))
        vm.chooseTake(0, 0)
        assertEquals(16, vm.project.value.audioTracks[0].clip!!.start)
    }
}
