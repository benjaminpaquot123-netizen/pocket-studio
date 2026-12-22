package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.max

/**
 * Lot REP-AIDE, the « ? » labels.
 * T12-75: « Chaque étiquette d'aide touche presque ce qu'elle montre et reste dans l'écran (néerlandais, téléphone) ».
 * T17-80: « Chaque cadre jaune a son étiquette lisible ». LP-11: the Live's ▶ has its label on the screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE) // The real fonts: without them a label is 8 px wide.
@Config(qualifiers = "w360dp-h780dp")
class RepAideHelpLabelsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    private fun tap(tag: String) {
        compose.onNodeWithTag(tag).performClick()
        compose.waitForIdle()
    }

    private fun tagged(prefix: String): Map<String, Rect> = compose
        .onAllNodes(SemanticsMatcher("« $prefix… »") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith(prefix) == true }, useUnmergedTree = true)
        .fetchSemanticsNodes().filter { it.layoutInfo.isPlaced && it.boundsInRoot.width > 1f && it.boundsInRoot.height > 1f }
        .associate { it.config[SemanticsProperties.TestTag].removePrefix(prefix) to it.boundsInRoot }

    /** The labelled controls in sight (each gets a yellow frame), read from their [spot] modifier: their tag may differ from their id. */
    private fun framed(): Map<String, Rect> = compose.onAllNodes(SemanticsMatcher("any") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.layoutInfo.getModifierInfo() }
        .filter { it.modifier.javaClass.simpleName == "SpotElement" && it.coordinates.isAttached }
        .mapNotNull { info ->
            fun field(name: String) = info.modifier.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(info.modifier) as String?
            field("label")?.let { field("id")!! to info.coordinates.boundsInWindow() }
        }
        .filter { it.second.width > 1f && it.second.height > 1f }.toMap()

    /** How far [a] is from [b], in pixels (0: they touch). */
    private fun apart(a: Rect, b: Rect) = max(max(a.left - b.right, b.left - a.right), max(a.top - b.bottom, b.top - a.bottom)).coerceAtLeast(0f)

    private fun everyFrameHasItsLabel(what: String, far: Float) {
        tap("help_labels_button")
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val labels = tagged("help_label_")
        val lines = tagged("help_line_")
        // The frame drawn, where the lot tells it (several strips may share one id: the last one is framed).
        val drawn = tagged("help_frame_")
        val controls = framed().mapValues { (id, r) -> drawn[id] ?: r }
        assertTrue("$what: ${controls.size} controls framed", controls.size >= 5)
        val wrong = controls.mapNotNull { (id, r) ->
            val l = labels[id] ?: return@mapNotNull "$id framed at $r without a label"
            when {
                l.left < -0.5f || l.top < -0.5f || l.right > screen.right + 0.5f || l.bottom > screen.bottom + 0.5f -> "$id's label $l off the screen"
                // No room left beside it: a stroke ties it to its control, touching both, and it stays close all the same.
                apart(l, r) > NEAR && lines[id]?.let { apart(it, l) <= 2f && apart(it, r) <= 2f && apart(l, r) <= far } != true -> "$id (at $r) has its label ${apart(l, r)} px away from it ($l), stroke ${lines[id]}"
                else -> null
            }
        }
        // T17-80: read whole, never ended by « … » (a narrow label takes more lines).
        val cut = compose.onAllNodes(SemanticsMatcher("a label") { it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("help_label_") == true }, useUnmergedTree = true)
            .fetchSemanticsNodes().filter { it.layoutInfo.isPlaced }.mapNotNull { n ->
                val read = mutableListOf<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(read)
                val t = read.singleOrNull() ?: return@mapNotNull "${n.config[SemanticsProperties.TestTag]}: its words cannot be read"
                if (t.hasVisualOverflow || (0 until t.lineCount).any { t.isLineEllipsized(it) }) "« ${t.layoutInput.text} » cut" else null
            }
        assertTrue("$what, labels cut:\n${cut.joinToString("\n")}", cut.isEmpty())
        assertTrue("$what, ${labels.size} labels of ${controls.size}:\n${wrong.joinToString("\n")}", wrong.isEmpty())
    }

    private fun screen(lang: Lang, simple: Boolean, tab: String? = null, scale: Float = 1f) {
        h.start(simple = simple, lang = lang, scale = scale)
        tab?.let(::tap)
        everyFrameHasItsLabel("${if (simple) "Simple" else "Complet"} $lang ${tab.orEmpty()}", if (scale > 1f) FAR_BIG else FAR)
    }

    @Test fun simpleDutch() = screen(Lang.NL, simple = true)

    @Test fun simpleFrench() = screen(Lang.FR, simple = true)

    @Test fun structureDutch() = screen(Lang.NL, simple = false)

    @Test fun structureFrench() = screen(Lang.FR, simple = false)

    @Test fun structureGerman() = screen(Lang.DE, simple = false)

    @Test fun soundsFrench() = screen(Lang.FR, simple = false, tab = "tab_Sons")

    @Test fun soundsDutch() = screen(Lang.NL, simple = false, tab = "tab_Sons")

    @Test fun mixDutch() = screen(Lang.NL, simple = false, tab = "tab_Mix")

    @Test fun liveDutch() = screen(Lang.NL, simple = false, tab = "tab_Live")

    @Test fun liveFrench() = screen(Lang.FR, simple = false, tab = "tab_Live")

    @Test @Config(qualifiers = "w1280dp-h800dp-land") fun tabletRailDutch() = screen(Lang.NL, simple = false)

    @Test @Config(qualifiers = "w1280dp-h800dp-land") fun tabletSimpleDutch() = screen(Lang.NL, simple = true)

    @Test @Config(qualifiers = "w860dp-h400dp-land") fun lyingDownDutch() = screen(Lang.NL, simple = false)

    /** Bigger writing, the same small phone: each control keeps its label. */
    @Test fun biggerWritingDutch() = screen(Lang.NL, simple = false, scale = 1.3f)

    @Test fun biggerWritingGermanSimple() = screen(Lang.DE, simple = true, scale = 1.3f)

    @Test @Config(qualifiers = "w1280dp-h800dp-land") fun biggerWritingTabletDutch() = screen(Lang.NL, simple = false, scale = 1.3f)

    private companion object {
        /** « Touche presque »: less than half a label's height (about 22 px here). */
        const val NEAR = 10f

        /** The longest stroke allowed. */
        const val FAR = 120f

        /** At a font of 130 %, sixteen labels fill the small phone: a label may go further, never missing. */
        const val FAR_BIG = 180f
    }
}
