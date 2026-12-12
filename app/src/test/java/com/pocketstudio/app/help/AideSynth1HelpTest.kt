package com.pocketstudio.app.help

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot AIDE-SYNTH-1: the helps name what the user sees. */
@RunWith(RobolectricTestRunner::class)
class AideSynth1HelpTest {
    private val context get() = ApplicationProvider.getApplicationContext<Context>()

    @After
    fun tearDown() {
        SettingsStore.update(context) { it.copy(simpleMode = false) }
        I18n.lang = Lang.FR
    }

    /**
     * CMA-96. Acceptance: « En Mode simple, l'aide ne cite que des boutons du Mode simple. » The brick help names
     * « Mon morceau », not the Pro « Structure › Parties » nor its squares; the Pro help keeps its path.
     */
    @Test
    fun theBrickHelpFollowsTheMode() {
        SettingsStore.update(context) { it.copy(simpleMode = true) }
        val simple = Glossary.BRICK.text
        assertFalse("Mode simple: the brick help names the Pro path: $simple", "Structure" in simple)
        assertFalse("Mode simple: the brick help names the Pro squares: $simple", "carré" in simple)
        assertTrue("Mode simple: the brick help names « Mon morceau »: $simple", "Mon morceau" in simple)
        SettingsStore.update(context) { it.copy(simpleMode = false) }
        assertTrue("Mode Pro: the brick help keeps its path", "Structure › Parties" in Glossary.BRICK.text)
    }

    /**
     * DIALOG-137. Acceptance: « Quand j'ouvre l'aide « Pages et packs », elle parle des boutons que je vois. » The pack
     * button shows the style's name with ▾ (or « Pack… » before a pack), never a bare « Pack » button; « Annuler » shows
     * under the pads only for a few seconds after a swap, and the help says so.
     */
    @Test
    fun thePagesHelpNamesTheButtonsOnScreen() {
        val text = ScreenHelp.PADLIVE_PAGES.text
        assertFalse("the help names a « Pack » button that is not on screen: $text", "« Pack »" in text)
        assertTrue("the help names the button with the style's name: $text", "nom du style" in text)
        assertTrue("the help says where and when « Annuler » shows: $text", "Annuler" in text && "sous les pads" in text)
        assertTrue("the help keeps the pages and the challenge: $text", "A à D" in text && "Défi" in text)
    }
}
