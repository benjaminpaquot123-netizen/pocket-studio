package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Lot C18T-N6, the assistant under TalkBack. A live region speaks when its words change, not when it appears: the one a
 * message is said in is there before it, empty.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18tN6AssistantTest {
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

    /** The regions that wait for their words, by node. */
    private fun waiting(): Map<Int, SemanticsNode> = compose
        .onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite), useUnmergedTree = true)
        .fetchSemanticsNodes().filter { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().all { it.text.isEmpty() } }.associateBy { it.id }

    private fun checkSaidIn(before: Map<Int, SemanticsNode>, tag: String, words: String) {
        compose.waitForIdle()
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed().fetchSemanticsNode()
        assertEquals(listOf(words), node.config[SemanticsProperties.Text].map { it.text })
        assertTrue("$tag appears with its words: TalkBack stays silent", node.id in before)
    }

    @Test
    fun aDownloadThatFailsIsSaidOnTheStyles() {
        show()
        val before = waiting()
        // Android leaves a node without a size out of what TalkBack is given.
        assertTrue("no region waits", before.isNotEmpty() && before.values.all { it.size.width > 0 && it.size.height > 0 })
        packs = PacksUi(message = "Pas téléchargé : Pack a.")
        checkSaidIn(before, "wizard_style_message", "Pas téléchargé : Pack a.")
    }

    @Test
    fun aDownloadThatFailsIsSaidOnTheNextSteps() {
        val vm = SoundLibraryViewModel(app).apply { openWizard("jump_up") }
        show()
        ui = vm.wizard.value
        compose.waitForIdle()
        val before = waiting()
        packs = PacksUi(message = "Pas téléchargé : Pack a.")
        checkSaidIn(before, "wizard_mood_message", "Pas téléchargé : Pack a.")
    }

    @Test
    fun aSongThatCannotBeMadeIsSaid() {
        val vm = SoundLibraryViewModel(app).apply { openWizard("jump_up"); next() }
        ui = vm.wizard.value
        show()
        val before = waiting()
        ui = ui.copy(error = "Le morceau n'a pas pu être créé.")
        checkSaidIn(before, "wizard_error", "Le morceau n'a pas pu être créé.")
    }

    /** Control: with nothing to say, nothing is seen. */
    @Test
    fun controlNothingIsShownWithoutAMessage() {
        show()
        for (tag in listOf("wizard_error", "wizard_style_message", "wizard_retry")) assertEquals(tag, 0, compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().size)
    }

    /** « ouvert », « fermé »: the magnifier's name agrees with them (« la recherche » did not). */
    @Test
    fun theSearchAgreesWithItsState() {
        RuntimeEnvironment.setFontScale(1.3f)
        show()
        val said = compose.onNodeWithTag("wizard_style_search_open").fetchSemanticsNode().config
        assertEquals(listOf("Champ pour chercher un style"), said[SemanticsProperties.ContentDescription])
        assertEquals("fermé", said[SemanticsProperties.StateDescription])
    }

    /** Every language has its own words for it. */
    @Test
    fun theSearchIsNamedInEveryLanguage() {
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = lang
            assertTrue("$lang", com.pocketstudio.model.i18n.tr("Champ pour chercher un style") != "Champ pour chercher un style")
        }
    }
}
