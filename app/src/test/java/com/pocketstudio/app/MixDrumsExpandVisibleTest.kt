package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot écrans-1214, A2 (RETOURS): « Sur le Mix, une piste qui contient plusieurs sons (Batterie) montre en clair qu'elle
 * s'ouvre (« Voir ses sons » ou un chevron net dans un bouton), pas seulement un petit triangle. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class MixDrumsExpandVisibleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun done() = h.finish()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    @Test
    fun theDrumsStripSaysItOpens() {
        h.start(simple = true) { session.edit { acidTechnoSong() } }
        tap("tab_simple_Mix")
        // Closed: a button that says it in words, inside the drums' strip.
        val says = hasTestTag("mix_drums_open") and hasText(tr("Voir ses sons"))
        compose.onNode(says).assertIsDisplayed()
        tap("mix_drums_open")
        val kick = StarterWizard.Role.Kick.lane
        compose.onNodeWithTag("mix_pad_$kick").assertExists()
        // Open: the same button folds them back, in words too.
        compose.onNode(hasTestTag("mix_drums_open") and hasText(tr("Replier"))).assertIsDisplayed()
        tap("mix_drums_open")
        compose.onNodeWithTag("mix_pad_$kick").assertDoesNotExist()
    }

    /** A3: the same in Pro, the drums' strip says in words that it opens on its sounds (each pad's own strip). */
    @Test
    fun theProMixerSaysTheDrumsOpen() {
        h.start(simple = false) { session.edit { acidTechnoSong() } }
        tap("tab_Mix")
        compose.onNode(hasTestTag("console_drums_open") and hasText(tr("Voir ses sons"))).assertIsDisplayed()
        tap("console_drums_open")
        compose.onNodeWithTag("pad_sheet").assertExists()
    }
}
