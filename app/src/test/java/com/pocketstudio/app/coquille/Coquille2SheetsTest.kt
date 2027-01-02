package com.pocketstudio.app.coquille

import android.app.Application
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.AcidSoundSheet
import com.pocketstudio.app.ui.SoundChooserSheet
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * DIALOG-01: « Quand j'ouvre la feuille de son de l'Acid, le bouton « Fermer » est bien séparé du texte de
 * description. » The description runs under « Fermer », never beside it (in Arabic it wrapped against the button);
 * the synth's sound chooser is laid out the same way.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Coquille2SheetsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @get:Rule
    val compose = createComposeRule()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    private fun descriptionUnder(close: String) {
        val button = compose.onNodeWithTag(close, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val text = compose.onAllNodesWithText("Touche un son", substring = true, useUnmergedTree = true)[0].fetchSemanticsNode().boundsInRoot
        assertTrue("the description ($text) starts under « Fermer » ($button)", text.top >= button.bottom)
    }

    @Test
    fun theAcidSheetsCloseIsApartFromItsDescription() {
        val vm = vm()
        compose.setContent { PocketStudioTheme { AcidSoundSheet(vm, close = {}) } }
        compose.waitForIdle()
        descriptionUnder("acid_sound_close")
    }

    @Test
    fun theSoundChoosersCloseIsApartFromItsDescription() {
        val vm = vm()
        compose.setContent { PocketStudioTheme { SoundChooserSheet(vm, vm.project.value.tracks.firstOrNull()?.id ?: 0, close = {}) } }
        compose.waitForIdle()
        descriptionUnder("sound_chooser_close")
    }
}
