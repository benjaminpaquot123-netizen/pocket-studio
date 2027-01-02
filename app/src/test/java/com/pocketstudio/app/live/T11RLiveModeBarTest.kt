package com.pocketstudio.app.live

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot R, mo15 (« En grande police, je lis en entier Effets, Grille, Rec, Notes dans la barre des modes du Live »):
 * the Live's mode bar on a phone with its font (a 360 dp phone) at 130 % and 200 %: every tab's word drawn, none cut.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RLiveModeBarTest {
    @get:Rule val compose = createComposeRule()

    @After fun tidy() = RuntimeEnvironment.setFontScale(1f)

    private val density get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density

    private fun tabsWhole(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        compose.setContent {
            PocketStudioTheme {
                LiveScreen(LiveScreenUi(Project(drums = DrumPattern().toggle(0, 0)).sanitized(), LiveState.on(0, 0), clock = -1, playing = false), LiveActions())
            }
        }
        compose.waitForIdle()
        // S-live-1 (P-55) replaces « Pads »: « Dans le Live, l'onglet « Pads » dit ce qu'il ouvre (« Pads du morceau »). »
        val words = listOf("Briques", "Pads du morceau", "Effets", "Notes", "Acid 303")
        // Drawn as words in the dock (an icon with its name only said is not read).
        val dock = androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag("live_dock"))
        val shown = words.filter { compose.onAllNodes(androidx.compose.ui.test.hasText(it) and dock, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        val cuts = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filter { f -> words.any { f.what.contains(it) } }
        println("MODEBAR font $font shown=$shown cuts=$cuts")
        assertTrue("the mode bar's words shown at font $font: $shown", shown.containsAll(words))
        assertTrue("the mode bar's words whole at font $font: $cuts", cuts.isEmpty())
    }

    @Config(qualifiers = "w360dp-h640dp-xxhdpi") @Test fun smallPhoneAt130() = tabsWhole(1.3f)

    @Config(qualifiers = "w360dp-h800dp-xxhdpi") @Test fun phoneAt200() = tabsWhole(2f)
}
