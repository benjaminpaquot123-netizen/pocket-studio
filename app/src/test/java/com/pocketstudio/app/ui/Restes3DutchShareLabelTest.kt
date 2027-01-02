package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.learn.LocalSpots
import com.pocketstudio.app.learn.SpotRegistry
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * RESTES-3, SONS-85: « En néerlandais, les étiquettes sont claires et entières (pas « Delen » pour deux choses). »
 * The top bar's ⤴ « ? » label said « Delen » alone, the word the Dutch screens also use for the song's parts
 * (« Delen en sporen »): it names what it shares now.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w480dp-h900dp")
class Restes3DutchShareLabelTest {
    @get:Rule
    val compose = createComposeRule()

    @After fun back() { I18n.lang = Lang.FR }

    @Test
    fun theShareLabelIsNotTheWordForParts() {
        I18n.lang = Lang.NL
        val spots = SpotRegistry()
        compose.setContent {
            CompositionLocalProvider(LocalSpots provides spots) {
                PocketStudioTheme {
                    Box(Modifier.width(480.dp)) {
                        TopBar(TopBarUi(projectName = "Mijn nummer", playing = false, canUndo = true, canRedo = true), TopBarActions())
                    }
                }
            }
        }
        compose.waitForIdle()
        val label = spots.labelledById().firstOrNull { it.first == "top_share" }?.third
        assertTrue("the ⤴ has a « ? » label: $label", label != null)
        assertNotEquals("« Delen » alone also means the parts", "Delen", label)
        assertTrue("the label says it is the song that is shared: « $label »", label!!.contains("nummer", ignoreCase = true))
    }
}
