package com.pocketstudio.app.doutes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.export.ShareSheetActions
import com.pocketstudio.app.export.ShareSheetContent
import com.pocketstudio.app.export.ShareSheetUi
import com.pocketstudio.app.projects.ProjectsActions
import com.pocketstudio.app.projects.ProjectsScreen
import com.pocketstudio.app.projects.ProjectsUi
import com.pocketstudio.app.record.SongVersionsActions
import com.pocketstudio.app.record.SongVersionsContent
import com.pocketstudio.app.record.VersionRow
import com.pocketstudio.app.record.versionSizeWords
import com.pocketstudio.app.session.SessionActions
import com.pocketstudio.app.session.SessionScreen
import com.pocketstudio.app.session.SessionScreenUi
import com.pocketstudio.app.ui.NavEntry
import com.pocketstudio.app.ui.SpaceBar
import com.pocketstudio.app.ui.ThumbBar
import com.pocketstudio.app.ui.ThumbBarActions
import com.pocketstudio.app.ui.ThumbBarUi
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
 * C18T-DOUTES, the V1 doubts about how a screen is laid out. A red test is a defect still there; a green one proves it
 * is gone. Each `control…` shows the same check telling the other answer.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18tDoutesMiseEnPageTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR }

    private fun show(shot: String, content: @Composable () -> Unit) {
        compose.setContent { PocketStudioTheme { content() } }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/doutes/$shot.png")
    }

    private fun texts(): List<Pair<SemanticsNode, TextLayoutResult>> =
        compose.onAllNodes(SemanticsMatcher("text") { SemanticsActions.GetTextLayoutResult in it.config }, useUnmergedTree = true)
            .fetchSemanticsNodes().mapNotNull { n ->
                val out = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                out.firstOrNull()?.let { n to it }
            }

    private fun words(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    /** What is wrong with the texts holding [part]: ended by « … », out of its box, or a word cut over two lines. */
    private fun wrong(part: String): List<String> {
        val found = texts().filter { part in words(it.first) }
        assertTrue("« $part » is on the screen: ${texts().map { words(it.first) }}", found.isNotEmpty())
        return found.flatMap { (n, l) ->
            val text = words(n)
            buildList {
                if (l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) }) add("« $text » cut")
                if (l.lineCount == 1 && l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f) add("« $text » wider than its box")
                if (n.boundsInRoot.width < n.size.width - 1f || n.boundsInRoot.height < n.size.height - 1f) add("« $text » not whole on the screen")
                for (i in 0 until l.lineCount - 1) {
                    val end = l.getLineEnd(i)
                    if (end in 1 until text.length && text[end - 1].isLetter() && text[end].isLetter()) {
                        add("« $text »: a word split, « ${text.substring(l.getLineStart(i), end)} | ${text.substring(end)} »")
                    }
                }
            }
        }
    }

    private fun box(tag: String): Rect = compose.onNode(androidx.compose.ui.test.hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    // ---- V1-195: « Je supprime un morceau : le message se lit en entier, jusqu'à « corbeille (30 jours) ». »

    private fun deleted() = show("v195") {
        ProjectsScreen(ProjectsUi(loading = false, deleted = "t" to "Mon premier rythme (copie)"), "x", emptyList(), ProjectsActions())
    }

    @Test @Config(fontScale = 2f)
    fun v1_195_theDeleteMessageReadsWhole() { deleted(); assertEquals(emptyList<String>(), wrong("est dans la corbeille")) }

    @Test
    fun controlV1_195_atTheUsualSizeItReadsWhole() { deleted(); assertEquals(emptyList<String>(), wrong("est dans la corbeille")) }

    // ---- V1-201 and V1-223: the count of passages and parts, on the share page and on « Versions du morceau ».

    private fun share(lang: Lang) {
        I18n.lang = lang
        show("v2xx-share-$lang") {
            ShareSheetContent(ShareSheetUi(name = "House", seconds = 158, parts = 9, rows = 19, checks = emptyList(), projectName = "House", lufs = -12.0), ShareSheetActions(sendProject = {}), page = true, simple = true)
        }
    }

    private val song = List(19) { SongPart(scene = it % 4, repeats = 1) }

    private fun versions(lang: Lang) {
        I18n.lang = lang
        val p = Project(drums = DrumPattern().toggle(0, 0), song = song)
        show("v2xx-versions-$lang") { SongVersionsContent(p, listOf(VersionRow("14:32", versionSizeWords(song, 76))), SongVersionsActions()) }
    }

    @Test @Config(fontScale = 1.3f)
    fun v1_201_durchgaengeIsWholeOnTheSharePage() { share(Lang.DE); assertEquals(emptyList<String>(), wrong("Durchgänge")) }

    @Test @Config(fontScale = 1.3f)
    fun v1_201_durchgaengeIsWholeOnTheVersions() { versions(Lang.DE); assertEquals(emptyList<String>(), wrong("Durchgänge")) }

    @Test
    fun controlV1_201_atTheUsualSizeItIsWhole() { share(Lang.DE); assertEquals(emptyList<String>(), wrong("Durchgänge")) }

    @Test @Config(fontScale = 2f)
    fun v1_223_differentPartsIsWholeOnTheSharePage() { share(Lang.FR); assertEquals(emptyList<String>(), wrong("différentes")) }

    @Test @Config(fontScale = 2f)
    fun v1_223_differentPartsIsWholeOnTheVersions() { versions(Lang.FR); assertEquals(emptyList<String>(), wrong("différentes")) }

    @Test
    fun controlV1_223_atTheUsualSizeItIsWhole() { share(Lang.FR); assertEquals(emptyList<String>(), wrong("différentes")) }

    // ---- V1-194: « Dans Structure, « 16 mes. » se lit en entier. »

    private fun structure() = show("v194") {
        SessionScreen(
            SessionScreenUi(
                scenes = List(Scene.MAX) { if (it < 2) Scene(name = Scene.NAMES[it], label = "Intro", drums = DrumPattern(steps = 128)) else null },
                current = 0, pending = null, song = listOf(SongPart(0, 2, bars = 16), SongPart(1, 4, bars = 32)), songIndex = -1, playing = false, tempoBpm = 130.0,
            ), SessionActions(), arrangeOnly = true,
        )
    }

    private fun barsWrong(): List<String> {
        val of = texts().filter { Regex("""\d+[\s\u00a0\u202f]*mes\.?""").matches(words(it.first).trim()) }
        assertTrue("the bars are on the screen: ${texts().map { words(it.first) }}", of.isNotEmpty())
        return of.filter { (_, l) -> l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f }
            .map { (n, l) -> "${words(n)}: ${l.multiParagraph.intrinsics.maxIntrinsicWidth} px in ${l.size.width}" }
    }

    @Test @Config(qualifiers = "w392dp-h852dp-port-hdpi", fontScale = 1.3f)
    fun v1_194_theBarsOfAPartReadWhole() { structure(); assertEquals(emptyList<String>(), barsWrong()) }

    @Test @Config(qualifiers = "w392dp-h852dp-port-hdpi")
    fun controlV1_194_atTheUsualSizeTheyDo() { structure(); assertEquals(emptyList<String>(), barsWrong()) }

    // ---- V1-211 and V1-088: the tabs at the bottom, the Mode simple's five.

    private fun tabs() = show("tabs") {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            SpaceBar(listOf("Mon morceau", "Rythme", "Clavier", "Mix", "Partager").mapIndexed { i, l -> NavEntry("t$i", l, l, Icons.Filled.Star, i == 0) {} })
        }
    }

    /** The gap, in dp, between the screen's left edge and the first letter drawn of « Mon morceau ». */
    private fun leftGap(): Float {
        val (n, l) = texts().first { words(it.first) == "Mon morceau" }
        val ink = (0 until l.lineCount).minOf { l.getLineLeft(it) }
        return (n.positionInRoot.x + ink) / compose.density.density
    }

    @Test @Config(qualifiers = "w392dp-h852dp-port-hdpi", fontScale = 1.3f)
    fun v1_211_theFirstTabKeepsAGapFromTheEdge() { tabs(); assertTrue("${leftGap()} dp from the edge", leftGap() >= 3f) }

    @Test @Config(qualifiers = "w392dp-h852dp-port-hdpi")
    fun controlV1_211_atTheUsualSizeItDoes() { tabs(); assertTrue("${leftGap()} dp from the edge", leftGap() >= 3f) }
}
