package com.pocketstudio.app.help

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.learn.LearnLayer
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsCard
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.ui.Help
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot AIDE-1: the helps say what the screen in front of the user shows, and a glossary example that cannot play says so. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Aide1HelpTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun end() {
        SettingsStore.update(ApplicationProvider.getApplicationContext()) { it.copy(simpleMode = false) }
    }

    /**
     * CMA-97. Acceptance: « Quand j'ouvre l'aide de la carte des pads (Session), elle parle de cette carte, pas de
     * l'écran Pad Live. »
     */
    @Test
    fun theSessionPadsCardHelpTalksAboutTheCard() {
        compose.setContent {
            PocketStudioTheme {
                LivePadsCard(LivePadsUi(LivePads(8).with(0, LiveClip("a.wav", "Batterie", 8)), List(8) { 0 }, editing = null), LivePadsActions())
            }
        }
        compose.onNodeWithTag("help_Pads live").performClick()
        // The help's own words (the card's button says « Tout couper » without the quotes).
        compose.onNode(hasText("« Tout couper »", substring = true)).assertIsDisplayed()
        compose.onNode(hasText("Pad Live", substring = true)).assertDoesNotExist()
    }

    /**
     * CMA-96. Acceptance: « En mode Simple, l'aide des briques cite le chemin que je vois en Simple, pas « Structure >
     * Parties » du mode Pro. » The Pro help keeps its path.
     */
    @Test
    fun theBrickHelpFollowsTheMode() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        SettingsStore.update(context) { it.copy(simpleMode = true) }
        val simple = Glossary.BRICK.text
        assertFalse("Mode simple: the brick help names the Pro path: $simple", "Structure" in simple)
        assertTrue("Mode simple: the brick help names « Mon morceau »: $simple", "Mon morceau" in simple)
        SettingsStore.update(context) { it.copy(simpleMode = false) }
        assertTrue("Mode Pro: the brick help keeps its path", "Structure › Parties" in Glossary.BRICK.text)
    }

    /**
     * DIALOG-09. Acceptance: « Quand je touche « joue » dans le glossaire et que le son ne peut pas jouer, un message
     * me le dit au lieu de rien. » Here the engine is absent (tests): the example cannot be rendered.
     */
    @Test
    fun aGlossaryExampleThatCannotPlaySaysSo() {
        compose.setContent {
            PocketStudioTheme {
                LearnLayer { HelpDot(Help("Kick", "La grosse caisse.")) }
            }
        }
        compose.onNodeWithTag("help_Kick").performClick()
        compose.onNodeWithTag("help_listen").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("learn_play_failed").assertIsDisplayed()
    }

}
