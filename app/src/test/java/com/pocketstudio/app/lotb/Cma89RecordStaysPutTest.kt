package com.pocketstudio.app.lotb

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot B, CMA-89: « Quand je touche le bouton d'enregistrement, l'enregistrement démarre (la page ne bouge pas sous
 * mon doigt). » A seat touched « Enregistrer » on Audio 1 just after starting the music and got the track's effects:
 * the page had moved under the finger. The record button stays where it was while the music starts and plays.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cma89RecordStaysPutTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        runCatching { compose.onNodeWithTag(tag).performScrollTo() }
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun recordTop(): Float = compose.onNodeWithTag("audio_record_0").fetchSemanticsNode().boundsInRoot.top

    @Test
    fun recordStaysUnderTheFingerAsTheMusicStarts() {
        h.start(simple = true)
        tap("tab_simple_Rythme")
        tap("top_record")
        tap("record_choice_mic")
        // V1-079: « Je touche Micro : je choisis d'abord l'endroit du morceau, puis je lance l'enregistrement. »
        tap("record_place_go")
        assertTrue(compose.onAllNodes(androidx.compose.ui.test.hasTestTag("audio_record_0")).fetchSemanticsNodes().isNotEmpty())
        val before = recordTop()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("top_play").performClick()
        val seen = mutableListOf<Float>()
        repeat(40) {
            compose.mainClock.advanceTimeBy(100)
            seen += recordTop()
        }
        compose.mainClock.autoAdvance = true
        assertEquals("« Enregistrer » moved as the music started: $seen", listOf(before), seen.distinct())
        assertTrue("the music plays", h.vm.transport.value.playing)
        h.vm.togglePlay()
    }
}
