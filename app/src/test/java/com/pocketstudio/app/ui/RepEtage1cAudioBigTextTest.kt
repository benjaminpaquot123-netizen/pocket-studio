package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-ETAGE-1C: the place kept under « Partie : A » on the Audio page (CMA-89) took the whole page at twice the
 * text: no track, no « Enregistrer », no « Enregistrer sur » card.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepEtage1cAudioBigTextTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun tap(tag: String) {
        runCatching { compose.onNodeWithTag(tag).performScrollTo() }
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun audioPage(scale: Float, withSong: Boolean) {
        RuntimeEnvironment.setFontScale(scale)
        if (withSong) h.start(simple = true) else h.start(simple = true) { }
        tap("tab_simple_Rythme")
        tap("top_record")
        tap("record_choice_mic")
    }

    private fun bounds(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    /** « À 200 %, sur la page Audio du Mode simple, je vois la carte « Enregistrer sur » et le nom de l'onglet. » */
    @Test
    fun atTwiceTheTextTheTargetCardAndTheTabNameAreInSight() {
        audioPage(2f, withSong = false)
        compose.onNode(hasText(tr("Mon morceau"), substring = true) and hasAnyAncestor(hasTestTag("audio_target")), useUnmergedTree = true)
            .performScrollTo().assertIsDisplayed()
    }

    /** « « Enregistrer » reste sous mon doigt quand la musique part. » */
    private fun recordStays(scale: Float) {
        audioPage(scale, withSong = true)
        tap("record_place_go")
        compose.onNodeWithTag("audio_record_0").performScrollTo().assertIsDisplayed()
        val before = bounds("audio_record_0").top
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("top_play").performClick()
        val seen = mutableListOf<Float>()
        repeat(40) {
            compose.mainClock.advanceTimeBy(100)
            seen += bounds("audio_record_0").top
        }
        compose.mainClock.autoAdvance = true
        compose.onNodeWithTag("audio_record_0").assertIsDisplayed()
        assertTrue("the music plays", h.vm.transport.value.playing)
        assertEquals("« Enregistrer » moved as the music started: $seen", listOf(before), seen.distinct())
        h.vm.togglePlay()
    }

    @Test fun recordStaysPutAt100() = recordStays(1f)

    @Test fun recordStaysPutAt130() = recordStays(1.3f)

    @Test fun recordStaysPutAt150() = recordStays(1.5f)

    @Test fun recordStaysPutAt200() = recordStays(2f)
}
