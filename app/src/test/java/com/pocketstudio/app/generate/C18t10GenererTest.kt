package com.pocketstudio.app.generate

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.generate.GenerateActions
import com.pocketstudio.app.generate.GenerateScreen
import com.pocketstudio.app.generate.GenerateState
import com.pocketstudio.app.generate.GenerateUi
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-10: « Créer un son avec une phrase » asks before it erases, and its check can be cancelled. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t10GenererTest {
    @get:Rule
    val compose = createComposeRule()

    private fun ui(state: GenerateState = GenerateState.Idle, result: String? = null) =
        GenerateUi(installed = true, download = ModelDownload.Idle, state = state, prompt = "warm pad", seconds = 8f, result = result, resultSeconds = 8.0)

    /** The songs' stems ask first; the sound model, hundreds of megabytes to download again, goes at the first touch. */
    @Test
    fun deletingTheSoundModelAsksFirst() {
        var removed = 0
        compose.setContent { PocketStudioTheme { GenerateScreen(ui(), GenerateActions(removeModel = { removed++ })) } }
        compose.onNodeWithTag("generate_remove").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("one touch on « Supprimer le modèle » must not erase it at once", 0, removed)
    }

    @Test
    fun throwingTheSoundAwayAsksFirst() {
        var thrown = 0
        compose.setContent { PocketStudioTheme { GenerateScreen(ui(result = "warm pad"), GenerateActions(discard = { thrown++ })) } }
        compose.onNodeWithTag("generate_discard").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("one touch on « Jeter ce son » must not lose it at once", 0, thrown)
    }

    /** The question answered: « Supprimer » erases, « Annuler » keeps. */
    @Test
    fun theSoundModelGoesOnlyOnceConfirmed() {
        var removed = 0
        compose.setContent { PocketStudioTheme { GenerateScreen(ui(), GenerateActions(removeModel = { removed++ })) } }
        compose.onNodeWithTag("generate_remove").performScrollTo().performClick()
        compose.onNodeWithTag("generate_remove_cancel").performClick()
        compose.waitForIdle()
        assertEquals("« Annuler » keeps the model", 0, removed)
        compose.onNodeWithTag("generate_remove").performScrollTo().performClick()
        compose.onNodeWithTag("generate_remove_confirm").performClick()
        compose.waitForIdle()
        assertEquals("« Supprimer » erases it", 1, removed)
        compose.onNodeWithTag("generate_remove_confirm").assertDoesNotExist()
    }

    @Test
    fun theSoundGoesOnlyOnceConfirmed() {
        var thrown = 0
        compose.setContent { PocketStudioTheme { GenerateScreen(ui(result = "warm pad"), GenerateActions(discard = { thrown++ })) } }
        compose.onNodeWithTag("generate_discard").performScrollTo().performClick()
        compose.onNodeWithTag("generate_discard_cancel").performClick()
        compose.waitForIdle()
        assertEquals("« Annuler » keeps the sound", 0, thrown)
        compose.onNodeWithTag("generate_discard").performScrollTo().performClick()
        compose.onNodeWithTag("generate_discard_confirm").performClick()
        compose.waitForIdle()
        assertEquals("« Jeter » throws it away", 1, thrown)
        compose.onNodeWithTag("generate_discard_confirm").assertDoesNotExist()
    }
}
