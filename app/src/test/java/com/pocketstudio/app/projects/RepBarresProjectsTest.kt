package com.pocketstudio.app.projects

import android.app.Application
import android.os.Looper
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectInfo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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
 * REP-BARRES, « Mes projets » says what it did and which song is which.
 * T17-86: « Dans Mes projets, deux cartes du même morceau se distinguent d'un coup d'œil (date, raison de la copie). »
 * T17-54: « Quand l'appli range « Mon premier rythme » dans la corbeille, elle me le dit une fois. »
 * T17-93: « Après avoir supprimé le morceau ouvert, le message dit lequel s'ouvre, et « Annuler » rouvre l'ancien. »
 * T17-102: « Après avoir jeté la copie, le message « Copie faite… Touche-la pour l'ouvrir » disparaît. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepBarresProjectsTest {
    @get:Rule val compose = createComposeRule()

    private val app = ApplicationProvider.getApplicationContext<Application>()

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

    /** The texts written on the node [tag] and under it, one per Text. */
    private fun texts(tag: String): List<String> =
        compose.onAllNodes(hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes()
            .flatMap { n -> n.config.getOrElse(SemanticsProperties.Text) { emptyList() }.map { it.text } }

    private fun song(name: String) = projectCatalog(app).create(Project(name = name, tempoBpm = 123.0))

    private fun card(id: String, name: String, modified: Long) = ProjectInfo(id, name, modified, 124.0, 8, 1, false)

    @Test
    fun threeCardsOfTheSameSongAreToldApart() {
        val now = 1_800_000_000_000L
        val name = "Ma chanson de house du dimanche"
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(
                    ProjectsUi(
                        loading = false,
                        projects = listOf(
                            card("a", name, now - 3 * 86_400_000L), card("b", "$name (avant la séance)", now - 3 * 86_400_000L - 3_600_000),
                            card("c", "$name (copie 2)", now - 3 * 86_400_000L - 7_200_000),
                        ),
                    ),
                    "z", emptyList(), ProjectsActions(), now,
                )
            }
        }
        val a = texts("project_a")
        val b = texts("project_b")
        val c = texts("project_c")
        // The same name on the three, and the reason on a line of its own (it was cut off with the end of the name).
        listOf(a, b, c).forEach { assertTrue("$it", name in it) }
        assertTrue("$b", "Version d'avant la séance" in b)
        assertTrue("$c", "Copie 2" in c)
        assertFalse("$a", a.any { "Version d'avant" in it || "Copie" in it })
        // Saved the same day: the hour tells them apart.
        val hour = Regex("""\d{1,2}[:.]\d{2}""")
        val hours = listOf(a, b, c).map { card -> card.firstNotNullOfOrNull { hour.find(it)?.value } }
        assertTrue("an hour on each card: $a $b $c", hours.all { it != null })
        assertEquals("three different hours: $hours", 3, hours.toSet().size)
    }

    @Test
    fun theFirstBeatPutAwayIsSaidOnce() {
        val store = com.pocketstudio.app.rhythm.ProjectOpening.projectStore(app)
        val starter = "starter-" + System.nanoTime()
        store.save(starter, com.pocketstudio.app.rhythm.RhythmViewModel.starterProject().sanitized())
        CurrentProject.rememberStarter(app, starter, store.load(starter)!!)
        val other = song("Autre")
        CurrentProject.set(app, other)
        val vm = ProjectsViewModel(app)
        assertTrue("the clean-up ran", within { CurrentProject.pendingStarter(app) == null && !vm.state.value.loading })
        assertTrue("in the bin", projectCatalog(app).trashed().any { it.entry.startsWith(starter) })
        assertEquals("Le premier rythme de l'appli, jamais touché, est dans la corbeille (30 jours).", vm.state.value.message)
        assertTrue(vm.state.value.messageOk)
        vm.dismissMessage()
        // The next time « Mes projets » opens: said once only.
        val next = ProjectsViewModel(app)
        assertTrue(within { !next.state.value.loading })
        assertNull(next.state.value.message)
    }

    @Test
    fun theOpenSongDeletedSaysWhichOneOpensAndCancelOpensItAgain() {
        val old = song("Vieux tube")
        val next = song("Jeune pousse")
        // As the app does it: the next song opened first, the old one trashed by the new screens.
        CurrentProject.set(app, next)
        CurrentProject.deleteLater(app, old)
        val vm = ProjectsViewModel(app)
        assertTrue("trashed", within { vm.state.value.deleted != null && !vm.state.value.busy })
        val opened = mutableListOf<String>()
        compose.setContent {
            val ui by vm.state.collectAsState()
            PocketStudioTheme {
                ProjectsScreen(ui, next, emptyList(), ProjectsActions(open = { opened += it.id }, undoDelete = vm::undoDelete, dismissDeleted = vm::dismissDeleted), System.currentTimeMillis())
            }
        }
        val said = texts("project_deleted").joinToString(" ")
        assertTrue(said, "« Vieux tube » est dans la corbeille" in said && "« Jeune pousse » est ouvert maintenant." in said)
        compose.onNodeWithTag("project_undo_delete").performClick()
        assertTrue("back in the list", within { vm.state.value.projects.any { it.id == old } && !vm.state.value.busy })
        assertTrue("the old one opened again", within(5_000) { compose.waitForIdle(); opened.isNotEmpty() })
        assertEquals("once", listOf(old), opened)
        assertNull(vm.state.value.deleted)
    }

    /** The fresh review: « Annuler », then the screen left before the song is back: the next visit opens nothing by itself. */
    @Test
    fun theNextVisitOpensNothingByItself() {
        val open = song("Jeune pousse")
        val old = card("vieux", "Vieux tube", 1_000)
        val opened = mutableListOf<String>()
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(ProjectsUi(projects = listOf(old), reopen = "vieux"), open, emptyList(), ProjectsActions(open = { opened += it.id }), System.currentTimeMillis())
            }
        }
        compose.waitForIdle()
        assertEquals("opened without a touch", emptyList<String>(), opened)
    }

    /** The fresh review: « OK » waits while the song comes back, as « Annuler » does: it dropped the reopening. */
    @Test
    fun okWaitsWhileTheSongComesBack() {
        compose.setContent {
            PocketStudioTheme {
                ProjectsScreen(ProjectsUi(deleted = "x" to "Vieux tube", deletedWasOpen = true, busy = true), "autre", emptyList(), ProjectsActions(), System.currentTimeMillis())
            }
        }
        compose.onNodeWithTag("project_dismiss_deleted").assertIsNotEnabled()
    }

    @Test
    fun anotherSongDeletedThenBroughtBackOpensNothing() {
        val open = song("Ouvert")
        val other = song("Voisin")
        CurrentProject.set(app, open)
        val vm = ProjectsViewModel(app)
        assertTrue(within { vm.state.value.projects.any { it.id == other } })
        val opened = mutableListOf<String>()
        compose.setContent {
            val ui by vm.state.collectAsState()
            PocketStudioTheme {
                ProjectsScreen(ui, open, emptyList(), ProjectsActions(open = { opened += it.id }, undoDelete = vm::undoDelete, dismissDeleted = vm::dismissDeleted), System.currentTimeMillis())
            }
        }
        vm.delete(vm.state.value.projects.single { it.id == other })
        assertTrue(within { vm.state.value.deleted != null && !vm.state.value.busy })
        compose.waitForIdle()
        assertFalse("ouvert maintenant" in texts("project_deleted").joinToString(" "))
        compose.onNodeWithTag("project_undo_delete").performClick()
        assertTrue(within { vm.state.value.projects.any { it.id == other } && !vm.state.value.busy })
        compose.waitForIdle()
        assertTrue("nothing opened: $opened", opened.isEmpty())
    }

    @Test
    fun theCopysMessageGoesWithTheCopy() {
        val id = song("Ma chanson")
        val catalog = projectCatalog(app)
        catalog.store.keepOpening(id)
        catalog.store.save(id, catalog.store.load(id)!!.copy(tempoBpm = 140.0))
        CurrentProject.set(app, id)
        val vm = ProjectsViewModel(app)
        vm.restoreOpening(catalog.info(id)!!)
        assertTrue("the copy made", within { vm.state.value.message != null && vm.state.value.projects.size >= 2 && !vm.state.value.busy })
        assertTrue(vm.state.value.message!!, "Touche-la pour l'ouvrir" in vm.state.value.message!!)
        val other = song("Autre chose")
        vm.delete(catalog.info(other)!!)
        assertTrue(within { vm.state.value.deleted?.second == "Autre chose" && !vm.state.value.busy })
        assertNotNull("another song thrown away: the copy is still there to touch", vm.state.value.message)
        vm.delete(vm.state.value.projects.single { it.name == "Ma chanson (avant la séance)" })
        assertTrue(within { vm.state.value.deleted?.second?.startsWith("Ma chanson") == true && !vm.state.value.busy })
        assertNull("the copy is in the bin: nothing to touch", vm.state.value.message)
    }
}
