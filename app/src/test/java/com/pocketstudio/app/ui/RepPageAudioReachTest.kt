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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-PAGE-AUDIO: the tracks of « Ma voix » had no room at all in very big letters (a list 0 dp high). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepPageAudioReachTest {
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

    private fun shownPx(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.height

    /** The page « Ma voix » with its first track, and the message « Le moteur audio n'a pas démarré… » over it. */
    private fun voicePage(ui: Float, font: Float, lang: Lang) {
        RuntimeEnvironment.setFontScale(font)
        h.start(simple = true, scale = ui, lang = lang)
        tap("tab_simple_Rythme")
        tap("top_record")
        tap("record_choice_mic")
        tap("record_place_go")
        assertNotNull("the message shows", h.vm.notice.value)
    }

    /** The whole button in sight, and a touch on it is the recording asked for (no engine here: its message comes). */
    private fun recordIsReachedAndTaken() {
        compose.onNodeWithTag("audio_record_0").performScrollTo().assertIsDisplayed()
        val real = compose.onNodeWithTag("audio_record_0").fetchSemanticsNode().size.height
        assertEquals("« Enregistrer » is whole in sight", real.toFloat(), shownPx("audio_record_0"), 1f)
        val said = h.vm.notice.value
        compose.onNodeWithTag("audio_record_0").performClick()
        compose.waitForIdle()
        assertTrue("the touch reached « Enregistrer »", h.vm.notice.value != null && h.vm.notice.value != said)
    }

    /**
     * « Avec l'interface à 130 % et les lettres à 150 ou 200 %, je peux atteindre la carte de ma piste et « Enregistrer »,
     * et appuyer dessus. »
     */
    private fun trackIsReached(font: Float, lang: Lang) {
        voicePage(1.3f, font, lang)
        h.vm.dismissNotice()
        compose.waitForIdle()
        compose.onNodeWithTag("audio_track_0").performScrollTo().assertIsDisplayed()
        recordIsReachedAndTaken()
    }

    /** « Même avec ce message, j'atteins « Enregistrer », dans toutes les langues. » */
    private fun recordIsReachedUnderTheMessage(lang: Lang, ui: Float = 1f, font: Float = 2f) {
        voicePage(ui, font, lang)
        // The same words, marked: the touch says them again.
        h.vm._notice.value = h.vm.notice.value + " "
        compose.waitForIdle()
        compose.onNodeWithTag("notice").assertIsDisplayed()
        recordIsReachedAndTaken()
    }

    @Test fun trackReachedWithTheInterfaceAt130AndTheTextAt150() = trackIsReached(1.5f, Lang.FR)

    @Test fun trackReachedWithTheInterfaceAt130AndTheTextAt200() = trackIsReached(2f, Lang.FR)

    @Test fun trackReachedWithTheInterfaceAt130AndTheTextAt200InGerman() = trackIsReached(2f, Lang.DE)

    @Test fun trackReachedWithTheInterfaceAt130AndTheTextAt200InDutch() = trackIsReached(2f, Lang.NL)

    @Test fun recordReachedUnderTheMessageInFrench() = recordIsReachedUnderTheMessage(Lang.FR)

    @Test fun recordReachedUnderTheMessageInGerman() = recordIsReachedUnderTheMessage(Lang.DE)

    @Test fun recordReachedUnderTheMessageInDutch() = recordIsReachedUnderTheMessage(Lang.NL)

    @Test fun recordReachedUnderTheMessageWithTheInterfaceAt130() = recordIsReachedUnderTheMessage(Lang.FR, 1.3f, 1f)

    @Test fun recordReachedUnderTheMessageWithTheInterfaceAt130InGerman() = recordIsReachedUnderTheMessage(Lang.DE, 1.3f, 1f)

    @Test fun recordReachedUnderTheMessageWithTheInterfaceAt130InDutch() = recordIsReachedUnderTheMessage(Lang.NL, 1.3f, 1f)

    @Test fun recordReachedUnderTheMessageWithBothAt130() = recordIsReachedUnderTheMessage(Lang.FR, 1.3f, 1.3f)

    @Test fun recordReachedUnderTheMessageWithTheInterfaceAt130AndTheTextAt150() =
        recordIsReachedUnderTheMessage(Lang.FR, 1.3f, 1.5f)

    @Test fun recordReachedUnderTheMessageWithTheInterfaceAt115() = recordIsReachedUnderTheMessage(Lang.FR, 1.15f, 1f)
}
