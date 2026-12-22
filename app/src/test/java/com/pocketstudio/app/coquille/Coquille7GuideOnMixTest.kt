package com.pocketstudio.app.coquille

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * COQUILLE-7, SEA-39 « Quand le Guide ou la carte du tuto est ouvert sur Mix, les curseurs et le bouton « Annuler » de la
 * fabrication restent visibles ». Read as a finger meets them on a 780 dp phone: the Guide's panel open, the mix's faders
 * (and, while the sound is made, its « Annuler ») whole in view and above the panel.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@com.pocketstudio.app.GardeTransverse
class Coquille7GuideOnMixTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val engine = BenchEngine()

    @After
    fun back() {
        engine.cancelAllRenders()
        NativeEngine.sink = null
        h.finish()
    }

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

    private fun scrollTo(tag: String) {
        runCatching { compose.onAllNodesWithTag(tag, useUnmergedTree = true).onFirst().performScrollTo() }
        shell.idle(400)
    }

    /** Nodes whose tag matches [re] (whole across: a strip the row scrolls off the side, even in part, is the row's business, not the Guide's) cut or under the panel. */
    private fun hidden(re: Regex): Pair<Int, List<String>> {
        val panel: Rect = shell.bounds("guide_panel")!!
        val width = compose.activity.window.decorView.width.toFloat()
        val found = shell.nodes().filter { Tour6Shell.tagOf(it)?.let(re::matches) == true }
            .filter { Tour6Shell.whole(it).let { w -> w.left >= 0f && w.right <= width } }
        val bad = found.filter { n ->
            val whole = Tour6Shell.whole(n)
            n.boundsInRoot.height < whole.height - 1f || whole.bottom > panel.top + 1f
        }.map { Tour6Shell.name(it) + " laid out at " + Tour6Shell.whole(it) + ", the Guide from " + panel.top }
        return found.size to bad
    }

    @Test
    fun theSimpleMixFadersStayWholeAboveTheGuide() {
        openGuide(simple = true)
        shell.tap("tab_simple_Mix")
        assertTrue("the mix shows", shell.reached(5_000) { shell.has("simple_mix") })
        shell.idle(400)
        openPanel()
        val (n, bad) = hidden(Regex("mix_(fader_\\d+|pad_fader_\\d+|out_fader)"))
        assertTrue("the mix's faders are there", n > 0)
        assertTrue("faders hidden by the Guide:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theProMixFadersStayWholeAboveTheGuide() {
        openGuide(simple = false)
        shell.tap("tab_Mix")
        shell.idle(400)
        openPanel()
        val (n, bad) = hidden(Regex("volume_\\d+"))
        assertTrue("the console's faders are there", n > 0)
        assertTrue("faders hidden by the Guide:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    private fun startExport(panelFirst: Boolean = false) {
        engine.renderMs = 30_000
        NativeEngine.sink = engine
        shell.tap("tab_simple_Envoyer")
        shell.idle(400)
        compose.onNodeWithTag("share_other").performScrollTo().performClick()
        shell.idle(1_000)
        if (panelFirst) openPanel()
        scrollTo("export")
        shell.tap("export")
        shell.idle(1_000)
        assertTrue("the export is running", h.vm.export.value.running)
    }

    private fun cancelWhole() {
        val (n, bad) = hidden(Regex("export_cancel"))
        assertTrue("« Annuler » shows while the sound is made", n > 0)
        assertTrue("« Annuler » hidden by the Guide:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theExportsCancelStaysAboveTheGuideWhileTheSoundIsMade() {
        openGuide(simple = true)
        startExport(panelFirst = true)
        cancelWhole()
    }

    @Test
    fun theExportsCancelComesBackAboveTheGuideOpenedDuringTheSound() {
        openGuide(simple = true)
        startExport()
        openPanel()
        cancelWhole()
    }
}
