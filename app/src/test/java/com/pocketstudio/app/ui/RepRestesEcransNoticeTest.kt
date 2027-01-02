package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-RESTES-ECRANS, 3: « Même avec ce message, j'atteins « Enregistrer ». » The interface at 130 %, « Le moteur audio
 * n'a pas démarré… » open: in very big letters the tracks had no room at all under the bars and the message.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepRestesEcransNoticeTest {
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

    private fun box(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun voicePage(simple: Boolean, font: Float, lang: Lang, ui: Float) {
        RuntimeEnvironment.setFontScale(font)
        h.start(simple = simple, scale = ui, lang = lang)
        if (simple) tap("tab_simple_Rythme")
        tap("top_record")
        tap("record_choice_mic")
        tap("record_place_go")
        assertNotNull("the message shows", h.vm.notice.value)
        // The same words, marked: the touch says them again.
        h.vm._notice.value = h.vm.notice.value + " "
        compose.waitForIdle()
    }

    private fun recordIsReached(simple: Boolean, font: Float, lang: Lang, ui: Float = 1.3f) {
        voicePage(simple, font, lang, ui)
        compose.onNodeWithTag("notice").assertIsDisplayed()
        compose.onNodeWithTag("audio_record_0").performScrollTo().assertIsDisplayed()
        // At 200 % the bars alone leave less than the whole button: a thumb's height of it at least.
        val real = compose.onNodeWithTag("audio_record_0").fetchSemanticsNode().size.height
        val least = minOf(real.toFloat(), 48f * compose.density.density)
        val seen = box("audio_record_0").height
        assertTrue("« Enregistrer » shows $seen px of $real, $least at least", seen >= least - 1f)
        val said = h.vm.notice.value
        compose.onNodeWithTag("audio_record_0").performClick()
        compose.waitForIdle()
        assertTrue("the touch reached « Enregistrer »", h.vm.notice.value != null && h.vm.notice.value != said)
        messageIsReadAndClosed()
    }

    /** The message keeps a whole line of its words at least (the rest slides), and « Compris » is whole and closes it. */
    private fun messageIsReadAndClosed() {
        compose.onNodeWithTag("notice").assertIsDisplayed()
        val close = compose.onNodeWithTag("notice_close").fetchSemanticsNode()
        assertEquals("« Compris » is whole", close.size.height.toFloat(), close.boundsInRoot.height, 1f)
        tap("notice_close")
        assertNull("« Compris » closes the message", h.vm.notice.value)
    }

    @Test fun simpleAt200InFrench() = recordIsReached(true, 2f, Lang.FR)
    @Test fun simpleAt200InGerman() = recordIsReached(true, 2f, Lang.DE)
    @Test fun simpleAt200InDutch() = recordIsReached(true, 2f, Lang.NL)

    @Test fun fullAt130InFrench() = recordIsReached(false, 1.3f, Lang.FR)
    @Test fun fullAt150InFrench() = recordIsReached(false, 1.5f, Lang.FR)
    @Test fun fullAt150InGerman() = recordIsReached(false, 1.5f, Lang.DE)
    @Test fun fullAt150InDutch() = recordIsReached(false, 1.5f, Lang.NL)
    @Test fun fullAt200InFrench() = recordIsReached(false, 2f, Lang.FR)
    @Test fun fullAt200InGerman() = recordIsReached(false, 2f, Lang.DE)
    @Test fun fullAt200InDutch() = recordIsReached(false, 2f, Lang.NL)

    /** The phone's biggest letters, the interface's size untouched. */
    @Test fun simpleAt200WithTheUsualInterface() = recordIsReached(true, 2f, Lang.FR, 1f)
    @Test fun fullAt200WithTheUsualInterface() = recordIsReached(false, 2f, Lang.FR, 1f)

    /** At the usual size nothing changes: the card stays at the thumb, under the page, which gives it its room. */
    @Test fun atTheUsualSizeInSimpleTheCardStaysAtTheThumb() = cardStaysAtTheThumb(simple = true)

    @Test fun atTheUsualSizeInFullTheCardStaysAtTheThumb() = cardStaysAtTheThumb(simple = false)

    private fun cardStaysAtTheThumb(simple: Boolean) {
        voicePage(simple, 1f, Lang.FR, 1f)
        val card = box("notice")
        assertTrue("the card lies in the lower half, over the thumb's bar", card.top > box("space_bar").bottom / 2 && card.bottom <= box("thumb_bar").top + 1f)
        assertTrue("the play strip is free", card.top > box("play_strip").bottom)
        compose.onNodeWithTag("audio_record_0").performScrollTo().assertIsDisplayed()
        messageIsReadAndClosed()
    }
}
