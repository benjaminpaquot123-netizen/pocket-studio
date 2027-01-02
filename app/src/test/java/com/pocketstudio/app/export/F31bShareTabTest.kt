package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.HelpAbout
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot F31-B (EXPORT 4): the Mode simple's « Envoyer » tab and Pro's « Partager » sheet, at every room and text size.
 * - SEA-14: « Quand j'ouvre l'onglet Envoyer, il s'ouvre en haut avec son titre visible. »
 * - SEA-16: « Quand j'ouvre Envoyer (Simple ou Pro, grande police), « Autres fichiers », son « ? » et « Envoyer le
 *   projet » se lisent en entier, sans être recouverts par les pastilles M4A/WAV. »
 * - SEA-70: « Quand je suis en Simple sur Envoyer, je peux faire défiler jusqu'à « Mes exports ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class F31bShareTabTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun idle() { ExportRun.end(null); I18n.lang = Lang.FR }

    private val scrolls = SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange)
    private val heights = (200..760 step 40)
    private val scales = listOf(1f, 1.3f, 2f)

    private var height by mutableStateOf(400.dp)
    private var scale by mutableStateOf(1f)

    private fun ui(running: Boolean = false) = ShareSheetUi(
        name = "Trap", seconds = 178, parts = 26, checks = emptyList(), projectName = "Trap", lufs = -13.0, exportLufs = -8.0,
        target = TargetPick.of(Project(style = "trap")), running = running,
    )

    private fun show(simple: Boolean, running: Boolean = false) {
        I18n.lang = Lang.FR
        val ui = ui(running)
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                PocketStudioTheme {
                    Box(Modifier.fillMaxWidth().height(height)) {
                        ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = simple, simple = simple)
                    }
                }
            }
        }
    }

    private fun nodes(): List<SemanticsNode> = compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
    private fun tagged(tag: String) = nodes().firstOrNull { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
    private fun full(n: SemanticsNode) = Rect(n.positionInRoot.x, n.positionInRoot.y, n.positionInRoot.x + n.size.width, n.positionInRoot.y + n.size.height)

    /** Seen whole: its clipped place in the root is its whole size (1 px of rounding). */
    private fun whole(n: SemanticsNode): Boolean = n.size.height > 0 && n.boundsInRoot.height >= n.size.height - 1f

    private fun scrollToEnd() {
        repeat(3) {
            compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
                n.config.getOrNull(SemanticsActions.ScrollBy)?.action?.invoke(0f, 100_000f)
            }
            compose.waitForIdle()
        }
    }

    private fun sweep(each: (String) -> Unit) {
        for (s in scales) for (h in heights) {
            scale = s; height = h.dp
            compose.waitForIdle()
            each("${h}dp, text ${(s * 100).toInt()} %")
        }
    }

    private fun titleWhole(simple: Boolean) {
        show(simple)
        val bad = mutableListOf<String>()
        sweep { at ->
            compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
                n.config.getOrNull(SemanticsActions.ScrollBy)?.action?.invoke(0f, -100_000f)
            }
            compose.waitForIdle()
            val title = nodes().firstOrNull { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text == tr("Prêt à partager ?") } == true }
            if (title == null || !whole(title)) bad += "$at: title ${title?.let { "${it.boundsInRoot.height.toInt()} of ${it.size.height} px" } ?: "missing"}"
        }
        assertTrue("the title is not whole in sight when the page opens:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theSimpleTabOpensWithItsTitleWholeAtEverySize() = titleWhole(simple = true)

    @Test
    fun theProSheetOpensWithItsTitleWholeAtEverySize() = titleWhole(simple = false)

    @Test
    fun theTabOpensAgainAtTheTopAfterAnotherTab() {
        I18n.lang = Lang.FR
        var shown by mutableStateOf(true)
        val ui = ui()
        compose.setContent {
            val tabs = rememberSaveableStateHolder()
            PocketStudioTheme {
                Box(Modifier.fillMaxWidth().height(400.dp)) {
                    if (shown) tabs.SaveableStateProvider("Envoyer") { ShareSheetContent(ui, ShareSheetActions(sendProject = {}), page = true) }
                }
            }
        }
        compose.waitForIdle()
        scrollToEnd()
        val before = compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().first()
            .config[SemanticsProperties.VerticalScrollAxisRange].value()
        assertTrue("the page did not scroll ($before)", before > 0f)
        shown = false
        compose.waitForIdle()
        shown = true
        compose.waitForIdle()
        val after = compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().first()
            .config[SemanticsProperties.VerticalScrollAxisRange].value()
        assertEquals("« Envoyer » opened again where it was left, not at its top", 0f, after)
    }

    private fun scrollBy(px: Float) {
        compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
            n.config.getOrNull(SemanticsActions.ScrollBy)?.action?.invoke(0f, px)
        }
        compose.waitForIdle()
    }

    /** Scrolled from the top down, 10 px at a time (a line nearly the screen's height is whole for a few px only): each line must read whole at some point, never under M4A / WAV. */
    private fun linesReadWhole(simple: Boolean) {
        show(simple)
        val bad = mutableListOf<String>()
        sweep { at ->
            scrollBy(-100_000f)
            val seen = HashMap<String, Boolean>()
            val under = HashSet<String>()
            var last = -1f
            for (step in 0 until 400) {
                val now = compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes()
                    .sumOf { it.config[SemanticsProperties.VerticalScrollAxisRange].value().toDouble() }.toFloat()
                if (now == last) break
                last = now
                val chips = nodes().filter { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("share_format_") == true }
                    .map { it.boundsInRoot }.filter { !it.isEmpty }
                val lines = listOfNotNull(
                    tagged("share_other")?.let { "Autres fichiers" to it },
                    nodes().firstOrNull { it.config.getOrNull(HelpAbout)?.contains("share_format_*") == true }?.let { "its first ?" to it },
                    tagged("share_project")?.let { "Partager le morceau (.zip)" to it },
                    nodes().firstOrNull { it.config.getOrNull(HelpAbout)?.contains("share_project") == true }?.let { "its second ?" to it },
                )
                lines.forEach { (what, n) ->
                    // Taller than the whole screen (200 dp at 200 %): it fills the screen at some point instead.
                    val frame = compose.onAllNodes(scrolls, useUnmergedTree = true).fetchSemanticsNodes().maxOfOrNull { it.boundsInRoot.height } ?: 0f
                    seen[what] = (seen[what] ?: false) || whole(n) || (n.size.height > frame && n.boundsInRoot.height >= frame - 1f)
                    val shown = n.boundsInRoot
                    if (!shown.isEmpty && chips.any { !it.intersect(shown).isEmpty && it.intersect(shown).height > 1f }) under += what
                }
                scrollBy(10f)
            }
            if (seen.size < 4) bad += "$at: ${seen.size} of 4 found"
            seen.filterValues { !it }.keys.forEach { bad += "$at: « $it » never whole in sight" }
            under.forEach { bad += "$at: « $it » under M4A / WAV" }
        }
        assertTrue("lines not read whole once scrolled:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun theSimpleTabReadsItsOtherFilesWhole() = linesReadWhole(simple = true)

    @Test
    fun theProSheetReadsItsOtherFilesWhole() = linesReadWhole(simple = false)

    private fun myFilesReached(running: Boolean) {
        show(simple = true, running = running)
        val bad = mutableListOf<String>()
        sweep { at ->
            scrollToEnd()
            val mine = tagged("share_my_exports")
            if (mine == null || !whole(mine) || mine.size.height < 40 * 1.5f) bad += "$at: « Mes fichiers » ${mine?.let { "${it.boundsInRoot.height.toInt()} of ${it.size.height} px" } ?: "missing"}"
        }
        assertTrue("« Mes fichiers » out of reach:\n" + bad.joinToString("\n"), bad.isEmpty())
    }

    @Test
    fun mySimpleFilesAreReachedAtEverySize() = myFilesReached(running = false)

    @Test
    fun mySimpleFilesAreReachedWhileAnExportRuns() = myFilesReached(running = true)
}
