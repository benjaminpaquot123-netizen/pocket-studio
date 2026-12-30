package com.pocketstudio.app.onboarding

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.PartRow
import com.pocketstudio.app.library.WizardActions
import com.pocketstudio.app.library.WizardRow
import com.pocketstudio.app.library.WizardScreen
import com.pocketstudio.app.library.WizardUi
import com.pocketstudio.app.library.soundCategories
import com.pocketstudio.app.projects.ProjectStarter
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.ProjectsScreen
import com.pocketstudio.app.projects.ProjectsUi
import com.pocketstudio.app.projects.StarterGroup
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.AppTab
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import androidx.compose.ui.test.onRoot
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class OnboardingUiTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theWelcomeOffersTheThreeWaysToStart() {
        val chosen = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                WelcomeScreen(WelcomeActions(guided = { chosen += "guided" }, demo = { chosen += "demo" }, empty = { chosen += "empty" }, later = { chosen += "later" }))
            }
        }
        // The mode is no longer chosen beforehand on the welcome: each way to start asks it (FirstLaunch).
        compose.onNodeWithTag("welcome_mode").assertDoesNotExist()
        compose.onNodeWithText("Fais-moi un morceau").assertExists()
        compose.onNodeWithTag("welcome_guided").performClick()
        compose.onNodeWithTag("welcome_demo").performClick()
        compose.onNodeWithTag("welcome_empty").performClick()
        compose.onNodeWithTag("welcome_later").performScrollTo().performClick()
        assertEquals(listOf("guided", "demo", "empty", "later"), chosen)
    }

    @Test
    fun theFirstLaunchShowsOnlyWhenAsked() {
        compose.setContent { PocketStudioTheme { FirstLaunch(show = false, actions = WelcomeActions(), playDemo = {}) } }
        compose.onNodeWithTag("welcome").assertDoesNotExist()
        compose.onNodeWithTag("demo_ready").assertDoesNotExist()
    }

    @Test
    fun newProjectChoicesAreGroupedUnderHeadings() {
        var wizard = 0
        val created = mutableListOf<Int>()
        val quick = mutableListOf<String>()
        val custom = mutableListOf<String>()
        val previewed = mutableListOf<Int>()
        val starters = listOf(
            ProjectStarter("Rythme de départ", "Un rythme", "starter", StarterGroup.Style),
            ProjectStarter("Acid house", "Démo", "demo_0", StarterGroup.Demo),
            ProjectStarter("Projet vide", "Vierge", "empty", StarterGroup.Empty),
        )
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(
                    ProjectsUi(loading = false), "p-0", starters,
                    ProjectsActions(wizard = { wizard++ }, create = { created += it }, quickStyle = { quick += it }, customStyle = { custom += it }, previewDemo = { previewed += it }),
                )
            }
        }
        // The guided song is the main button of the list.
        compose.onNodeWithTag("project_wizard").performClick()
        assertEquals(1, wizard)
        compose.onNodeWithTag("project_new").performClick()
        // Three big choices; the rest waits folded under « Autres façons de commencer ».
        listOf("start_learn", "starter_wizard", "start_empty").forEach { compose.onNodeWithTag(it).assertExists() }
        compose.onNodeWithText("PARTIR D'UN STYLE").assertDoesNotExist()
        compose.onNodeWithTag("start_others").performClick()
        for (heading in listOf("PARTIR D'UN STYLE", "ÉCOUTER UNE DÉMO")) compose.onNodeWithText(heading).assertExists()
        // Every family is folded at first (no style on screen); one touch opens one.
        StarterWizard.STYLES.forEach { compose.onNodeWithTag("quick_style_${it.id}").assertDoesNotExist() }
        StarterWizard.FAMILIES.forEach { compose.onNodeWithTag("quick_family_$it").assertExists() }
        compose.onNodeWithTag("quick_family_Techno").performScrollTo().performClick()
        compose.onNodeWithTag("quick_family_House").performScrollTo().performClick()
        compose.waitForIdle()
        StarterWizard.STYLES.filter { it.family == "Techno" || it.family == "House" }.forEach { compose.onNodeWithTag("quick_style_${it.id}").assertExists() }
        compose.onNodeWithTag("quick_style_trap").assertDoesNotExist()  // Hip-hop still folded
        compose.onNodeWithTag("quick_style_techno").performScrollTo().performClick()
        // « Simple ou Pro ? » first (owner, 2026-10-29): nothing made before a mode is touched.
        compose.onNodeWithTag("mode_step").assertExists()
        assertTrue(quick.isEmpty())
        compose.onNodeWithTag("mode_card_pro").performClick()
        // Benjamin's answer 3A (tour 5, chantier 5): the next song takes that choice without asking.
        compose.onNodeWithTag("quick_style_house").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("mode_step").assertDoesNotExist()
        assertEquals(listOf("techno", "house"), quick)
        // A folded family opens with one touch; « Personnaliser pas à pas » opens the assistant on that style.
        compose.onNodeWithTag("quick_family_Hip-hop").performScrollTo().performClick()
        compose.onNodeWithTag("quick_custom_trap").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf("trap"), custom)
        // An open family closes the same way.
        compose.onNodeWithTag("quick_family_Techno").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("quick_style_techno").assertDoesNotExist()
        compose.onNodeWithTag("quick_style_house").assertExists()
        // The other starters still there; the old one-scene genres are gone.
        compose.onNodeWithTag("starter_starter").assertExists()
        compose.onNodeWithTag("starter_genre_0").assertDoesNotExist()
        // A demo's play button only previews it, no project is created (lot F25, DIALOG-33: the card itself opens the
        // demo as a song, see F25NewSongTest).
        compose.onNodeWithTag("starter_demo_0").assertExists()
        compose.onNodeWithTag("demo_play_0").performScrollTo().performClick()
        assertEquals(listOf(0), previewed)
        assertTrue(created.isEmpty())
        // « Je pars de zéro » makes the empty project, in the mode chosen before (3A).
        compose.onNodeWithTag("start_empty").performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(2), created)
    }

    @Test
    fun aStyleSongBeingPreparedIsShownAndTheOtherChoicesWait() {
        val quick = mutableListOf<String>()
        var dismissed = 0
        var state by androidx.compose.runtime.mutableStateOf(com.pocketstudio.app.library.QuickUi(creating = "house"))
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(
                    ProjectsUi(loading = false), "p-0", emptyList(),
                    ProjectsActions(quickStyle = { quick += it }, dismissQuickError = { dismissed++ }), quick = state,
                )
            }
        }
        compose.onNodeWithTag("project_new").performClick()
        compose.onNodeWithTag("quick_preparing", useUnmergedTree = true).assertExists()
        compose.onNodeWithText("Préparation du morceau…", substring = true).assertExists()
        compose.onNodeWithTag("quick_family_Techno").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("quick_style_techno").performScrollTo().performClick()
        assertTrue(quick.isEmpty())
        // A failure is said in plain words, and the styles can be touched again.
        state = com.pocketstudio.app.library.QuickUi(error = "Le morceau n'a pas pu être préparé (son illisible : Kick).")
        compose.onNodeWithTag("quick_preparing").assertDoesNotExist()
        compose.onNodeWithTag("quick_error").assertTextEquals("Le morceau n'a pas pu être préparé (son illisible : Kick).").performClick()
        assertEquals(1, dismissed)
        compose.onNodeWithTag("quick_style_techno").performScrollTo().performClick()
        compose.onNodeWithTag("mode_card_pro").performClick()
        assertEquals(listOf("techno"), quick)
    }

    @Test
    fun theSummaryShowsTheThreeSectionsAndTheSong() {
        val style = StarterWizard.style("pop")!!
        val rows = style.lines.associate { l ->
            val cats = soundCategories(l.role, style.id, emptyList())
            l.role to WizardRow(true, cats.first().id, cats.first().options.first())
        }
        val parts = StarterWizard.Part.entries.associateWith { PartRow(true, StarterWizard.soundsFor(it, style).first()) }
        val ui = WizardUi(true, 0, style.id, rows, StarterWizard.Mood.Happy, parts)
        compose.setContent {
            PocketStudioTheme { WizardScreen(ui.copy(step = ui.lastStep), PacksUi(IndexState.Unavailable), null, WizardActions()) }
        }
        compose.onNodeWithText("Intro · le début, en douceur").assertExists()
        compose.onNodeWithText("Couplet · le groove, avec la basse").assertExists()
        compose.onNodeWithText("Refrain · tout le monde joue").assertExists()
        compose.onNodeWithText("Intro → Couplet → Pré-refrain → Refrain → Post-refrain → Couplet → Pré-refrain → Refrain → Pont → Refrain → Fin", substring = true).assertExists()
    }

    @Test
    fun clubMusicShowsItsFourSectionsWithTheBreak() {
        val style = StarterWizard.style("house")!!
        val rows = style.lines.associate { l ->
            val cats = soundCategories(l.role, style.id, emptyList())
            l.role to WizardRow(true, cats.first().id, cats.first().options.first())
        }
        val parts = StarterWizard.Part.entries.associateWith { PartRow(true, StarterWizard.soundsFor(it, style).first()) }
        val ui = WizardUi(true, 0, style.id, rows, StarterWizard.Mood.Happy, parts)
        compose.setContent {
            PocketStudioTheme { WizardScreen(ui.copy(step = ui.lastStep), PacksUi(IndexState.Unavailable), null, WizardActions()) }
        }
        compose.onNodeWithText("Quatre briques", substring = true, ignoreCase = true).assertExists()
        compose.onNodeWithText("Intro · la batterie pour démarrer").assertExists()
        compose.onNodeWithText("Break · une pause sans kick ni basse").assertExists()
        // P-04, V2-408 « Le plan de mon morceau est celui du résumé. »: the song plays its Intro again before its « Fin ».
        compose.onNodeWithText("Intro → Groove → Montée → Drop → Break → Montée → Drop → Intro → Fin", substring = true).assertExists()
    }

    @Test
    fun eachLineSaysWhichSectionsItPlaysIn() {
        val style = StarterWizard.style("house")!!
        val rows = style.lines.associate { l ->
            val cats = soundCategories(l.role, style.id, emptyList())
            l.role to WizardRow(true, cats.first().id, cats.first().options.first())
        }
        val ui = WizardUi(true, 2, style.id, rows, null, emptyMap())  // step 2: the kick
        compose.setContent { PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        // House is club music: the kick plays everywhere but in the Break.
        compose.onNodeWithText("Joue dans Intro, Groove et Drop").assertExists()
    }
    private fun houseUi(step: Int): WizardUi {
        val style = StarterWizard.style("house")!!
        val rows = style.lines.associate { l ->
            val cats = soundCategories(l.role, style.id, emptyList())
            l.role to WizardRow(true, cats.first().id, cats.first().options.first())
        }
        val parts = StarterWizard.Part.entries.associateWith { PartRow(true, StarterWizard.soundsFor(it, style).first()) }
        return WizardUi(true, step, style.id, rows, StarterWizard.Mood.Happy, parts)
    }

    @Test
    fun theAssistantCanCreateTheSongFromTheSecondStep() {
        var created = 0
        var ui by androidx.compose.runtime.mutableStateOf(houseUi(1))
        compose.setContent { PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions(create = { created++ })) } }
        // Benjamin (2026-11-04): never next to « Suivant » (one slip made the whole song): at the step's top.
        val now = compose.onNodeWithTag("wizard_create_now").fetchSemanticsNode().boundsInRoot
        val next = compose.onNodeWithTag("wizard_next").fetchSemanticsNode().boundsInRoot
        val gapDp = (next.top - now.bottom) / compose.onRoot().fetchSemanticsNode().layoutInfo.density.density
        assertTrue("« Créer tout de suite » only ${gapDp} dp above « Suivant »", gapDp >= 120f)
        compose.onNodeWithTag("wizard_create_now").assertTextEquals("Créer tout de suite avec les choix conseillés").performClick()
        assertEquals(1, created)
        compose.onNodeWithText("Étape 2 sur ${ui.lastStep + 1} · House").assertExists()
        // On the summary, « Créer le morceau » is the button: no shortcut twice.
        ui = ui.copy(step = ui.lastStep)
        compose.onNodeWithTag("wizard_create_now").assertDoesNotExist()
        compose.onNodeWithTag("wizard_create").assertExists()
        // No style yet: nothing to create.
        ui = WizardUi(open = true)
        compose.onNodeWithTag("wizard_create_now").assertDoesNotExist()
        // Lot 2: no « sur 13 » before the style (the count is the style's).
        compose.onNodeWithText("Étape 1 : choisis un style").assertExists()
        compose.onNodeWithText("Étape 1 sur", substring = true).assertDoesNotExist()
    }

    /** Lot 2: « Gamme Fa phrygienne · accords i–i–i–II » only for whoever asks for it. */
    @Test
    fun theMoodsScaleAndChordsAreForTheCurious() {
        val ui = houseUi(1)
        assertEquals(StarterWizard.Step.Mood, ui.current)
        compose.setContent { PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions()) } }
        compose.onNodeWithTag("wizard_mood_theory", useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithText("Gamme", substring = true, useUnmergedTree = true).assertDoesNotExist()
        compose.onNodeWithTag("wizard_mood_details").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_mood_theory", useUnmergedTree = true).assertExists()
    }

    /**
     * T18-02, V2-026, in place of « from the third step on » (closingTheAssistantAsksFromTheThirdStep): « Je touche ✕ après
     * avoir choisi un style : l'appli demande avant de perdre mes choix. »
     */
    @Test
    fun closingTheAssistantAsksOnceAStyleIsChosen() {
        var closed = 0
        var ui by androidx.compose.runtime.mutableStateOf(WizardUi(open = true))
        compose.setContent { PocketStudioTheme { WizardScreen(ui, PacksUi(IndexState.Unavailable), null, WizardActions(close = { closed++ })) } }
        // No style yet: nothing to lose, it closes at once.
        compose.onNodeWithTag("wizard_close").performClick()
        assertEquals(1, closed)
        ui = houseUi(1)
        compose.onNodeWithTag("wizard_close").performClick()
        assertEquals(1, closed)
        compose.onNodeWithText("Quitter sans créer le morceau ?").assertExists()
        compose.onNodeWithText("Continuer").performClick()
        assertEquals(1, closed)
        compose.onNodeWithTag("wizard_close").performClick()
        compose.onNodeWithTag("wizard_close_confirm").performClick()
        assertEquals(2, closed)
    }

    @Test
    fun eachStyleCanBeHeardBeforeChoosingIt() {
        val heard = mutableListOf<com.pocketstudio.app.library.SoundRef>()
        val chosen = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                WizardScreen(WizardUi(open = true), PacksUi(IndexState.Unavailable), null, WizardActions(preview = { heard += it }, chooseStyle = { chosen += it }))
            }
        }
        compose.onNodeWithTag("wizard_family_House").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("wizard_style_listen_house").performScrollTo().performClick()
        assertEquals(listOf<com.pocketstudio.app.library.SoundRef>(com.pocketstudio.app.library.SoundRef.StyleDemo("house")), heard)
        // Listening does not choose, nor does a touch on the card: it opens it to be read.
        assertEquals(emptyList<String>(), chosen)
        compose.onNodeWithTag("wizard_style_choose_house").assertDoesNotExist()
        compose.onNodeWithTag("wizard_style_house").performClick()
        assertEquals(emptyList<String>(), chosen)
        // Opened: every reference, and the button that chooses.
        StarterWizard.style("house")!!.references.forEach { compose.onNodeWithText("• $it").assertExists() }
        compose.onNodeWithTag("wizard_style_choose_house").performScrollTo().performClick()
        assertEquals(listOf("house"), chosen)
    }

    @Test
    fun theStylesComeByFamilyInBenjaminsOrder() {
        compose.setContent {
            PocketStudioTheme { WizardScreen(WizardUi(open = true), PacksUi(IndexState.Unavailable), null, WizardActions()) }
        }
        // Every family is folded until touched.
        StarterWizard.STYLES.forEach { s -> compose.onNodeWithTag("wizard_style_${s.id}").assertDoesNotExist() }
        compose.onNodeWithTag("wizard_family_Techno").performScrollTo().performClick()
        compose.onNodeWithTag("wizard_family_House").performScrollTo().performClick()
        compose.waitForIdle()
        StarterWizard.STYLES.filter { it.family == "Techno" || it.family == "House" }.forEach { compose.onNodeWithTag("wizard_style_${it.id}").assertExists() }
        compose.onNodeWithTag("wizard_family_Hip-hop").performScrollTo().performClick()
        compose.waitForIdle()
        StarterWizard.stylesOf("Hip-hop").forEach { compose.onNodeWithTag("wizard_style_${it.id}").assertExists() }
        compose.onNodeWithTag("wizard_family_Techno").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("wizard_style_techno").assertDoesNotExist()
        compose.onNodeWithTag("wizard_style_house").assertExists()
    }

    @Test
    fun aPartTheRecipeLeavesOutSaysSoAndTheLeadIsNoArpeggioWhenItIsARiff() {
        val trap = StarterWizard.style("trap")!!
        assertTrue(trap.melody.leadPattern.isNotBlank())
        val riff = com.pocketstudio.app.library.partNotes(trap, StarterWizard.Part.Lead).joinToString()
        assertFalse(riff, riff.contains("arpégiateur"))
        val riddim = StarterWizard.style("riddim")!!
        assertTrue(riddim.melody.leadPattern.isBlank())
        assertTrue(com.pocketstudio.app.library.partNotes(riddim, StarterWizard.Part.Lead).joinToString().contains("arpégiateur"))
        // A recipe's own word and its signature are said.
        val signed = trap.copy(melody = trap.melody.copy(signature = StarterWizard.Part.Lead, tips = mapOf(StarterWizard.Part.Lead to "La cloche qui tourne.")))
        assertEquals(listOf("En Trap : la cloche qui tourne.", "C'est le son qui fait le style : il joue dans toutes les parties."),
            com.pocketstudio.app.library.partNotes(signed, StarterWizard.Part.Lead))
    }
}
