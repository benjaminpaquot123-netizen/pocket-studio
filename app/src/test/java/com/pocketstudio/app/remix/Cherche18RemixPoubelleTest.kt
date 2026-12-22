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
import com.pocketstudio.model.CutPiece
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongCuts
import com.pocketstudio.model.StemCuts
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.AppViewModels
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

/** CHERCHE-18, zone remix (red tests, nothing repaired): the bin of a song's card, in the whole app. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18RemixPoubelleTest {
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

    /** The control: in no project from the start, the bin offers to delete. */
    @Test
    fun theBinOfASongNoProjectPlaysOffersToDelete() {
        page()
        assertEquals("no saved project plays it", emptyList<String>(), usersOnDisk())
        bin()
        assertTrue("« Supprimer » is offered: ${texts()}", has("delete_stems_confirm"))
    }

    @Test
    fun onceTakenOutOfTheProjectTheSongCanBeDeleted() {
        page(Remix(setId = SET, name = "Boys", songBpm = 120.0, seconds = 64.0))
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        until("the project is known to play it") { remix.sets.value.any { it.id == SET && it.usedBy.isNotEmpty() } }
        bin()
        assertTrue("it plays in the open project: ${texts()}", has("delete_stems_ok"))
        assertTrue("the window says what to do: ${texts()}", texts().any { "Retirer du morceau" in it })
        compose.onNodeWithTag("delete_stems_ok", useUnmergedTree = true).performClick()
        compose.waitForIdle()
        // What it asked for.
        compose.onNodeWithTag("remix_clear", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals("out of the project", null, h.vm.project.value.remix.setId)
        kotlinx.coroutines.runBlocking { h.vm.flushNow() }
        until("the saved project no longer plays it") { usersOnDisk().isEmpty() }
        repeat(20) { Thread.sleep(50); compose.waitForIdle() }
        bin()
        // The window may look again once open: it gets the time to.
        val end = System.currentTimeMillis() + 5_000
        while (!has("delete_stems_confirm") && System.currentTimeMillis() < end) { Thread.sleep(50); compose.waitForIdle() }
        assertTrue("done as asked, and still refused: ${texts().filter { "Boys" in it }}", has("delete_stems_confirm"))
    }

    /** The pieces cut from the song, kept in the workshop, go silent with its stems: the window says so, or takes them along. */
    @Test
    fun deletingASongSaysWhatBecomesOfItsPieces() {
        val bar = 96_000L
        CutShelfStore.of(h.app).sync(SongCuts(SET, emptyList()).with(StemCuts(3, (0L until 3L).map { CutPiece(it * 2 * bar, (it + 1) * 2 * bar) }, auto = "Phrases")), "Boys", 64L * 48_000)
        page()
        assertTrue("the card shows its three pieces: ${texts()}", has("workshop_door_$SET"))
        val before = texts().toSet()
        bin()
        val asked = texts().filter { it !in before }
        compose.onNodeWithTag("delete_stems_confirm", useUnmergedTree = true).performClick()
        until("the stems are gone") { !StemStore.dirFor(h.app, SET).isDirectory }
        val left = CutShelfStore.of(h.app).shelf.value.song(SET)?.pieces?.size ?: 0
        assertTrue("$left pieces stay without a sound, and the window never named them: $asked", left == 0 || asked.any { "3 bouts" in it })
    }

    private companion object {
        const val SET = "song-binned"
    }

    /** One project plays it, the open one, saved: named once. */
    @Test
    fun theOnlyProjectThatPlaysTheSongIsNamedOnce() {
        page(Remix(setId = SET, name = "Boys", songBpm = 120.0, seconds = 64.0))
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        until("the project is known to play it") { remix.sets.value.any { it.id == SET && it.usedBy.isNotEmpty() } }
        assertEquals("one project plays it", 1, usersOnDisk().size)
        bin()
        val said = texts().single { "joue dans" in it }
        assertFalse("two songs named for one: $said", "le morceau ouvert, «" in said)
    }
}
