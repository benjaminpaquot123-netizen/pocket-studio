package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.allScenes
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-47B (C18-morceau-11, 12, 15): the curves' buttons as the card calls them, on the app's own project. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t47bCurvesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val volume = AutoTarget(AutoTarget.VOLUME, 5)

    @After
    fun end() = h.finish()

    private fun lane() = h.vm.project.value.automation[0]

    /** « Par partie » drawn on two parts, « Boucle » touched to compare, « Par partie » again: both drawings are still there. */
    @Test
    fun comparingWithTheLoopKeepsEachPartsDrawing() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p ->
                p.copy(automation = listOf(AutomationLane(volume, mode = AutomationLane.PER_SCENE).withPoint(0, 0.2f, 0).withPoint(4, 0.8f, 1))).sanitized()
            }
        }
        val drawn = lane().sceneValues
        h.vm.setAutomationMode(0, AutomationLane.LOOP)
        h.vm.setAutomationMode(0, AutomationLane.PER_SCENE)
        assertEquals("part 1", drawn[0], lane().sceneValues[0])
        assertEquals("part 2", drawn[1], lane().sceneValues[1])
    }

    /** « Vider » on a song curve empties it; it stays a curve along the song, a point per beat, as the user set it. */
    @Test
    fun emptyingASongCurveKeepsItAlongTheSong() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p ->
                p.copy(automation = listOf(AutomationLane(volume, mode = AutomationLane.SONG, songPerBeat = true).withSongPoint(0, 0.2f).withSongPoint(3, 0.9f))).sanitized()
            }
        }
        h.vm.clearAutomation(0)
        assertTrue("emptied", lane().songValues.all { it == null })
        assertEquals("« Tout le morceau » became « Boucle »", AutomationLane.SONG, lane().mode)
        assertTrue("a point per beat became a point per bar", lane().songPerBeat)
    }

    /** « Vider » said of the part's curve on screen: the other parts' drawings stay. */
    @Test
    fun emptyingAPartsCurveKeepsTheOtherParts() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p ->
                p.copy(automation = listOf(AutomationLane(volume, mode = AutomationLane.PER_SCENE).withPoint(0, 0.2f, 0).withPoint(4, 0.8f, 1))).sanitized()
            }
        }
        val other = lane().sceneValues[if (h.vm.project.value.scene == 1) 0 else 1]
        h.vm.clearAutomation(0)
        assertEquals(other, lane().sceneValues[if (h.vm.project.value.scene == 1) 0 else 1])
    }

    /** « Filtre (balayage) » is one gesture: one « Annuler » takes back the filter and its curve. */
    @Test
    fun oneUndoTakesBackAFilterSweep() {
        h.start(simple = false)
        val ch = 5
        val before = h.vm.project.value
        h.vm.addFilterAutomation(ch)
        val after = h.vm.project.value
        assertTrue("the filter and its curve are there", after.automation.size == before.automation.size + 1 && after.mixer.channels[ch].inserts.any { it.effect == EffectType.FILTER })
        h.vm.session.undo()
        assertEquals("the curve is gone", before.automation, h.vm.project.value.automation)
        assertEquals("the filter stayed on the track", before.mixer.channels[ch].inserts, h.vm.project.value.mixer.channels[ch].inserts)
    }

    /** Control: the first time « Par partie » is touched, every part starts from the loop's drawing. */
    @Test
    fun controlGoingPerPartTheFirstTimeStartsFromTheLoop() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p -> p.copy(automation = listOf(AutomationLane(volume).withPoint(2, 0.4f, 0))).sanitized() }
        }
        val loop = lane().values
        h.vm.setAutomationMode(0, AutomationLane.PER_SCENE)
        assertEquals(h.vm.project.value.allScenes.indices.associateWith { loop }, lane().sceneValues)
    }

    /** « Vider » on the loop empties the loop's drawing alone, and one « Annuler » gives it back. */
    @Test
    fun emptyingTheLoopKeepsThePartsAndOneUndoGivesItBack() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p ->
                p.copy(automation = listOf(AutomationLane(volume, mode = AutomationLane.PER_SCENE).withPoint(0, 0.2f, 0).copy(mode = AutomationLane.LOOP).withPoint(3, 0.6f, 0))).sanitized()
            }
        }
        val before = lane()
        h.vm.clearAutomation(0)
        assertTrue("emptied", lane().values.all { it == null })
        assertEquals("the parts' drawings", before.sceneValues, lane().sceneValues)
        h.vm.undo()
        assertEquals(before, lane())
    }
}
