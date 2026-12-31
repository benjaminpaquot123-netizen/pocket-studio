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

/** Lot P-49: the bin of a song's card names each project once, says what to do, and its refusal goes once its reason has gone. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class P49BinTest {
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
        KeptSongs.said.value = null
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


    /**
     * S-24-2: taken out of the open project, saved, then put back by ↶: on disk only the open project's copy from
     * before holds it, and the project itself says « le morceau ouvert ».
     */
    @Test
    fun theOpenProjectAndItsOwnCopyFromBeforeAreNamedOnce() {
        page(Remix(setId = SET, name = "Boys", songBpm = 120.0, seconds = 64.0))
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        val open = com.pocketstudio.app.projects.CurrentProject.get(h.app)
        val catalog = projectCatalog(h.app)
        val name = com.pocketstudio.model.DefaultNames.shown(catalog.info(open)!!.name)
        catalog.store.keepOpening(open)
        catalog.store.save(open, h.vm.project.value.copy(remix = Remix()))
        remix.refreshSets()
        until("only the copy from before holds it on disk") { remix.sets.value.any { s -> s.id == SET && s.usedBy.singleOrNull()?.contains(COPY) == true } }
        assertEquals("the open project still plays it", SET, h.vm.project.value.remix.setId)
        bin()
        until("the window's sentence") { texts().any { "joue dans" in it } }
        Thread.sleep(700)
        compose.waitForIdle()
        val said = texts().single { "joue dans" in it }
        assertTrue("the open project is named: $said", "le morceau ouvert" in said)
        assertFalse("and named a second time by its copy: $said", "« $name" in said)
        assertTrue("what to do is still said: $said", "Retirer du morceau" in said)
    }

    /** S-24-1: only the version from before a session holds the song: the window says what to do about it. */
    @Test
    fun aSongOnlyTheVersionFromBeforeHoldsSaysHowToFreeIt() {
        val said = refusal(1) { leftBySession("Vieux morceau") }
        assertTrue("the copy is named: $said", "Vieux morceau" in said && COPY in said)
        assertTrue("what frees it: $said", "quand tu modifies ce morceau à une prochaine séance, ou quand tu le supprimes et vides la corbeille" in said)
        assertFalse("never asked out of a project that no longer plays it: $said", "Retirer du morceau" in said)
    }

    private fun kept() = has("song_kept_$SET")

    /** S-33-6: the project that kept the song is gone for good: the refusal goes by itself, the bin untouched. */
    @Test
    fun aRefusalGoesOnceItsReasonHasGone() {
        page()
        saved("Morceau un")
        val catalog = projectCatalog(h.app)
        val id = catalog.list().single { it.name == "Morceau un" }.id
        compose.runOnIdle { KeptSongs.said.value = SET to Kept.Used(StemStore.usersOf(h.app, SET)!!) }
        compose.waitForIdle()
        assertTrue("the refusal is on the card", kept())
        Thread.sleep(700)
        compose.mainClock.advanceTimeBy(1_500)
        compose.waitForIdle()
        assertTrue("it stays while the project plays the song", kept())
        catalog.delete(id)
        catalog.emptyTrash()
        assertEquals("nothing holds it any more", emptyList<String>(), StemStore.usersOf(h.app, SET))
        until("the refusal gone by itself") { compose.mainClock.advanceTimeBy(500); !kept() }
    }

    private companion object {
        const val SET = "song-held-p49"
        const val COPY = "Copie d'avant la dernière séance"
    }
}
