package com.pocketstudio.app.rhythm

import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The curves' leftovers of C18T-86: the brick a track plays of its own, and « Filtre (balayage) » undone, then redone. */
@RunWith(RobolectricTestRunner::class)
class RepRestesPistesCurveTest : RepRestesPistesBase() {
    private val volume = AutoTarget(AutoTarget.VOLUME, 0)

    /** The drums' volume curve: 0.25 in A, 0.75 in B. The song plays A, its drums from [drums]. */
    private fun twoCurves(drums: Int): Project {
        val lane = AutomationLane(volume, List(AutomationLane.STEPS) { 0.25f }, mode = AutomationLane.PER_SCENE,
            sceneValues = mapOf(0 to List(AutomationLane.STEPS) { 0.25f }, 1 to List(AutomationLane.STEPS) { 0.75f }))
        val p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1)
        return p.copy(song = listOf(SongPart(0, 4, play = if (drums == 0) emptyMap() else mapOf(SongPart.DRUMS to drums)), SongPart(0)), automation = listOf(lane))
    }

    private fun pointsAfterAnEdit(drums: Int): List<Float> {
        val vm = open(twoCurves(drums))
        vm.playSongPart(0)
        pass(500)
        assertEquals("the song plays its first part", 0, vm.sessionUi.value.songIndex)
        sink.points.clear()
        vm.pushAutomation()
        pass()
        val sent = sink.points.toList()
        end(vm)
        return sent
    }

    /** « Les percussions jouent la brique B dans la partie A : leur courbe reste celle de B quand je touche à autre chose. » */
    @Test
    fun theCurveOfTheBrickTheTrackPlaysStays() {
        val sent = pointsAfterAnEdit(1)
        assertTrue("points sent", sent.isNotEmpty())
        assertEquals("the curve of A took over", setOf(0.75f), sent.toSet())
    }

    @Test
    fun control_aTrackPlayingItsPartHasTheCurveOfThePart() {
        assertEquals(setOf(0.25f), pointsAfterAnEdit(0).toSet())
    }

    private fun RhythmViewModel.effects() = project.value.mixer.channels[0].inserts.map { it.effect }

    /** « J'annule le balayage, je le refais, j'enlève sa courbe : le filtre part avec elle. » */
    @Test
    fun aSweepUndoneThenRedoneStillTakesItsFilterAway() {
        val vm = open(Project())
        val before = vm.effects()
        vm.addFilterAutomation(0)
        vm.undo()
        assertEquals(before, vm.effects())
        vm.redo()
        assertTrue(EffectType.FILTER in vm.effects())
        vm.removeAutomation(0)
        assertEquals("the sweep's filter stays, the track muffled", before, vm.effects())
    }

    /** The same, by « Annuler » after the curve was removed. */
    @Test
    fun aSweepRemovedThenBroughtBackStillTakesItsFilterAway() {
        val vm = open(Project())
        val before = vm.effects()
        vm.addFilterAutomation(0)
        vm.removeAutomation(0)
        vm.undo()
        assertTrue(EffectType.FILTER in vm.effects())
        vm.removeAutomation(0)
        assertEquals("the sweep's filter stays, the track muffled", before, vm.effects())
    }

    @Test
    fun control_aFilterPutByHandAfterTheSweepWasUndoneStays() {
        val vm = open(Project())
        vm.addFilterAutomation(0)
        val slot = vm.effects().indexOf(EffectType.FILTER)
        vm.undo()
        vm.setInsertType(0, slot, EffectType.FILTER)
        vm.addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, 0, slot, 0))
        vm.removeAutomation(0)
        assertEquals(EffectType.FILTER, vm.effects()[slot])
    }
}
