package com.pocketstudio.app.library

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.StarterWizard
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
import org.robolectric.annotation.Config

/**
 * Lot C18T-32, the assistant « Fais-moi un morceau » on a phone: V1-106 (a style by its name), V1-033 and V1-139 (nothing
 * moves under the finger), V1-163 (a failed ▶ said where it is touched), V1-142 (back to my style), V1-141 (no hole under
 * the title), V1-162 (one length, one duration) and V1-181 (one pair of quotes).
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t32AssistantTest {
    @get:Rule
    val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val jumpUp = StarterWizard.style("jump_up")!!
    private val index = PackIndex(jumpUp.packs.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_200_000, 60) })
    private var packs by mutableStateOf(PacksUi())

    @After
    fun plain() {
        SettingsStore.update(app) { it.copy(simpleMode = false) }
        I18n.lang = Lang.FR
    }

    private fun show(vm: SoundLibraryViewModel, cancel: (String) -> Unit = {}) {
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) {
                PocketStudioTheme {
                    WizardScreen(ui, packs, null, WizardActions(chooseStyle = { vm.chooseStyle(it); vm.stopPreview() }, next = vm::next, back = vm::back, cancelDownload = cancel))
                }
            }
        }
        compose.waitForIdle()
    }

    private fun vm(style: String? = null) = SoundLibraryViewModel(app).apply { openWizard(); style?.let { chooseStyle(it) }; stopPreview() }
    private fun top(tag: String): Dp = compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot().top
    private fun count(tag: String) = compose.onAllNodes(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().size

    /** The search, opened by its button at the top. */
    private fun search(): androidx.compose.ui.test.SemanticsNodeInteraction {
        compose.onNodeWithTag("wizard_style_search_open").assertIsDisplayed().performClick()
        compose.waitForIdle()
        return compose.onNodeWithTag("wizard_style_search").assertIsDisplayed()
    }

    /** V1-106, very large text: the search is on the screen, and the first family too, as before there was a search. */
    @Test
    @Config(qualifiers = "w411dp-h891dp-xhdpi")
    fun inVeryLargeTextTheSearchPushesNoFamilyOffTheScreen() {
        org.robolectric.RuntimeEnvironment.setFontScale(2f)
        SettingsStore.update(app) { it.copy(simpleMode = true) }
        show(vm())
        val page = compose.onNodeWithTag("wizard").getUnclippedBoundsInRoot().bottom
        val family = compose.onNodeWithTag("wizard_family_Techno").getUnclippedBoundsInRoot().bottom
        assertTrue("the first family ends at $family on a page of $page", family <= page)
        search().assert(androidx.compose.ui.test.isFocused())
    }

    /** V1-106. */
    @Test
    fun aStyleIsFoundByItsNameWithoutOpeningAFamily() {
        show(vm())
        assertEquals("control: every family is folded", 0, count("wizard_style_jump_up"))
        search().performTextInput("JUMP")
        compose.onNodeWithTag("wizard_style_jump_up").assertExists()
        assertEquals("the families give way to what was found", 0, count("wizard_family_Techno"))
        compose.onNodeWithTag("wizard_style_jump_up").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_style_choose_jump_up").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_mood_dark").assertExists()
    }

    /** V1-106: the phone's « Retour » closes the search, not the whole assistant. */
    @Test
    fun theBackGestureClosesTheSearchOnly() {
        lateinit var back: androidx.activity.OnBackPressedDispatcher
        var left = 0
        compose.setContent {
            back = androidx.activity.compose.LocalOnBackPressedDispatcherOwner.current!!.onBackPressedDispatcher
            androidx.activity.compose.BackHandler { left++ }
            CompositionLocalProvider(LocalFoldStore provides remember { MemoryFoldStore() }) {
                PocketStudioTheme { WizardScreen(vm().wizard.collectAsState().value, packs, null, WizardActions()) }
            }
        }
        search()
        compose.runOnUiThread { back.onBackPressed() }
        compose.waitForIdle()
        assertEquals("the assistant stays", 0, left)
        assertEquals("the search is closed", 0, count("wizard_style_search"))
        compose.runOnUiThread { back.onBackPressed() }
        assertEquals("then « Retour » is the assistant's again", 1, left)
    }

    /** V1-106: nothing found is said, and the search goes with one touch. */
    @Test
    fun aNameThatIsNoStyleIsSaid() {
        show(vm())
        search().performTextInput("zzzz")
        compose.onNode(hasText("Aucun style ne correspond.")).assertExists()
        compose.onNodeWithTag("wizard_style_search_clear").performClick()
        compose.onNodeWithTag("wizard_family_Techno").assertExists()
        assertEquals("the search is closed", 0, count("wizard_style_search"))
    }

    /** V1-033: the card of the style's sounds comes later than the page. */
    @Test
    fun theMoodsStayPutWhenTheStylesSoundsArrive() {
        packs = PacksUi(IndexState.Loading)
        show(vm(jumpUp.id))
        val before = StarterWizard.Mood.entries.associateWith { top("wizard_mood_${it.id}") }
        packs = PacksUi(IndexState.Ready(index))
        compose.waitForIdle()
        assertEquals("control: the card is here", 1, count("wizard_style_packs"))
        assertEquals(before, StarterWizard.Mood.entries.associateWith { top("wizard_mood_${it.id}") })
    }

    /** V1-163: seen at once on the page touched, however far it was scrolled, and nothing moves for it. */
    @Test
    fun aFailedPreviewIsSaidUnderTheFingersPage() {
        show(vm(jumpUp.id))
        val last = StarterWizard.Mood.entries.last()
        compose.onNodeWithTag("wizard_mood_listen_${last.id}").performScrollTo()
        val before = top("wizard_mood_listen_${last.id}")
        packs = packs.copy(message = "Cette écoute n'a pas pu être préparée : réessaie dans un instant.")
        compose.waitForIdle()
        compose.onNodeWithTag("wizard_mood_message").assertIsDisplayed()
        assertEquals("the page does not move for it", before, top("wizard_mood_listen_${last.id}"))
    }

    /** V1-163: a drum's step says it too. */
    @Test
    fun aFailedPreviewIsSaidOnADrumsPage() {
        val vm = vm(jumpUp.id)
        vm.next()
        packs = PacksUi(message = "Cette écoute n'a pas pu être préparée : réessaie dans un instant.")
        show(vm)
        compose.onNodeWithTag("wizard_message").assertIsDisplayed()
        assertEquals("said once", 1, compose.onAllNodes(hasText(packs.message!!)).fetchSemanticsNodes().size)
    }

    /** V1-142: chosen in « Calme », found again in « Calme », on the screen. */
    @Test
    fun backAtTheStylesMyStyleIsInTheGroupIChoseItInAndInSight() {
        SettingsStore.update(app) { it.copy(simpleMode = true) }
        val calm = StarterWizard.calmStyles().last()
        show(vm())
        compose.onNodeWithTag("wizard_family_calm").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_style_${calm.id}").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_style_choose_${calm.id}").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_back").performClick()
        compose.waitForIdle()
        assertEquals("ouvert", state("wizard_family_calm"))
        if (calm.family != StarterWizard.CALM_FAMILY) assertEquals("fermé", state("wizard_family_${calm.family}"))
        compose.onNodeWithTag("wizard_style_${calm.id}").assertIsDisplayed()
        compose.onNodeWithTag("wizard_style_choose_${calm.id}", useUnmergedTree = true).assertIsDisplayed()
    }

    /** V1-142: also the last style of a long family. */
    @Test
    fun backAtTheStylesTheLastStyleOfAFamilyIsInSight() {
        val style = StarterWizard.stylesOf("Bass music").last()
        show(vm(style.id))
        compose.onNodeWithTag("wizard_back").performClick()
        compose.waitForIdle()
        assertEquals("ouvert", state("wizard_family_Bass music"))
        compose.onNodeWithTag("wizard_style_${style.id}").assertIsDisplayed()
        compose.onNodeWithTag("wizard_style_choose_${style.id}", useUnmergedTree = true).assertIsDisplayed()
    }

    private fun state(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** V1-141. */
    @Test
    fun theTextFollowsTheTitleClosely() {
        show(vm())
        val title = compose.onNodeWithTag("wizard_step", useUnmergedTree = true).getUnclippedBoundsInRoot().bottom
        val text = compose.onNode(hasText("Choisis un style", substring = true) and hasText("Touche une carte", substring = true)).getUnclippedBoundsInRoot().top
        assertTrue("a hole of ${text - title} under the title", text - title <= 40.dp)
        val words = compose.onNode(hasText("Choisis un style", substring = true) and hasText("Touche une carte", substring = true)).getUnclippedBoundsInRoot()
        val search = compose.onNodeWithTag("wizard_style_search_open").getUnclippedBoundsInRoot().top
        assertTrue("words and space take ${search - words.top}", search - words.top <= 190.dp)
    }

    /** V1-139: « Annuler », then nothing to choose comes under the finger; nor when the download ends by itself. */
    @Test
    fun cancellingADownloadPutsNoOtherChoiceUnderTheFinger() {
        packs = PacksUi(IndexState.Ready(index), downloading = jumpUp.packs.associateWith { 0.4f })
        show(vm(jumpUp.id), cancel = { packs = packs.copy(downloading = emptyMap()) })
        compose.onNodeWithTag("wizard_style_packs_cancel").performScrollTo()
        val finger = compose.onNodeWithTag("wizard_style_packs_cancel").getUnclippedBoundsInRoot().let { (it.top + it.bottom) / 2 }
        val moods = StarterWizard.Mood.entries.associateWith { top("wizard_mood_${it.id}") }
        compose.onNodeWithTag("wizard_style_packs_cancel").performClick()
        compose.waitForIdle()
        assertEquals("control: stopped", 0, count("wizard_style_packs_cancel"))
        assertEquals("the page moved", moods, StarterWizard.Mood.entries.associateWith { top("wizard_mood_${it.id}") })
        val under = compose.onAllNodes(androidx.compose.ui.test.hasClickAction()).fetchSemanticsNodes()
            .filter { with(compose.density) { it.boundsInRoot.top.toDp() <= finger && it.boundsInRoot.bottom.toDp() >= finger } }
            .map { it.config.getOrNull(SemanticsProperties.TestTag) ?: it.config.getOrNull(SemanticsProperties.Text)?.joinToString() }
        assertEquals("under the finger that was on « Annuler »", emptyList<String?>(), under)
    }

    /** V1-139: the last pack arrives as the finger goes to « Annuler »: the page stays where it is on a drum's step too. */
    @Test
    fun aDownloadThatEndsMovesNothing() {
        packs = PacksUi(IndexState.Ready(index), downloading = jumpUp.packs.associateWith { 0.4f })
        val vm = vm(jumpUp.id)
        vm.next()
        show(vm)
        val role = jumpUp.lines.first().role
        compose.onNodeWithTag("wizard_style_packs_cancel").performScrollTo()
        val before = top("wizard_line_${role.id}")
        packs = PacksUi(IndexState.Ready(index), jumpUp.packs.map { PackManifest(it, "Pack $it") }, readyNote = "C'est prêt : le pack « Drum & bass » est sur ton téléphone.")
        compose.waitForIdle()
        assertEquals("control: the card is gone", 0, count("wizard_style_packs"))
        assertEquals("the page moved", before, top("wizard_line_${role.id}"))
    }

    /** V1-162. */
    @Test
    fun oneLengthSaysOneDuration() {
        val vm = vm("retro_techno")
        show(vm)
        listOf({ vm.setShort(true) }, { vm.setMedium() }, { vm.setShort(false) }).forEach { choose ->
            choose()
            compose.waitForIdle()
            val said = texts().filter { it.contains("minute") || it.contains(" min") }
            val lengths = said.flatMap { Regex("environ \\d+ minutes?").findAll(it).map { m -> m.value } }.distinct()
            assertTrue("a round length written next to the exact one: $said", lengths.isEmpty())
        }
    }

    private fun texts() = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }

    /** V1-181: a sound named « Go! » is listened to with one pair of quotes, in every language. */
    @Test
    fun aSoundsNameHasOnePairOfQuotes() {
        val vm = vm(jumpUp.id)
        vm.next()
        val line = jumpUp.lines.first()
        var name by mutableStateOf("« Go! »")
        compose.setContent {
            val ui by vm.wizard.collectAsState()
            val row = ui.rows.getValue(line.role)
            val shown = ui.copy(rows = ui.rows + (line.role to row.copy(enabled = true, sound = row.sound!!.copy(name = name))))
            PocketStudioTheme { WizardScreen(shown, packs, null, WizardActions()) }
        }
        listOf(
            "« Go! »" to "Go!", "\u201CGo!\u201D" to "Go!", "\u300CGo!\u300D" to "Go!", "«\u00A0Go!\u00A0»" to "Go!",
            "Guitare « Nuit »" to "Guitare Nuit", "\"A\" et \"B\"" to "A et B", "Kick 12\"" to "Kick 12\"", "L\u2019été" to "L\u2019été",
        ).forEach { (quoted, bare) ->
            name = quoted
            compose.waitForIdle()
            val said = compose.onNodeWithTag("wizard_line_listen", useUnmergedTree = true).fetchSemanticsNode().let { n ->
                (listOf(n) + n.children).firstNotNullOf { it.config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull() }
            }
            assertTrue(said, said.contains("« $bare »"))
            assertEquals("the quotes of: $said", 2, said.count { it in "«»\u201C\u201D\u300C\u300D" })
        }
    }
}
