package com.pocketstudio.app.coquille

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * COQUILLE-6, SEA-22 « Quand le Guide est ouvert sur Mon morceau ou Structure, la liste des parties et ses boutons restent
 * visibles et touchables ». Read as a finger meets them: the Guide opened wide, the page's first
 * controls whole in view and above the Guide's panel.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Coquille6GuideKeepsPageTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    private fun openGuide(simple: Boolean) {
        h.start(simple = simple)
        h.awaitGuide()
        assertTrue("the Guide has read the song", shell.reached { !h.vm.guide.ui.value.loading })
        shell.idle(300)
    }

    private fun openPanel() {
        if (!shell.has("guide_panel")) shell.tap("guide_bar")
        assertTrue("the Guide's panel is open", shell.reached(5_000) { shell.has("guide_panel") })
        shell.idle(400)
    }

    /** The page brought to [tag], as a finger would scroll it there. */
    private fun scrollTo(tag: String) {
        runCatching { compose.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst().performScrollTo() }
        shell.idle(400)
    }

    /** Nodes whose tag matches [re] that are cut or laid out under the Guide's panel. */
    private fun hidden(re: Regex): Pair<Int, List<String>> {
        val panel: Rect = shell.bounds("guide_panel")!!
        val found = shell.nodes().filter { Tour6Shell.tagOf(it)?.let(re::matches) == true }
        val bad = found.filter { n ->
            val whole = Tour6Shell.whole(n)
            n.boundsInRoot.height < whole.height - 1f || whole.bottom > panel.top + 1f
        }.map { Tour6Shell.name(it) + " laid out at " + Tour6Shell.whole(it) + ", the Guide from " + panel.top }
        return found.size to bad
    }

    @Test
    fun partsStayWholeAboveTheGuideInSimple() {
        openGuide(simple = true)
        shell.tap("tab_simple_Morceau")
        assertTrue("the parts' list shows", shell.reached(5_000) { shell.has("part_play_0") || shell.has("song_section_play_0") })
        openPanel()
        scrollTo(if (shell.has("part_play_0")) "part_play_0" else "song_section_play_0")
        val (n, bad) = hidden(Regex("(part_play|song_section_play)_0"))
        assertTrue("the first part's play button is there", n > 0)
        assertTrue("parts' buttons hidden by the Guide:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun partsStayWholeAboveTheGuideInPro() {
        openGuide(simple = false)
        shell.tap("tab_Structure")
        shell.idle(300)
        if (shell.has("structure_parts")) shell.tap("structure_parts")
        assertTrue("the parts' list shows", shell.reached(5_000) { shell.has("part_play_0") || shell.has("song_section_play_0") })
        openPanel()
        scrollTo(if (shell.has("part_play_0")) "part_play_0" else "song_section_play_0")
        val (n, bad) = hidden(Regex("(part_play|song_section_play)_0"))
        assertTrue("the first part's play button is there", n > 0)
        assertTrue("parts' buttons hidden by the Guide:\n" + bad.joinToString("\n"), bad.isEmpty())
    }
    // SEA-39 (Mix): the Mode simple's mix does not scroll and its faders run 280-464 dp on a 780 dp phone, 124 dp of room
    // under them, less than the Guide's smallest panel (200 dp): out of this lot's files (SimpleMix.kt, MixerScreen.kt).
}
