package com.pocketstudio.app.remix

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

/** CHERCHE-18, zone remix: « Créer un son avec une phrase » (package generate). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixGenererTest {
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
}
