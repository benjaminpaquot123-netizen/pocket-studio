package com.pocketstudio.app.ui

import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.WholeWordsAutoSize
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.GraphicsMode

/** Lot REP-MIX, DIALOG-70: the word under a mute button says what a touch does, not the state it is in. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepMixMuteWordTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() { I18n.lang = Lang.FR }

    @Test
    fun theWordSaysWhatATouchDoes() {
        assertEquals("Couper", MuteSolo.muteCaption(false))
        // S-mix-4 (P-37): « … le bouton qui la rend dit « Remettre », pas « Activer ». »
        assertEquals("Remettre", MuteSolo.muteCaption(true))
    }

    @Test
    fun theTwoWordsDifferInEveryLanguage() {
        for (l in Lang.entries) {
            I18n.lang = l
            assertNotEquals(l.code, MuteSolo.muteCaption(false), MuteSolo.muteCaption(true))
            if (l != Lang.FR) assertNotEquals("${l.code}: not translated", "Remettre", MuteSolo.muteCaption(true))
        }
    }

    /** Fresh review: on a track that plays, German read « Stumm », Italian « Muto »: the word of the state it is not in. */
    @Test
    fun aTrackThatPlaysIsNeverCalledMuted() {
        val bad = Lang.entries.filter { l ->
            I18n.lang = l
            MuteSolo.muteCaption(false) == com.pocketstudio.model.i18n.tr("Muet")
        }
        assertTrue("a track that plays reads « muted » in ${bad.map { it.code }}", bad.isEmpty())
    }

    /** Under the Mix's narrow button too (30 dp), each word is whole at 7 sp or more and never widens it (it would push the ▶ beside it). */
    @Test
    fun theWordIsWholeUnderANarrowButtonInEveryLanguage() {
        var lang by mutableStateOf(Lang.FR)
        lateinit var measurer: TextMeasurer
        var room = 0
        compose.setContent {
            I18n.lang = lang
            measurer = rememberTextMeasurer()
            room = with(LocalDensity.current) { 38.dp.roundToPx() }
            key(lang) {
                PocketStudioTheme {
                    Row {
                        MuteToggle(false, "Voix", "on", size = DpSize(30.dp, 40.dp), caption = true) {}
                        MuteToggle(true, "Voix", "off", size = DpSize(30.dp, 40.dp), caption = true) {}
                    }
                }
            }
        }
        val bad = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            for (tag in listOf("on", "off")) {
                val box = compose.onNodeWithTag(tag).getUnclippedBoundsInRoot()
                val w = (box.right - box.left).value
                if (w > 30.5f) bad += "${l.code} $tag: $w dp wide"
                val word = MuteSolo.muteCaption(tag == "off")
                val r = measurer.measure(word, androidx.compose.ui.text.TextStyle(fontSize = 7.sp), maxLines = 1, constraints = Constraints(maxWidth = room))
                if (!WholeWordsAutoSize.fits(r, word)) bad += "${l.code}: « $word » is cut"
            }
        }
        assertTrue(bad.joinToString("\n"), bad.isEmpty())
    }
}
