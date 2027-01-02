package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.sceneTitle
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
 * Lot REP-PAGE-AUDIO: « Quand je choisis une autre partie pendant la lecture, « Enregistrer » reste sous mon doigt, et je
 * lis quand même que la partie arrive à la prochaine mesure. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepPageAudioWaitingTest {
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

    private fun recordTop() = compose.onNodeWithTag("audio_record_0").fetchSemanticsNode().boundsInRoot.top

    private fun playingOnTheAudioPage(font: Float, ui: Float = 1f) {
        RuntimeEnvironment.setFontScale(font)
        h.start(simple = true, scale = ui)
        tap("tab_simple_Rythme")
        tap("top_record")
        tap("record_choice_mic")
        tap("record_place_go")
        h.vm.dismissNotice()
        compose.waitForIdle()
        if (ui > 1f) compose.onNodeWithTag("audio_record_0").performScrollTo()
        val still = recordTop()
        tap("top_play")
        assertTrue("the music plays", h.vm.transport.value.playing)
        assertEquals("« Enregistrer » moved as the music started", still, recordTop())
    }

    /** What picking « B » does while « A » plays: it waits for the bar line (no engine here to stage it, so said as it says it). */
    private fun pickTheOtherPart() {
        assertEquals("A plays", 0, h.vm.project.value.scene)
        h.vm._sessionUi.value = h.vm._sessionUi.value.copy(pending = 1)
        compose.waitForIdle()
    }

    private fun theNoteIsRead() {
        val p = h.vm.project.value
        compose.onNodeWithTag("part_header_note").assertIsDisplayed()
            .assertTextContains(tr("%s arrive à la prochaine mesure…", p.sceneTitle(1)))
    }

    private fun recordStays(font: Float, ui: Float = 1f) {
        playingOnTheAudioPage(font, ui)
        compose.onNodeWithTag("audio_record_0").assertIsDisplayed()
        val before = recordTop()
        pickTheOtherPart()
        theNoteIsRead()
        compose.onNodeWithTag("audio_record_0").assertIsDisplayed()
        assertEquals("« Enregistrer » moved as another part was picked", before, recordTop())
        h.vm.togglePlay()
    }

    @Test fun recordStaysAsAPartWaitsAt100() = recordStays(1f)

    @Test fun recordStaysAsAPartWaitsAt130() = recordStays(1.3f)

    @Test fun recordStaysAsAPartWaitsAt150() = recordStays(1.5f)

    @Test fun recordStaysAsAPartWaitsAt200() = recordStays(2f)

    @Test fun recordStaysWithTheInterfaceAt130() = recordStays(1f, 1.3f)

    @Test fun recordStaysWithBothAt130() = recordStays(1.3f, 1.3f)

    @Test fun recordStaysWithASmallInterfaceAndTheTextAt150() = recordStays(1.5f, 0.85f)

    @Test fun recordStaysWithASmallInterfaceAndTheTextAt200() = recordStays(2f, 0.85f)

    /** The page scrolled down to the last button: the note is read there too, and the page does not move. */
    @Test
    fun theNoteIsReadWhereverThePageIsScrolled() {
        playingOnTheAudioPage(2f)
        compose.onNodeWithTag("audio_add").performScrollTo().assertIsDisplayed()
        val before = compose.onNodeWithTag("audio_add").fetchSemanticsNode().boundsInRoot.top
        pickTheOtherPart()
        theNoteIsRead()
        assertEquals("the page moved", before, compose.onNodeWithTag("audio_add").fetchSemanticsNode().boundsInRoot.top)
        h.vm.togglePlay()
    }
}
