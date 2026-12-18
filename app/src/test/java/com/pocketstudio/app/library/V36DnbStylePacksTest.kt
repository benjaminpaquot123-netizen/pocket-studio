package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * BenStudio Test v36, DIALOG-120 and DIALOG-125: « Dans l'assistant, je choisis Drum & bass : la carte de ses vrais
 * sons est là, je la télécharge. » The card shows for dnb when its packs are in the catalogue and not on the phone.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h2400dp")
class V36DnbStylePacksTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val dnb = StarterWizard.STYLES.first { it.id == "dnb" }
    private fun entry(id: String) = PackEntry(id, "Pack $id", "$id.zip", "a".repeat(64), 1_200_000, 60)

    @Test
    fun drumAndBassShowsItsPacksAndTheirDownload() {
        assertTrue("dnb names its packs", dnb.packs.isNotEmpty())
        // The button is what is checked here, not the automatic fetch.
        AutoStylePacks.reset()
        AutoStylePacks.on = false
        val vm = SoundLibraryViewModel(app)
        vm.openWizard()
        vm.chooseStyle(dnb.id)
        vm.stopPreview()
        val index = PackIndex(dnb.packs.map(::entry))
        val asked = mutableListOf<String>()
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Ready(index), emptyList()), null, WizardActions(download = { asked += it })) }
        }
        compose.waitForIdle()
        compose.onNodeWithTag("wizard_style_packs").assertExists()
        assertTrue("nothing asked before the button: $asked", asked.isEmpty())
        compose.onNodeWithTag("wizard_style_packs_download").performClick()
        compose.waitForIdle()
        assertTrue(asked.toString(), asked.toSet() == dnb.packs.toSet())
    }
}
