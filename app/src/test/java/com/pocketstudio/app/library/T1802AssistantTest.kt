package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.LocalFoldStore
import com.pocketstudio.ui.MemoryFoldStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot T18-02, the assistant: its ✕, its packs, « Pas de mélodie » in an acid style, the excerpt of a family folded. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class T1802AssistantTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private var ui by mutableStateOf(WizardUi(open = true))
    private var packs by mutableStateOf(PacksUi())
    private var playing by mutableStateOf<SoundRef?>(null)
    private var preparing by mutableStateOf<SoundRef?>(null)
    private var closed = 0
    private val deleted = mutableListOf<String>()

    @After
    fun plain() {
        I18n.lang = Lang.FR
        SettingsStore.update(app) { it.copy(simpleMode = false) }
    }

    /** The screen on [ui]; the excerpts behave as the view model's: the same one touched again stops. */
    private fun show() {
        val actions = WizardActions(
            close = { closed++ }, deletePack = { deleted += it },
            preview = { ref -> val stops = playing == ref || preparing == ref; preparing = null; playing = if (stops) null else ref },
        )
        compose.setContent {
            CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) {
                PocketStudioTheme { WizardScreen(ui, packs, playing, actions, preparing = preparing) }
            }
        }
        compose.waitForIdle()
    }

    private fun wizard(style: String, change: SoundLibraryViewModel.() -> Unit = {}): WizardUi =
        SoundLibraryViewModel(app).apply { openWizard(style); change(); stopPreview() }.wizard.value

    private fun at(ui: WizardUi, step: (StarterWizard.Step) -> Boolean): WizardUi =
        (0..ui.lastStep).map { ui.copy(step = it) }.first { step(it.current) }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun close() {
        compose.onNodeWithTag("wizard_close").performClick()
        compose.waitForIdle()
    }

    private fun wordsIn(tag: String): List<String> =
        compose.onAllNodes((hasAnyAncestor(hasTestTag(tag)) or hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    /** V2-026: « Je touche ✕ après avoir choisi un style : l'appli demande avant de perdre mes choix. » */
    @Test
    fun theCrossAsksOnceAStyleIsChosen() {
        ui = wizard("techno")
        assertEquals("the step after the styles", 1, ui.step)
        show()
        close()
        assertEquals("closed without a word", 0, closed)
        compose.onNodeWithTag("wizard_close_stay").performClick()
        compose.waitForIdle()
        assertEquals("« Continuer » stays in the assistant", 0, closed)
        assertFalse(shown("wizard_close_confirm"))
        close()
        compose.onNodeWithTag("wizard_close_confirm").performClick()
        compose.waitForIdle()
        assertEquals("« Quitter » leaves", 1, closed)
    }

    /** V2-026: back on the styles, the choices made are still there to lose. */
    @Test
    fun theCrossAsksBackOnTheStylesToo() {
        ui = wizard("techno") { back() }
        assertEquals(0, ui.step)
        show()
        close()
        assertEquals("closed without a word", 0, closed)
        assertTrue(shown("wizard_close_confirm"))
    }

    /** V2-026's control: nothing chosen, nothing asked. */
    @Test
    fun theCrossAsksNothingBeforeAStyle() {
        show()
        close()
        assertEquals(1, closed)
        assertFalse(shown("wizard_close_confirm"))
    }

    /** V2-151: « Je touche « Supprimer » sur un pack dans l'assistant : l'appli me demande de confirmer, comme dans la Bibliothèque. » */
    @Test
    fun deletingAPackOfTheListAsksFirst() {
        packs = PacksUi(installed = listOf(PackManifest("pack_a", "Pack A"), PackManifest("pack_b", "Pack B")))
        show()
        checkAsked("wizard_delete_pack_b", "pack_b", "Pack B")
    }

    /** V2-151, the style's own pack, on the steps of the sounds. */
    @Test
    fun deletingTheStylesPackAsksFirst() {
        packs = PacksUi(installed = listOf(PackManifest("techno", "Techno")))
        ui = at(wizard("techno")) { it is StarterWizard.Step.Drum }
        show()
        checkAsked("wizard_delete_pack", "techno", "Techno")
    }

    private fun checkAsked(button: String, id: String, name: String) {
        tap(button)
        assertEquals("deleted without a word", emptyList<String>(), deleted)
        assertTrue("the window names the pack: ${wordsIn("wizard_delete_ask")}", wordsIn("wizard_delete_ask").any { "« $name »" in it })
        compose.onNodeWithTag("wizard_delete_stay").performClick()
        compose.waitForIdle()
        assertEquals("« Annuler » keeps it", emptyList<String>(), deleted)
        assertFalse(shown("wizard_delete_confirm"))
        tap(button)
        compose.onNodeWithTag("wizard_delete_confirm").performClick()
        compose.waitForIdle()
        assertEquals(listOf(id), deleted)
        assertFalse("the window goes", shown("wizard_delete_confirm"))
    }

    private val acidStyle = StarterWizard.STYLES.first { it.melody.acid != null }
    private val plainStyle = StarterWizard.STYLES.first { it.melody.acid == null }

    /** V2-038: « Je choisis « Pas de mélodie » dans un style acide : l'appli dit que la ligne acide part aussi. » */
    @Test
    fun noMelodyInAnAcidStyleSaysTheAcidLineGoesToo() {
        ui = at(wizard(acidStyle.id)) { it == StarterWizard.Step.Mood }
        show()
        compose.onNodeWithTag("wizard_mood_none").performScrollTo()
        assertTrue("the choice does not say it: ${wordsIn("wizard_mood_none")}", wordsIn("wizard_mood_none").any { "acide" in it })
    }

    @Test
    fun theSummaryWithoutAMelodySaysTheAcidLineIsNotThere() {
        ui = wizard(acidStyle.id) { setMood(null) }.let { it.copy(step = it.lastStep) }
        show()
        assertTrue("the summary does not say it: ${wordsIn("wizard_summary")}", wordsIn("wizard_summary").any { "acide" in it })
    }

    /** V2-038's control: a style without an acid line does not speak of one. */
    @Test
    fun aStyleWithoutAcidSaysNothingOfIt() {
        ui = at(wizard(plainStyle.id) { setMood(null) }) { it == StarterWizard.Step.Mood }
        show()
        assertFalse(wordsIn("wizard_mood_none").any { "acide" in it })
        ui = ui.copy(step = ui.lastStep)
        compose.waitForIdle()
        assertFalse(wordsIn("wizard_summary").any { "acide" in it })
    }

    private val technos = StarterWizard.stylesOf("Techno")

    /** V2-122: « Je ferme la famille de styles : l'extrait qui jouait s'arrête. » */
    @Test
    fun foldingAFamilyStopsItsExcerpt() {
        show()
        tap("wizard_family_Techno")
        tap("wizard_style_listen_${technos.first().id}")
        assertEquals(SoundRef.StyleDemo(technos.first().id), playing)
        tap("wizard_family_Techno")
        assertEquals("it still plays, its ■ out of sight", null, playing)
    }

    @Test
    fun foldingAFamilyStopsAnExcerptBeingPrepared() {
        show()
        tap("wizard_family_Techno")
        preparing = SoundRef.StyleDemo(technos.first().id)
        compose.waitForIdle()
        tap("wizard_family_Techno")
        assertEquals("it would start with its ■ out of sight", null, preparing)
        assertEquals(null, playing)
    }

    /** One excerpt still plays while the next is being prepared: the fold stops both, and starts neither again. */
    @Test
    fun foldingAFamilyStopsTheExcerptAndTheOneBeingPrepared() {
        show()
        tap("wizard_family_Techno")
        playing = SoundRef.StyleDemo(technos[0].id)
        preparing = SoundRef.StyleDemo(technos[1].id)
        compose.waitForIdle()
        tap("wizard_family_Techno")
        assertEquals("the fold started an excerpt", null, playing)
        assertEquals(null, preparing)
    }

    /** V2-122's controls: another family folded or opened leaves the excerpt; so does a style still in view in another family. */
    @Test
    fun anotherFamilyFoldedLeavesTheExcerpt() {
        SettingsStore.update(app) { it.copy(simpleMode = true) }
        show()
        tap("wizard_family_Techno")
        tap("wizard_family_House")
        tap("wizard_style_listen_${technos.first().id}")
        tap("wizard_family_House")
        assertEquals(SoundRef.StyleDemo(technos.first().id), playing)
        // A calm style stands under « Calme » and under its own family.
        val calm = StarterWizard.calmStyles().first()
        tap("wizard_family_Techno")
        assertEquals(null, playing)
        tap("wizard_family_calm")
        tap("wizard_family_${calm.family}")
        playing = SoundRef.StyleDemo(calm.id)
        compose.waitForIdle()
        tap("wizard_family_calm")
        assertEquals("its ■ is still in view", SoundRef.StyleDemo(calm.id), playing)
        tap("wizard_family_${calm.family}")
        assertEquals(null, playing)
    }
}
