package com.pocketstudio.app.rhythm

import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.shadows.ShadowSystemClock
import java.time.Duration


/**
 * Lot P-55: a change made right at a change of part.
 * S-78-3: « Je change la mesure, ou je pose un point de courbe, au moment exact d'un changement de partie : l'écran et le son restent sur la même partie. »
 */
@RunWith(RobolectricTestRunner::class)
class P55BasculeTest : P55Song() {
    /** ▶, then the bar line of the second part passes before the screens looked again. */
    private fun atTheChange(): RhythmViewModel {
        val vm = open(2, listOf(SongPart(0), SongPart(1)))
        vm.session.edit { it.copy(automation = listOf(AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE))) }
        vm.toggleSong()
        idle(1_900)
        assertEquals("the first part is on", 0, vm.sessionUi.value.songIndex)
        ShadowSystemClock.advanceBy(Duration.ofMillis(130))
        assertEquals("the engine plays the second one", 1, engine.swapsDone)
        return vm
    }

    @Test
    fun theMetreChangedAtAChangeOfPartKeepsTheScreenOnThePartHeard() {
        val vm = atTheChange()
        vm.setBeatsPerBar(3)
        // (An edit of what the part plays keeps the song on it, « ⟳ Partie »: no place in the song to look at then.)
        assertEquals("the part heard", 1, vm.heardScene)
        assertEquals("the part shown", 1, vm.project.value.scene)
    }

    @Test
    fun aCurvePointPutAtAChangeOfPartStaysInItsPart() {
        val vm = atTheChange()
        engine.heardNow.clear()
        vm.setAutomationPoint(0, 4, 0.5f)
        assertEquals("the part heard", 1, vm.sessionUi.value.songIndex)
        assertEquals("the part shown", 1, vm.project.value.scene)
        val lane = vm.project.value.automation[0]
        assertEquals("the point is in the part it was put in", 0.5f, lane.sceneValues[0]?.getOrNull(4))
        assertEquals("not in the one heard", null, lane.sceneValues[1]?.getOrNull(4))
        val sent = engine.heardNow.filter { it[0] == CMD_AUTOMATION_POINT && it[2] == 4 && it[3].toFloat() >= 0f }
        assertTrue("the part heard has no such point: $sent", sent.isEmpty())
    }
}
