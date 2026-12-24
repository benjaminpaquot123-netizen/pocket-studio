package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot C18T-34, « Mes projets ».
 * V1-070: « J'ouvre mes projets : la liste occupe au moins la moitié de l'écran. »
 * V1-015: « Je touche le message « Copie faite » : la copie s'ouvre. »
 * V1-010: « Je touche « Dupliquer » : la copie est visible à l'écran et un message la nomme. »
 * V1-102: « Je touche « Restaurer » : un message dit que le morceau est revenu, et sa carte apparaît à l'écran. »
 * V1-155: « Je supprime un morceau : le message dit qu'il est à la corbeille, et un bouton propose de le remettre. »
 * V1-195: « Je supprime un morceau : le message se lit jusqu'à « corbeille (30 jours) ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t34ProjectsTest {
    @get:Rule val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()
    private val opened = mutableListOf<String>()

    @After fun back() { CurrentProject.set(app, com.pocketstudio.app.rhythm.RhythmViewModel.PROJECT_ID) }

    private fun within(ms: Long = 15_000, condition: () -> Boolean): Boolean {
        val until = System.currentTimeMillis() + ms
        while (!condition()) {
            if (System.currentTimeMillis() >= until) return false
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        return true
    }

    private fun song(name: String) = projectCatalog(app).create(Project(name = name, tempoBpm = 123.0))
    private fun card(id: String, name: String) = ProjectInfo(id, name, 1_800_000_000_000L, 124.0, 8, 1, false)

    private fun shown(ui: ProjectsUi, actions: ProjectsActions = ProjectsActions(open = { opened += it.id })) {
        compose.setContent { PocketStudioTheme { ProjectsScreen(ui, "z", emptyList(), actions, 1_800_000_000_000L) } }
        compose.waitForIdle()
    }

    /** « Mes projets » on the real view model, a dozen songs in the list. */
    private fun live(): ProjectsViewModel {
        val vm = ProjectsViewModel(app)
        assertTrue(within { !vm.state.value.loading && !vm.state.value.busy })
        compose.setContent {
            val ui by vm.state.collectAsState()
            PocketStudioTheme {
                ProjectsScreen(ui, "z", emptyList(), ProjectsActions(open = { opened += it.id }, dismissMessage = vm::dismissMessage), System.currentTimeMillis())
            }
        }
        compose.waitForIdle()
        return vm
    }

    private fun halfForTheList(ui: ProjectsUi) {
        shown(ui)
        val list = compose.onNode(hasScrollToIndexAction()).fetchSemanticsNode().boundsInRoot
        val screen = compose.onRoot().fetchSemanticsNode().size.height
        // The phone's own bars (about 72 dp) are not in this drawing.
        val whole = screen + 72 * app.resources.displayMetrics.density
        assertTrue("the list has ${list.height} of $whole", list.height >= whole / 2)
    }

    /** Two damaged songs brought back from their copies, sounds lost: said until read on the page, once, the sounds in one sentence. */
    @Test
    fun theSongsBroughtBackAreSaidUntilReadOnThePage() {
        val store = com.pocketstudio.model.ProjectStore(java.io.File(app.filesDir, "projects"), backup = backupMirrors(app))
        for (id in listOf("p-nuit", "p-soir")) {
            store.save(id, Project(name = id.drop(2), audioTracks = listOf(com.pocketstudio.model.AudioTrack(id = 0, name = "Voix", clip = com.pocketstudio.model.AudioClip(file = "perdu.wav", name = "Voix", seconds = 1.0)))))
            for (f in listOf(com.pocketstudio.model.ProjectStore.MAIN, com.pocketstudio.model.ProjectStore.BACKUP)) java.io.File(store.folder(id), f).writeText("{")
        }
        fun ready(vm: ProjectsViewModel) = vm.also { assertTrue(within { !vm.state.value.loading && !vm.state.value.busy }) }
        val first = ready(ProjectsViewModel(app)).state.value.message.orEmpty()
        assertTrue("not said: « $first »", "« nuit »" in first && "« soir »" in first)
        val sounds = com.pocketstudio.app.rhythm.ProjectOpening.restoredNotice(2)
        assertTrue("sounds not said once: « $first »", first.endsWith(sounds))
        // Another song opened from the home before the page was seen: another view model.
        assertEquals(first, ready(ProjectsViewModel(app)).state.value.message)
        val seen = live()
        compose.onNodeWithTag("projects_message").assertIsDisplayed()
        assertEquals(first, seen.state.value.message)
        // Read: never said again.
        assertEquals(null, ready(ProjectsViewModel(app)).state.value.message)
    }

    private val eight = (1..8).map { card("p$it", "Morceau $it") }

    @Test
    fun theListTakesHalfTheScreen() = halfForTheList(ProjectsUi(loading = false, projects = eight))

    @Test
    @Config(qualifiers = "w360dp-h640dp-xhdpi")
    fun theListTakesHalfASmallScreen() = halfForTheList(ProjectsUi(loading = false, projects = eight))

    @Test
    fun theCopyMessageTouchedOpensTheCopy() {
        val said = "Copie faite : « Morceau 3 ». Touche-la pour l'ouvrir."
        shown(ProjectsUi(loading = false, projects = eight, message = said, messageOk = true, messageAbout = "p3"))
        compose.onNodeWithText(said, substring = true).performClick()
        compose.waitForIdle()
        assertEquals(listOf("p3"), opened)
    }

    @Test
    fun controlAMessageAboutNoSongOpensNothing() {
        shown(ProjectsUi(loading = false, projects = eight, message = "Rien à ouvrir."))
        compose.onNodeWithText("Rien à ouvrir.", substring = true).performClick()
        compose.waitForIdle()
        assertEquals(emptyList<String>(), opened)
    }

    @Test
    fun theCopyIsInViewAndNamed() {
        val ids = (1..12).map { song("Titre $it") }
        val vm = live()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasTestTag("project_${ids.first()}"))
        vm.duplicate(vm.state.value.projects.first { it.id == ids.first() })
        assertTrue("copied", within { !vm.state.value.busy && vm.state.value.projects.any { it.name.startsWith("Titre 1 (") } })
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val copy = vm.state.value.projects.first { it.name.startsWith("Titre 1 (") }
        compose.onNodeWithTag("project_${copy.id}").assertIsDisplayed()
        assertTrue("said: ${vm.state.value.message}", vm.state.value.message.orEmpty().contains(copy.name))
    }

    @Test
    fun theSongBroughtBackIsInViewAndNamed() {
        val gone = song("Vieille perle")
        Thread.sleep(20)
        repeat(12) { song("Air $it") }
        projectCatalog(app).delete(gone)
        val vm = live()
        vm.restore(vm.state.value.trash.first { it.name == "Vieille perle" })
        assertTrue("back", within { !vm.state.value.busy && vm.state.value.projects.any { it.name == "Vieille perle" } })
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        val back = vm.state.value.projects.first { it.name == "Vieille perle" }
        compose.onNodeWithTag("project_${back.id}").assertIsDisplayed()
        assertTrue("said: ${vm.state.value.message}", vm.state.value.message.orEmpty().contains("Vieille perle"))
    }

    @Test
    fun theDeletedSongsMessageIsReadWholeAndOffersToPutItBack() {
        shown(ProjectsUi(loading = false, projects = eight, deleted = "x" to "Ma chanson de house du dimanche"))
        val words = compose.onNode(hasAnyAncestor(hasTestTag("project_undo_delete")) or hasTestTag("project_undo_delete"))
            .fetchSemanticsNode().config.getOrElse(SemanticsProperties.Text) { emptyList() }.joinToString { it.text }
        assertEquals("Remettre le morceau", words)
        val text = compose.onNodeWithText("corbeille (30 jours)", substring = true, useUnmergedTree = true)
        val layouts = mutableListOf<TextLayoutResult>()
        text.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        assertFalse("cut", layouts.single().hasVisualOverflow)
        // On its own line: the sentence has the card's width, not what two buttons leave it.
        assertTrue("${layouts.single().lineCount} lines", layouts.single().lineCount <= 2)
    }
}
