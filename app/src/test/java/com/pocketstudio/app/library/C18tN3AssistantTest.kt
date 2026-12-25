package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/** Lot C18T-N3, the assistant under TalkBack: its messages are announced, the search's cross and magnifier say what they do. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18tN3AssistantTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var ui by mutableStateOf(WizardUi(open = true))
    private var packs by mutableStateOf(PacksUi())

    @After
    fun plain() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private fun show() {
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) {
                PocketStudioTheme { WizardScreen(ui, packs, null, WizardActions()) }
            }
        }
        compose.waitForIdle()
    }

    private fun <T> said(tag: String, what: androidx.compose.ui.semantics.SemanticsPropertyKey<T>): T? =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(what)

    @Test
    fun theMessagesAreAnnounced() {
        val vm = SoundLibraryViewModel(app).apply { openWizard("jump_up") }
        ui = WizardUi(open = true)
        packs = PacksUi(message = "Pas téléchargé : Pack a.")
        show()
        assertEquals("on the styles", LiveRegionMode.Polite, said("wizard_style_message", SemanticsProperties.LiveRegion))
        ui = vm.wizard.value
        compose.waitForIdle()
        assertEquals("on the mood", LiveRegionMode.Polite, said("wizard_mood_message", SemanticsProperties.LiveRegion))
        vm.next()
        ui = vm.wizard.value.copy(error = "Le morceau n'a pas pu être créé.")
        compose.waitForIdle()
        assertEquals("on the next steps", LiveRegionMode.Polite, said("wizard_message", SemanticsProperties.LiveRegion))
        assertEquals("the song that failed", LiveRegionMode.Polite, said("wizard_error", SemanticsProperties.LiveRegion))
    }

    @Test
    fun theCrossSaysThatItClosesTheSearch() {
        show()
        compose.onNodeWithTag("wizard_style_search_open").performClick()
        compose.waitForIdle()
        val cross = compose.onNodeWithTag("wizard_style_search_clear").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf(tr("Fermer la recherche")), cross)
    }

    /** In large text the magnifier stays at the top while the search is open. */
    @Test
    fun theMagnifierSaysWhetherTheSearchIsOpen() {
        RuntimeEnvironment.setFontScale(1.3f)
        show()
        assertEquals("fermé", said("wizard_style_search_open", SemanticsProperties.StateDescription))
        compose.onNodeWithTag("wizard_style_search_open").performClick()
        compose.waitForIdle()
        assertEquals("ouvert", said("wizard_style_search_open", SemanticsProperties.StateDescription))
        compose.onNodeWithTag("wizard_style_search_open").performClick()
        compose.waitForIdle()
        assertEquals("fermé", said("wizard_style_search_open", SemanticsProperties.StateDescription))
    }
}
