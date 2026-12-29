package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.audioPlays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-41, AIL-13: a part added as a copy of the brick shown keeps the voice recorded in it. */
@RunWith(RobolectricTestRunner::class)
class C18t41PartCopyTest {
    @Test
    fun aPartAddedAsACopyKeepsTheVoiceOnce() {
        val app: Application = ApplicationProvider.getApplicationContext()
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.session.edit { it.copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Prise 1", seconds = 2.0, scene = 0)))) }
        vm.newSongPart(copy = true)
        val p = vm.project.value
        assertEquals("the brick and its copy", 2, p.song.size)
        p.song.forEach { part -> assertEquals("part on ${part.scene}", 1, p.audioTracks.count { it.clip != null && p.audioPlays(it.id, part) }) }
        assertTrue(p.song[0].scene != p.song[1].scene)
        vm.undo()
        assertEquals("one ↶ takes the copied voice back too", 1, vm.project.value.audioTracks.size)
    }
}
