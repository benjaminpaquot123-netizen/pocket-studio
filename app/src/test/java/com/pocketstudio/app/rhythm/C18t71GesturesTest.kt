package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.sceneSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot C18T-71, from the screens' own calls: a time signature tried and undone, the pads' buttons, a new part, « Drop 808 ». */
@RunWith(RobolectricTestRunner::class)
class C18t71GesturesTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @Before
    fun start() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
    }

    private fun drums() = vm.project.value.drums
    private fun kick() = drums().lanes[0].hits

    @Test
    fun aTimeSignatureTriedAndUndoneGivesTheBeatBack() {
        val beat = (0 until 16 step 4).fold(DrumPattern(steps = 16)) { d, step -> d.toggle(0, step) }
        vm.session.edit { Project(drums = beat).sanitized() }
        val before = drums()
        vm.setBeatsPerBar(5)
        assertNotEquals("control: tried", before.steps, drums().steps)
        vm.setBeatsPerBar(3)
        vm.setBeatsPerBar(4)
        assertEquals(before, drums())
    }

    @Test
    fun thePadShiftedTurnsInItsOwnLoopAndKeepsItsTriplet() {
        val loop = DrumPattern(steps = 32).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(length = 8, hits = mapOf(7 to Hit(1f))) else l }) }
        vm.session.edit { Project(drums = loop).sanitized() }
        vm.selectPad(0)
        vm.rotatePad(1)
        assertEquals(setOf(0), kick().keys)
        val triplet = Hit(1f, repeats = 3, span = 2)
        vm.session.edit { Project(drums = DrumPattern(steps = 16).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(14 to triplet)) else l }) }).sanitized() }
        vm.rotatePad(1)
        assertEquals(mapOf(0 to triplet), kick())
    }

    @Test
    fun aBurstPlaysTheHitHeld() {
        val held = Hit(0.5f, pitch = 3)
        vm.session.edit { Project(drums = DrumPattern(steps = 16).let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = mapOf(0 to held)) else l }) }).sanitized() }
        vm.selectPad(0)
        vm.burstAt(0, 0)
        assertEquals(List(4) { 3 to 0.5f }, (0..3).map { kick().getValue(it).let { h -> h.pitch to h.velocity } })
    }

    @Test
    fun aNewPartIsOneBarInThreeFour() {
        vm.setBeatsPerBar(3)
        vm.selectScene(1)
        assertEquals(12, vm.project.value.sceneSteps(1))
    }

    @Test
    fun drop808IsReadInTheLanguageAndATypedNameIsNot() {
        val was = I18n.lang
        try {
            for (lang in Lang.entries) {
                I18n.lang = lang
                for (part in listOf("Drop", "Drop 2", "Crash")) assertEquals("$lang", Scene.shownLabel(part) + " 808", Scene.shownLabel("$part 808"))
                assertEquals("$lang", "Ma TR 808", Scene.shownLabel("Ma TR 808"))
            }
        } finally {
            I18n.lang = was
        }
    }
}
