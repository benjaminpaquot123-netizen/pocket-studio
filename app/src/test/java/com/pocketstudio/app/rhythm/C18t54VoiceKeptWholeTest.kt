package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.sceneSteps
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** V1-028: « + A » makes the song longer; the voice recorded over the part is still heard whole. */
@RunWith(RobolectricTestRunner::class)
class C18t54VoiceKeptWholeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    /** A one-bar part alone (no song), with a voice of [seconds] sung over it. */
    private fun sung(seconds: Double, scene: Int? = 0): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = screens.open { RhythmViewModel(app) }
        vm.toggleHit(0, 0)
        vm.selectScene(1)
        vm.toggleHit(0, 4)
        vm.selectScene(0)
        val clip = AudioClip("voice.wav", "Prise 12:00", seconds = seconds, take = 1, once = true, scene = scene)
        vm.session.edit { it.copy(audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))) }
        assertTrue("no song yet", vm.project.value.song.isEmpty())
        return vm
    }

    /** The longest stay on [scene] in the song, in steps, against what the voice lasts. */
    private fun wholeIn(vm: RhythmViewModel, scene: Int): Boolean {
        val p = vm.project.value
        val need = p.audioTracks[0].clip!!.steps(p.tempoBpm)
        return p.song.any { it.scene == scene && p.sceneSteps(it.scene) * it.repeats >= need - 0.01 }
    }

    @Test
    fun addingThePartKeepsTheVoiceWhole() {
        val vm = sung(seconds = 9.0)
        vm.addSongPart(0)
        assertTrue("the voice is cut: ${vm.project.value.song}", wholeIn(vm, 0))
        vm.undo()
        assertTrue("one undo step", vm.project.value.song.isEmpty())
    }

    @Test
    fun addingAnotherPartKeepsTheVoiceOfTheFirstOne() {
        val vm = sung(seconds = 9.0)
        vm.addSongPart(1)
        assertTrue("the voice is no longer heard: ${vm.project.value.song}", wholeIn(vm, 0))
        assertEquals("the part asked for is last", 1, vm.project.value.song.last().scene)
    }

    @Test
    fun theVoiceAlreadyWholeAddsOnePassOnly() {
        val vm = sung(seconds = 9.0)
        vm.addSongPart(0)
        val first = vm.project.value.song
        vm.addSongPart(0)
        assertEquals(first + SongPart(0), vm.project.value.song)
    }

    @Test
    fun controlWithoutAVoiceAPartIsAddedOnce() {
        val vm = sung(seconds = 1.0)
        vm.session.edit { it.copy(audioTracks = emptyList()) }
        vm.addSongPart(1)
        assertEquals(listOf(SongPart(1)), vm.project.value.song)
    }

    /** « Insérer une partie après »: the same part put between two others, its voice whole there too. */
    @Test
    fun thePartInsertedInTheMiddleKeepsTheVoiceWhole() {
        val vm = sung(seconds = 9.0)
        vm.session.edit { it.copy(song = listOf(SongPart(1), SongPart(1))) }
        vm.insertSongPart(1, 0)
        assertTrue("the voice is cut: ${vm.project.value.song}", wholeIn(vm, 0))
        assertEquals("the part after stays last", 1, vm.project.value.song.last().scene)
        vm.undo()
        assertEquals("one undo step", listOf(SongPart(1), SongPart(1)), vm.project.value.song)
    }

    /** A take laid on the whole song goes to any bar of it, past the eighth too (C18-morceau-20 greys a part's bars only). */
    @Test
    fun aTakeOnTheWholeSongStillGoesPastBarEight() {
        val vm = sung(seconds = 2.0)
        vm.session.edit { p ->
            p.copy(song = listOf(SongPart(0, repeats = 16)), audioTracks = p.audioTracks.map { t -> t.copy(clip = t.clip!!.copy(song = true, scene = null)) })
        }
        vm.setAudioStart(0, 12)
        assertEquals(11 * vm.project.value.stepsPerBar, vm.project.value.audioTracks[0].clip!!.start)
    }
}
