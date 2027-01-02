package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** C18-rythme-420, the rest: « Après avoir fermé et rouvert le projet, enlever la courbe enlève aussi le filtre qu'elle avait posé. » */
@RunWith(RobolectricTestRunner::class)
class RepRestesMixSweepTest : RepRestesPistesBase() {
    private fun RhythmViewModel.effects() = project.value.mixer.channels[0].inserts.map { it.effect }

    /** The project saved, closed and opened again. */
    private fun reopened(vm: RhythmViewModel): RhythmViewModel = open(vm.project.value.also { end(vm) })

    private fun swept(): Pair<RhythmViewModel, Int> {
        val vm = open(Project())
        vm.addFilterAutomation(0)
        val slot = vm.effects().indexOf(EffectType.FILTER)
        assertTrue("no filter put", slot >= 0)
        return vm to slot
    }

    @Test
    fun afterReopeningTheCurveStillTakesItsFilterAway() {
        val vm = reopened(swept().first)
        vm.removeAutomation(0)
        assertTrue("the sweep's filter stays, the track muffled", EffectType.FILTER !in vm.effects())
        vm.undo()
        assertTrue("one Annuler brings both back", EffectType.FILTER in vm.effects() && vm.project.value.automation.size == 1)
        vm.removeAutomation(0)
        assertTrue(EffectType.FILTER !in vm.effects())
    }

    /** Its place in the chain changed, it is still the sweep's. */
    @Test
    fun movedInTheChainItStillGoesWithItsCurve() {
        val (vm, slot) = swept()
        vm.moveInsert(0, slot, slot + 1)
        vm.removeAutomation(0)
        assertTrue("the filter stays", EffectType.FILTER !in vm.effects())
    }

    @Test
    fun control_aFilterTurnedByHandStays() {
        val (vm, slot) = swept()
        vm.setInsertParam(0, slot, 1, 0.9f)
        val again = reopened(vm)
        again.removeAutomation(0)
        assertEquals(EffectType.FILTER, again.effects()[slot])
    }

    /** Turned, then turned back to where it was: a hand has been there all the same. */
    @Test
    fun control_aFilterTurnedAndTurnedBackStays() {
        val (vm, slot) = swept()
        vm.setInsertParam(0, slot, 1, 0.9f)
        vm.setInsertParam(0, slot, 1, EffectType.FILTER.defaults[1])
        val again = reopened(vm)
        again.removeAutomation(0)
        assertEquals(EffectType.FILTER, again.effects()[slot])
    }

    @Test
    fun control_aFilterKeptToSomePartsByHandStays() {
        val (vm, slot) = swept()
        vm.setInsertScenes(0, slot, setOf(0))
        val again = reopened(vm)
        again.removeAutomation(0)
        assertEquals(EffectType.FILTER, again.effects()[slot])
    }

    @Test
    fun control_aFilterPutByHandStaysAfterReopening() {
        val vm = open(Project())
        vm.setInsertType(0, 0, EffectType.FILTER)
        vm.addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0))
        val again = reopened(vm)
        again.removeAutomation(0)
        assertEquals(EffectType.FILTER, again.effects()[0])
    }

    /** Another curve still moves it: it stays until that one goes too. */
    @Test
    fun anotherCurveOnItKeepsItUntilTheLastOne() {
        val (vm, slot) = swept()
        vm.addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, 0, slot, 1))
        val again = reopened(vm)
        again.removeAutomation(0)
        assertEquals(EffectType.FILTER, again.effects()[slot])
        again.removeAutomation(0)
        assertTrue("the filter stays with no curve", EffectType.FILTER !in again.effects())
    }

    @Test
    fun control_aProjectOfBeforeKeepsItsFilter() {
        val p = Project().let { p -> p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == 0) c.copy(inserts = listOf(Insert.of(EffectType.FILTER)) + c.inserts.drop(1)) else c })) }
        val vm = open(p)
        vm.addAutomation(AutoTarget(AutoTarget.INSERT_PARAM, 0, 0, 0))
        vm.removeAutomation(0)
        assertEquals(EffectType.FILTER, vm.effects()[0])
    }
}
