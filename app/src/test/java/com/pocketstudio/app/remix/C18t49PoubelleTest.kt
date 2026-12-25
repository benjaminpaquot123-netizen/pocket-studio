package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.AppViewModels
import com.pocketstudio.app.projects.projectCatalog
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot C18T-49 (C18-remix-89 come back): the bin of a song's card when a project no longer plays the song but the copy
 * kept from before its last session does: the window names that copy, and never asks for what is already done.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class C18t49PoubelleTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @Before
    fun appViewModels() = h.appViewModelsOfThisTest()

    @After
    fun end() {
        h.finish()
        StemStore.dirFor(h.app, SET).parentFile?.deleteRecursively()
        File(h.app.filesDir, "stems-pinned.txt").delete()
        CutShelfStore.of(h.app).removeSong(SET)
    }

    private fun texts(): List<String> = compose
        .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** Looks until [done], the app's other threads let run. */
    private fun until(what: String, done: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!done()) {
            assertTrue("$what: not in 15 s", System.currentTimeMillis() < end)
            Thread.sleep(50)
            compose.waitForIdle()
        }
    }

    /** The separated song « Boys » on the phone. */
    private fun songOnThePhone() {
        val dir = StemStore.dirFor(h.app, SET).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        StemStore.commit(dir, "Boys", 64.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
    }

    private fun page(remix: Remix = Remix()) {
        songOnThePhone()
        h.start(build = { session.edit { it.copy(remix = remix) } })
        kotlinx.coroutines.runBlocking { h.vm.flushNow() }
        ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java].refreshSets()
        SeparationJob.requestOpen()
        compose.waitForIdle()
        awaitSongOnRemixPage(h, SET)
    }

    private fun bin() {
        compose.onNodeWithTag("delete_$SET", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue("the bin asks or answers", has("delete_stems_dialog"))
    }

    private fun usersOnDisk() = StemStore.list(h.app).single { it.id == SET }.usedBy

    /** A project that played the song when it was opened, and no longer does: only the copy from before holds it. */
    private fun leftBySession(name: String, binned: Boolean = false) {
        val catalog = projectCatalog(h.app)
        val base = Project(name = name)
        val id = catalog.create(base.copy(remix = Remix(setId = SET, name = "Boys", songBpm = 120.0, seconds = 64.0)))
        catalog.store.keepOpening(id)
        catalog.store.save(id, base)
        if (binned) catalog.delete(id)
    }

    private fun saved(name: String) {
        projectCatalog(h.app).create(Project(name = name, remix = Remix(setId = SET, name = "Boys", songBpm = 120.0, seconds = 64.0)))
    }

    /** Opens the bin's window and gives its refusal. */
    private fun refusal(names: Int, projects: () -> Unit): String {
        page()
        projects()
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        remix.refreshSets()
        until("the projects are known to hold it") { remix.sets.value.any { it.id == SET && it.usedBy.size == names } }
        bin()
        return texts().single { "joue dans" in it }
    }

    /** The case found again: saved with the song, opened again, « Retirer du morceau » touched as asked. */
    @Test
    fun aSongTakenOutOfAProjectOpenedAgainIsNotAskedOutOfItAgain() {
        page(Remix(setId = SET, name = "Boys", songBpm = 120.0, seconds = 64.0))
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        until("the project is known to play it") { remix.sets.value.any { it.id == SET && it.usedBy.isNotEmpty() } }
        projectCatalog(h.app).store.keepOpening(com.pocketstudio.app.projects.CurrentProject.get(h.app))
        compose.onNodeWithTag("remix_clear", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("out of the project", null, h.vm.project.value.remix.setId)
        kotlinx.coroutines.runBlocking { h.vm.flushNow() }
        until("only the copy from before holds it: ${usersOnDisk()}") { usersOnDisk().singleOrNull()?.contains(COPY) == true }
        remix.refreshSets()
        until("the page knows it") { remix.sets.value.any { s -> s.id == SET && s.usedBy.singleOrNull()?.contains(COPY) == true } }
        bin()
        val said = texts().single { "joue dans" in it }
        assertFalse("asked again for what is done: $said", "Retire" in said.substringAfter("joue dans"))
        assertTrue("it says the copy lets go of it: $said", FREED in said)
    }

    @Test
    fun aCopyFromBeforeOfAProjectInTheBinIsStillTheCopy() {
        val said = refusal(1) { leftBySession("Vieux morceau", binned = true) }
        assertTrue("the copy is named: $said", COPY in said)
        assertFalse("restoring it takes nothing out: $said", "restaure" in said)
        assertTrue("it says when it lets go: $said", FREED in said)
    }

    @Test
    fun aSongPlayedByAProjectAndHeldByACopySaysBoth() {
        val said = refusal(2) { saved("Morceau un"); leftBySession("Morceau deux") }
        assertTrue("both named: $said", "Morceau un" in said && "Morceau deux" in said)
        assertTrue("what to do for the one that plays it: $said", "Retirer du morceau" in said)
        assertTrue("and for the copy: $said", FREED in said)
    }

    @Test
    fun control_aSongPlayedByOneProjectIsAskedOutOfIt() {
        val said = refusal(1) { saved("Morceau un") }
        assertTrue("$said", "de ce morceau" in said && "Retirer du morceau" in said)
        assertFalse("no copy is spoken of: $said", FREED in said)
    }

    private companion object {
        const val SET = "song-held"
        const val COPY = "Copie d'avant la dernière séance"
        const val FREED = "elle se libère"
    }
}
