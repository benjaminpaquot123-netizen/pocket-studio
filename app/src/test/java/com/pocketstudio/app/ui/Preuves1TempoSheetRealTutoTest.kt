package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.tuto.TutoActions
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.app.tuto.TutoPanel
import com.pocketstudio.app.tuto.TutoUi
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot PREUVES-1, DIALOG-94: « Quand le tuto est ouvert, je peux lire les textes de la feuille Tempo, avec le vrai
 * panneau du tuto (pas une boîte de remplacement). »
 *
 * The techno course on its tempo step, the real [TutoPanel] unfolded at the bottom of the studio's window, then the
 * real [TempoSheet] opened over it: each of the sheet's texts is on screen, and a touch on the keypad (where the
 * panel lies under the sheet) types on the sheet, never on the panel.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Preuves1TempoSheetRealTutoTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun tearDown() {
        TutoHints.active = false
        TutoHints.reset()
    }

    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theSheetIsReadableOverTheRealTutoPanel() {
        val style = "techno"
        val chapters = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile)
        val (c, i) = chapters.withIndex().firstNotNullOf { (c, ch) -> ch.steps.indexOfFirst { it.spot == "tempo" }.takeIf { it >= 0 }?.let { c to it } }
        val ui = TutoUi(TutoProgress(style, TutoLevel.Facile, current = chapters[c].steps[i].id), chapters, c, i, open = true)
        TutoHints.active = true
        var panelTouches = 0
        val count: () -> Unit = { panelTouches++ }
        val actions = TutoActions(listen = count, doIt = count, showMe = count, need = count, markDone = count, toggle = count, next = count, previous = count, chapters = count)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    TutoPanel(ui, canShow = true, actions = actions, modifier = Modifier.align(Alignment.BottomCenter), reducedMotion = true)
                    TempoSheet(120.0, TempoActions(), onClose = {})
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.advanceTimeBy(1_000)
        compose.waitForIdle()

        // The real panel is there, its words on screen (not a stand-in box).
        assertTrue("the tuto's panel is not shown", compose.onAllNodes(hasTestTag("tuto_text"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty())
        val panelTop = compose.onAllNodes(hasTestTag("tuto_text"), useUnmergedTree = true).fetchSemanticsNodes().first().boundsInWindow.top
        val window = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().maxOf { it.boundsInWindow.bottom }
        val keyBottom = node("tempo_key_5").boundsInWindow.bottom
        assertTrue("the test proves nothing: the keypad ($keyBottom) is not over the panel ($panelTop)", keyBottom > panelTop)

        for (tag in listOf("tempo_close", "tempo_display", "tempo_range", "tempo_preset_120", "tempo_key_5", "tempo_tap")) {
            compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
            val b = node(tag).boundsInWindow
            assertTrue("$tag off screen ($b, window bottom $window)", b.top >= 0f && b.bottom <= window + 1f && b.height > 0f)
        }
        compose.onNodeWithTag("tempo_key_5").performClick()
        compose.waitForIdle()
        assertEquals("5", node("tempo_display").config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text })
        assertEquals("the panel under the sheet took the touch", 0, panelTouches)
    }
}
