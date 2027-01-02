package com.pocketstudio.app.sounds

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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

    private var kept = ""
    private var playing by mutableStateOf(SoundLibrary.SYNTH[0].name)

    private fun open() {
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    SoundBrowser(SoundBrowserUi(SoundCategories.SYNTH, SoundLibrary.SYNTH, emptyList(), playing, tag = "s", saveNamed = { kept = it }, nextName = "Mon son 1"))
                }
            }
        }
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        press("s_save")
    }

    /** No [settle] after it: once drawn, the typed field's cursor blinks for ever and the next touch would wait on it. */
    private fun type(name: String) = compose.onNodeWithTag("s_name_field").performTextReplacement(name)

    private fun back() {
        compose.runOnUiThread { (ShadowDialog.getLatestDialog() as ComponentDialog).onBackPressedDispatcher.onBackPressed() }
        settle()
        assertEquals("the window is still open", 0, compose.onAllNodesWithTag("s_name_field").fetchSemanticsNodes().size)
    }

    @Test
    fun theTypedSoundNameIsStillThereAfterBack() {
        open()
        type("Pluie")
        back()
        press("s_save")
        assertEquals("Pluie", typed())
    }

    /** « Annuler » is a no: the next time, the sound's own next name. */
    @Test
    fun cancelDropsTheTypedName() {
        open()
        type("Pluie")
        press("s_name_cancel")
        press("s_save")
        assertEquals("Mon son 1", typed())
    }

    /** Kept: the next sound starts from its own name. */
    @Test
    fun aKeptNameIsNotOfferedAgain() {
        open()
        type("Orage")
        press("s_name_ok")
        assertEquals("Orage", kept)
        press("s_save")
        assertEquals("Mon son 1", typed())
    }

    /** Another sound playing: the name typed for the first one is not offered to it. */
    @Test
    fun anotherSoundDoesNotGetTheTypedName() {
        open()
        type("Pluie")
        back()
        playing = SoundLibrary.SYNTH[1].name
        settle()
        press("s_save")
        assertEquals("Mon son 1", typed())
    }
}
