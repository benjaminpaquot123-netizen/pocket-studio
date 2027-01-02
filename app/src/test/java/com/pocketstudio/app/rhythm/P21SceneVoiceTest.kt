package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** S-41-1: « Je duplique une brique qui a une voix : la copie a la voix aussi. » */
@RunWith(RobolectricTestRunner::class)
class P21SceneVoiceTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun theCopyOfAPartHasItsVoiceToo() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val drums = DrumPattern().toggle(0, 0)
        val voice = AudioTrack(0, "Voix", clip = AudioClip("voix.wav", "Voix", seconds = 2.0, scene = 0))
        vm.session.edit { Project(scenes = listOf(Scene("A", drums)), scene = 0, drums = drums, song = listOf(SongPart(0)), audioTracks = listOf(voice)).sanitized() }
        vm.duplicateScene()
        val p = vm.project.value
        assertEquals("two parts", 2, p.allScenes.size)
        val said = p.audioTracks.mapNotNull { it.clip }.map { it.scene to it.file }
        assertEquals("each part has the voice once", listOf(0 to "voix.wav", 1 to "voix.wav"), said)
    }
}
