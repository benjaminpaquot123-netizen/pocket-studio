package com.pocketstudio.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.ui.NavEntry
import com.pocketstudio.app.ui.SpaceBar
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.UiScaled
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The bottom bar in big letters, on a 360 dp phone, by the app's own size (Taille 200 %) and by the phone's (fontScale 2).
 * V1-088: « Lettres à 200 % : je lis le nom de chaque onglet du bas. » (it was 10.7 dp high instead of 48).
 * V1-211: « En grand texte, l'onglet « Mon morceau » garde un écart avec le bord. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t44BarTest {
    @get:Rule
    val compose = createComposeRule()

    private val simple = listOf("Mon morceau", "Rythme", "Clavier", "Mix", "Partager")
    private val pro = listOf("Structure", "Sons", "Mix", "Live", "Plus")

    @Test
    fun namesRead_simple_appSize200() = names(simple, ui = 2f, font = 1f)

    @Test
    fun namesRead_simple_phoneFont200() = names(simple, ui = 1f, font = 2f)

    @Test
    fun namesRead_pro_appSize200() = names(pro, ui = 2f, font = 1f)

    @Test
    fun namesRead_pro_phoneFont200() = names(pro, ui = 1f, font = 2f)

    @Test
    fun edge_simple_appSize200() = edge(simple, ui = 2f, font = 1f)

    @Test
    fun edge_simple_phoneFont200() = edge(simple, ui = 1f, font = 2f)

    @Test
    fun edge_simple_appSize130() = edge(simple, ui = 1.3f, font = 1f)

    @Test
    fun edge_pro_appSize200() = edge(pro, ui = 2f, font = 1f)

    @Test
    fun edge_pro_phoneFont200() = edge(pro, ui = 1f, font = 2f)

    /** A name as drawn, in real dp (the screen's own density, 3). */
    private class Name(val text: String, val perLetter: Float, val left: Float, val right: Float, val whole: Boolean, val tabHeight: Float)

    private fun show(labels: List<String>, ui: Float, font: Float): List<Name> {
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, font)) {
                PocketStudioTheme {
                    UiScaled(ui) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                            SpaceBar(labels.mapIndexed { i, l -> NavEntry("t$i", l, l, Icons.Filled.Star, i == 0) {} })
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("screenshots/c18t-44/bar_${labels.size}_ui${ui}_font$font.png")
        return labels.indices.map { i ->
            val tab = compose.onNodeWithTag("tab_t$i").fetchSemanticsNode().boundsInRoot.height / REAL
            val (node, r) = compose.onAllNodes(hasAnyAncestor(hasTestTag("tab_t$i")), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false).firstNotNullOf { n ->
                    val out = ArrayList<TextLayoutResult>()
                    n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                    out.firstOrNull()?.let { n to it }
                }
            val x = node.boundsInRoot.left
            val lines = 0 until r.lineCount
            val split = (0 until r.lineCount - 1).any { l -> r.getLineEnd(l).let { e -> e in 1 until labels[i].length && labels[i][e - 1] != ' ' && labels[i][e] != ' ' } }
            // The widest word, letter by letter.
            val per = lines.maxOf { l -> (r.getLineRight(l) - r.getLineLeft(l)) / REAL / labels[i].substring(r.getLineStart(l), r.getLineEnd(l, visibleEnd = true)).trim().length }
            Name(
                labels[i], per, (x + lines.minOf { r.getLineLeft(it) }) / REAL, (x + lines.maxOf { r.getLineRight(it) }) / REAL,
                !r.hasVisualOverflow && !r.isLineEllipsized(r.lineCount - 1) && !split, tab,
            )
        }
    }

    private fun names(labels: List<String>, ui: Float, font: Float) {
        val all = show(labels, ui, font)
        val said = all.joinToString("\n") { "${it.text}: ${it.perLetter} dp a letter, whole ${it.whole}, tab ${it.tabHeight} dp" }
        println("C18T44 names ui=$ui font=$font\n$said")
        assertTrue("a tab under 48 dp:\n$said", all.all { it.tabHeight >= 48f })
        assertTrue("a name cut:\n$said", all.all { it.whole })
        assertTrue("a name too small (under 4 dp a letter, about 8 sp):\n$said", all.all { it.perLetter >= 4f })
    }

    private fun edge(labels: List<String>, ui: Float, font: Float) {
        val all = show(labels, ui, font)
        val start = all.first().left
        val end = 360f - all.last().right
        println("C18T44 edge ${labels.size} ui=$ui font=$font start=$start end=$end gaps=" + all.zipWithNext { a, b -> b.left - a.right })
        assertTrue("« ${all.first().text} » is $start dp from the edge", start >= 4f)
        assertTrue("« ${all.last().text} » is $end dp from the edge", end >= 4f)
        assertTrue("two names touch", all.zipWithNext { a, b -> b.left - a.right }.all { it >= 1f })
    }

    private companion object {
        const val REAL = 3f
    }
}
