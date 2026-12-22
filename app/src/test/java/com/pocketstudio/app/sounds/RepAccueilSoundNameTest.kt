package com.pocketstudio.app.sounds

import androidx.activity.ComponentDialog
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import com.pocketstudio.model.SoundCategories
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog

/** Lot REP-ACCUEIL, T17-47: « Garder ce son », a name half typed, « Retour »: the name is there when it opens again. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h2400dp-xxhdpi")
class RepAccueilSoundNameTest {
    @get:Rule
    val compose = createComposeRule()

    private fun settle() = repeat(5) { compose.mainClock.advanceTimeBy(200); org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle() }

    private fun press(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        settle()
    }

    private fun typed(): String = compose.onNodeWithTag("s_name_field").fetchSemanticsNode().config[SemanticsProperties.EditableText].text

    @Test
    fun theTypedSoundNameIsStillThereAfterBack() {
        var kept = ""
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), null, tag = "s", saveNamed = { kept = it }, nextName = "Mon son 1"))
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        press("s_save")
        compose.onNodeWithTag("s_name_field").performTextReplacement("Pluie")
        settle()
        compose.runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        settle()
        assertEquals("the window is still open", 0, compose.onAllNodesWithTag("s_name_field").fetchSemanticsNodes().size)
        press("s_save")
        assertEquals("Pluie", typed())
        // « Annuler » is a no.
        press("s_name_cancel")
        press("s_save")
        assertEquals("Mon son 1", typed())
        // Back, then kept: the next sound starts from its own name.
        compose.onNodeWithTag("s_name_field").performTextReplacement("Orage")
        settle()
        press("s_name_ok")
        assertEquals("Orage", kept)
        press("s_save")
        assertEquals("Mon son 1", typed())
    }
}
