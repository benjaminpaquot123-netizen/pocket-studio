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
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.app.projects.AppViewModels
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** CHERCHE-18, zone remix: the Remix page's answers, in the whole app. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Cherche18RemixPageTest {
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
    }

    private fun texts(): List<String> = compose
        .onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    /** A song still kept for ↶ (it came into the project, then another replaced it): « Supprimer » promises, then nothing. */
    @Test
    fun aSongThatCannotBeDeletedYetSaysWhy() {
        val dir = StemStore.dirFor(h.app, SET).apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        StemStore.commit(dir, "Boys", 64.0, SongInfo(bpm = 120.0, firstBeat = 0.0))
        // What useSong does when the song comes into the project; only « Retirer du morceau » lets it go.
        StemStore.pin(h.app, SET)
        val remix = ViewModelProvider(AppViewModels.of(h.app))[RemixViewModel::class.java]
        remix.refreshSets()
        h.start(build = { })
        SeparationJob.requestOpen()
        compose.waitForIdle()
        awaitSongOnRemixPage(h, SET)

        val page = texts().toSet()
        compose.onNodeWithTag("delete_$SET", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        val asked = texts()
        assertTrue("« Supprimer ce morceau ? » is asked: $asked", asked.any { it.contains("seront effacées") })
        val before = page + texts()
        compose.onNodeWithTag("delete_stems_confirm", useUnmergedTree = true).performClick()
        val until = System.currentTimeMillis() + 6_000
        var gone = false
        var said = emptyList<String>()
        while (System.currentTimeMillis() < until && !gone && said.isEmpty()) {
            Thread.sleep(50)
            compose.waitForIdle()
            gone = compose.onAllNodesWithTag("delete_$SET", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
            said = texts().filter { it !in before && ANSWER.containsMatchIn(it) }
        }
        assertTrue("« Supprimer » touched: the song is still there and nothing says why (on disk: ${StemStore.dirFor(h.app, SET).isDirectory})", gone || said.isNotEmpty())
    }

    private companion object {
        const val SET = "song-kept"

        // Any wording of an answer about the song; never the tip chip, which changes by itself.
        val ANSWER = Regex("Boys|supprim|effac|gard|annul|↶", RegexOption.IGNORE_CASE)
    }
}
