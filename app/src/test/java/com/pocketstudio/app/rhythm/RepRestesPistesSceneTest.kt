package com.pocketstudio.app.rhythm

import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** AIL-13: « Dupliquer une brique garde la voix enregistrée dedans. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesPistesSceneTest : RepRestesPistesBase() {
    private fun brick(tracks: Int = 1) = Project(drums = DrumPattern().toggle(0, 0),
        audioTracks = List(tracks) { AudioTrack(it, "Voix ${it + 1}", clip = AudioClip("v$it.wav", "Prise 1", seconds = 2.0, scene = if (it == 0) 0 else 5)) })

    private fun voicesOf(vm: RhythmViewModel, scene: Int) = vm.project.value.audioTracks.count { it.clip?.belongsTo(scene) == true }

    @Test
    fun aBrickDuplicatedKeepsItsVoice() {
        val vm = open(brick())
        vm.duplicateScene()
        pass()
        assertEquals(1, vm.project.value.scene)
        assertEquals("the copy has the voice", 1, voicesOf(vm, 1))
        assertEquals("the brick keeps its own", 1, voicesOf(vm, 0))
        vm.undo()
        pass()
        assertEquals("one « Annuler » takes it all back", 1, vm.project.value.audioTracks.size)
        end(vm)
    }

    @Test
    fun aBrickDuplicatedWhilePlayingKeepsItsVoiceToo() {
        val vm = open(brick())
        vm.toggleTransport()
        pass()
        vm.duplicateScene()
        pass()
        assertEquals(1, voicesOf(vm, 1))
        end(vm)
    }

    /** No track left: the copy is made without the voice, and the app says so. */
    @Test
    fun aVoiceThatFindsNoTrackIsSaid() {
        val vm = open(brick(AudioTrack.MAX))
        vm.duplicateScene()
        pass()
        assertEquals(0, voicesOf(vm, 1))
        assertEquals(tr("La copie n'a pas l'enregistrement : les huit pistes audio sont déjà occupées."), vm.notice.value)
        end(vm)
    }

    @Test
    fun control_aBrickDuplicatedKeepsItsBeat() {
        val vm = open(brick())
        vm.duplicateScene()
        pass()
        assertTrue(vm.project.value.allScenes[1].drums.lanes[0].hits.containsKey(0))
        end(vm)
    }
}
