package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18-rythme-248: « Une couche écoutée seule dont je change le son : toutes les couches se réentendent. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesPistesLayerTest : RepRestesPistesBase() {
    private fun layered() = Project(drums = DrumPattern().toggle(0, 0)).addTrack("Basse")!!
        .addLayer(1, LayerSound.synth(SynthPatch()), LayerRole.AIR)!!
        .addLayer(1, LayerSound.synth(SynthPatch()), LayerRole.SUB)!!

    @Test
    fun aLayerWhoseSoundChangedLetsGoOfTheListening() {
        val vm = open(layered())
        vm.soloLayer(1, 0)
        assertEquals(Layers.only(0), vm.listeningForTest(1))
        vm.editLayer(1, 0) { it.copy(sound = LayerSound.synth(SynthPatch().with(1, 0.11f)), label = "Autre") }
        assertEquals(NativeEngine.LISTEN_ALL, vm.listeningForTest(1))
    }

    @Test
    fun control_aLayerRemovedLetsGoOfTheListening() {
        val vm = open(layered())
        vm.soloLayer(1, 0)
        vm.removeLayer(1, 1)
        assertEquals(NativeEngine.LISTEN_ALL, vm.listeningForTest(1))
    }

    /** Its level is not its sound: the layer stays alone while it is set. */
    @Test
    fun control_aLayerTurnedDownStaysAlone() {
        val vm = open(layered())
        vm.soloLayer(1, 0)
        vm.editLayer(1, 0) { it.copy(gainDb = -4f) }
        assertEquals(Layers.only(0), vm.listeningForTest(1))
    }
}
