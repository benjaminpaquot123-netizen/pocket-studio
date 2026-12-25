package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * T14-TUTO-4 (rest of T14-TUTO-3, N34): the panel showing a « master » step is what unfolds the Mix's master effects
 * ([TutoHints.masterEffects]); that link had no test. And with two panels on (the screen's and another), the one taken
 * away cleared the hint the other still gave.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class T14Tuto4MasterEffectsLinkTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() = TutoHints.reset()

    @androidx.compose.runtime.Composable
    private fun Second(on: () -> Boolean, content: @androidx.compose.runtime.Composable () -> Unit) {
        if (on()) content()
    }

    private fun ui(master: Boolean): TutoUi {
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val chapters = TutoCourse.of(style)!!.chaptersFor(level)
            for ((c, ch) in chapters.withIndex()) for ((i, s) in ch.steps.withIndex()) {
                if ((s.check == "master") == master) return TutoUi(TutoProgress(style, level, emptySet(), s.id), chapters, c, i)
            }
        }
        error("no step")
    }

    @Test
    fun aMasterStepShownUnfoldsTheMasterEffectsAndAnotherStepDoesNot() {
        var shown by mutableStateOf(ui(master = true))
        compose.setContent { PocketStudioTheme { TutoPanel(shown, canShow = true, actions = TutoActions()) } }
        compose.waitForIdle()
        assertTrue("a « master » step shown does not ask for the master effects", TutoHints.masterEffects)
        shown = ui(master = false)
        compose.waitForIdle()
        assertFalse("another step still asks for them", TutoHints.masterEffects)
    }

    @Test
    fun aSecondPanelTakenAwayLeavesTheHintTheFirstGives() {
        var second by mutableStateOf(true)
        val master = ui(master = true)
        compose.setContent {
            PocketStudioTheme {
                Column {
                    TutoPanel(master, canShow = true, actions = TutoActions())
                    // Its own scope: taking it away does not compose the first panel again.
                    Second({ second }) { TutoPanel(master, canShow = true, actions = TutoActions()) }
                }
            }
        }
        compose.waitForIdle()
        assertTrue(TutoHints.masterEffects)
        second = false
        compose.waitForIdle()
        assertTrue("the panel still shown no longer asks for the master effects", TutoHints.masterEffects)
    }
}
