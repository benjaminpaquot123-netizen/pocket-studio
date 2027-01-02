package com.pocketstudio.app.record

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Lot P-26, the line « Tu as 4 mesures pour jouer… » over a take.
 * R-35-bandeau: « En grand texte, pendant ma première prise, je vois toujours la barre et le bouton « Arrêter ». »
 * V2-357: « Pendant ma prise, le bandeau ne cache aucun bouton de piste, ou s'en va seul. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class P26TakeLineTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun takeAt(text: Float) {
        RuntimeEnvironment.setFontScale(text)
        h.start(simple = true)
        tap("tab_simple_Clavier")
        h.vm.playingForTest = true
        tap("record_start")
        compose.onNodeWithTag("take_loop_grown").assertExists()
    }

    private fun theTakesBarShows(text: Float) {
        takeAt(text)
        val line = compose.onNodeWithTag("take_loop_grown").getBoundsInRoot()
        val stop = compose.onNodeWithTag("record_stop", useUnmergedTree = true).getBoundsInRoot()
        assertTrue("text × $text: the line ($line) lies over « Arrêter » ($stop)", line.bottom <= stop.top)
    }

    @Test
    fun theTakesBarShowsUnderTheLineAtTwoHundredPercent() = theTakesBarShows(2f)

    @Test
    fun theTakesBarShowsUnderTheLineAtOneHundredAndThirtyPercent() = theTakesBarShows(1.3f)

    @Test
    fun theLineGoesByItselfDuringTheTake() {
        takeAt(1f)
        compose.mainClock.advanceTimeBy(15_000)
        compose.waitForIdle()
        assertTrue("the take goes on", h.vm.recording.value)
        compose.onNodeWithTag("take_loop_grown").assertDoesNotExist()
    }

    /** The big view over it during the take: its time starts once it shows again. */
    @Test
    fun theLineHiddenUnderTheBigViewKeepsItsTime() {
        h.start(simple = false)
        tap("tab_Sons")
        tap("track_${h.trackId("Lead")}")
        h.vm.playingForTest = true
        // The song's lead is four bars long already: grown as a one-bar loop is.
        compose.runOnIdle { h.vm.recordTake(TakeSource.KEYS); h.vm._takeLoopGrown.value = true }
        compose.waitForIdle()
        assertTrue("a take is on", h.vm.recording.value)
        compose.onNodeWithTag("take_loop_grown").assertExists()
        tap("tab_Structure")
        tap("timeline_expand")
        compose.onNodeWithTag("take_loop_grown").assertDoesNotExist()
        compose.mainClock.advanceTimeBy(15_000)
        compose.waitForIdle()
        tap("timeline_back")
        compose.onNodeWithTag("take_loop_grown").assertExists()
        compose.mainClock.advanceTimeBy(15_000)
        compose.waitForIdle()
        compose.onNodeWithTag("take_loop_grown").assertDoesNotExist()
    }

    /** « Mes projets » covers the line too: its time waits. */
    @Test
    fun theLineHiddenUnderMyProjectsKeepsItsTime() {
        h.start(simple = false)
        tap("tab_Sons")
        tap("track_${h.trackId("Lead")}")
        h.vm.playingForTest = true
        compose.runOnIdle { h.vm.recordTake(TakeSource.KEYS); h.vm._takeLoopGrown.value = true }
        compose.waitForIdle()
        tap("top_projects")
        compose.onNodeWithTag("project_new").assertExists()
        assertTrue("the take goes on under the page", h.vm.recording.value)
        compose.mainClock.advanceTimeBy(15_000)
        compose.waitForIdle()
        assertTrue("the line went unread", h.vm.takeLoopGrown.value)
    }
}
