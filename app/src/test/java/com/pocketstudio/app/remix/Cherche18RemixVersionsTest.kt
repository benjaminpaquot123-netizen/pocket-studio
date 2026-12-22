package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.sceneSteps
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.withVersionKept
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * CHERCHE-18, zone remix (red tests, nothing repaired): « Versions du morceau » › « Remettre » after
 * the project changed, and the other takes of a track when the song or its metre changes.
 */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixVersionsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Two bricks of one bar, played A then B. */
    private fun song(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.renameScene(0, "Couplet")
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.renameScene(1, "Refrain")
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        assertEquals(16, vm.project.value.songStepOf(1))
        return vm
    }

    private fun RhythmViewModel.keepVersion() = session.edit { it.withVersionKept(SongVersion.BEFORE_TAKE, 1L) }

    private fun RhythmViewModel.put(track: AudioTrack) = session.edit { it.copy(audioTracks = listOf(track)) }

    private fun RhythmViewModel.songPoints(target: AutoTarget) =
        project.value.automation.filter { it.target == target }.sumOf { l -> l.songValues.count { it != null } }

    private fun curve(target: AutoTarget) = AutomationLane(target, mode = AutomationLane.SONG, songValues = listOf(0.2f, 0.9f))

    // --- the metre ---

    @Test
    fun aVersionKeptIn44PutBackIn34HasBarsOfThreeBeats() {
        val vm = song()
        vm.keepVersion()
        vm.setBeatsPerBar(3)
        assertEquals("the song itself follows", 12, vm.project.value.songStepOf(1))
        vm.restoreSongVersion(0)
        assertEquals(3, vm.project.value.beatsPerBar)
        assertEquals("the second part starts at the second bar", 12, vm.project.value.songStepOf(1))
    }

    @Test
    fun theListOfVersionsKeepsItsCountOfBars() {
        val vm = song()
        vm.keepVersion()
        val before = vm.project.value.songVersions[0].bars(vm.project.value)
        vm.setBeatsPerBar(3)
        assertEquals(before, vm.project.value.songVersions[0].bars(vm.project.value))
    }

    // --- the bricks' order ---

    @Test
    fun aVersionPutBackLeavesTheVoiceOnItsBrick() {
        val vm = song()
        vm.put(AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Voix du refrain", seconds = 1.0, scene = 1)))
        vm.keepVersion()
        vm.moveScene(1, 0)
        fun brick() = vm.project.value.let { p -> p.allScenes[p.audioTracks[0].clip!!.scene!!].label }
        assertEquals("the voice follows its brick", "Refrain", brick())
        vm.restoreSongVersion(0)
        assertEquals("Refrain", brick())
    }

    // --- the curves ---

    @Test
    fun aVersionPutBackDoesNotDriveAnotherEffect() {
        val vm = song()
        vm.setInsertType(0, 0, EffectType.FILTER)
        val knob = AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0)
        vm.session.edit { it.copy(automation = listOf(curve(knob))) }
        vm.keepVersion()
        vm.setInsertType(0, 0, EffectType.CHORUS)
        assertEquals("changing the effect clears its curves", 0, vm.songPoints(knob))
        vm.restoreSongVersion(0)
        assertEquals("the filter's curve now drives the chorus", 0, vm.songPoints(knob))
    }

    @Test
    fun aVersionPutBackDoesNotDriveANewTrack() {
        val vm = song()
        vm.addTrack()
        val id = vm.project.value.tracks.single().id
        val volume = AutoTarget(AutoTarget.VOLUME, InstrumentTrack.mixerChannel(id))
        vm.session.edit { it.copy(automation = listOf(curve(volume))) }
        vm.keepVersion()
        vm.removeTrack(id)
        vm.addTrack()
        assertEquals(0, vm.songPoints(volume))
        vm.restoreSongVersion(0)
        assertEquals("the deleted track's curve now moves the new one", 0, vm.songPoints(volume))
    }

    /** Control: nothing changed since, the curve comes back where it was. */
    @Test
    fun aVersionPutBackWithNothingChangedKeepsItsCurve() {
        val vm = song()
        vm.setInsertType(0, 0, EffectType.FILTER)
        val knob = AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0)
        vm.session.edit { it.copy(automation = listOf(curve(knob))) }
        vm.keepVersion()
        vm.restoreSongVersion(0)
        assertEquals(2, vm.songPoints(knob))
        assertEquals(16, vm.project.value.sceneSteps(0))
    }

    // --- the other takes ---

    private fun takeAt(file: String, start: Int) = AudioClip(file, file, seconds = 1.0, start = start, song = true, bpm = 120.0)

    @Test
    fun theOtherTakesFollowThePartsPutBefore() {
        val vm = song()
        vm.put(AudioTrack(0, "Voix", clip = takeAt("new.wav", 16), previous = takeAt("old.wav", 16)))
        vm.insertSongPart(0, 0)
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
