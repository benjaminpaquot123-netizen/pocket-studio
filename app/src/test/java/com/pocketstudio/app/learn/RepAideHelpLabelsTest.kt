package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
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
import kotlin.math.max

/**
 * Lot REP-AIDE, the « ? » labels.
 * T12-75: « Chaque étiquette d'aide touche presque ce qu'elle montre et reste dans l'écran (néerlandais, téléphone) ».
 * T17-80: « Chaque cadre jaune a son étiquette lisible ». LP-11: the Live's ▶ has its label on the screen.
 */
@RunWith(RobolectricTestRunner::class)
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

    private fun everyFrameHasItsLabel(what: String) {
        tap("help_labels_button")
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        val labels = tagged("help_label_")
        val controls = framed()
        assertTrue("$what: ${controls.size} controls framed", controls.size >= 5)
        val wrong = controls.mapNotNull { (id, r) ->
            val l = labels[id] ?: return@mapNotNull "$id framed at $r without a label"
            when {
                l.left < -0.5f || l.top < -0.5f || l.right > screen.right + 0.5f || l.bottom > screen.bottom + 0.5f -> "$id's label $l off the screen"
                apart(l, r) > NEAR -> "$id's label is ${apart(l, r)} px away from it"
                else -> null
            }
        }
        println("REPAIDE $what ${labels.size}/${controls.size} max=${controls.mapNotNull { (id, r) -> labels[id]?.let { apart(it, r) } }.maxOrNull()} $wrong")
        assertTrue("$what, ${labels.size} labels of ${controls.size}:\n${wrong.joinToString("\n")}", wrong.isEmpty())
    }

    private fun screen(lang: Lang, simple: Boolean, tab: String? = null) {
        h.start(simple = simple, lang = lang)
        tab?.let(::tap)
        everyFrameHasItsLabel("${if (simple) "Simple" else "Complet"} $lang ${tab.orEmpty()}")
    }

    @Test fun simpleDutch() = screen(Lang.NL, simple = true)

    @Test fun simpleFrench() = screen(Lang.FR, simple = true)

    @Test fun structureDutch() = screen(Lang.NL, simple = false)

    @Test fun soundsDutch() = screen(Lang.NL, simple = false, tab = "tab_Sons")

    @Test fun mixDutch() = screen(Lang.NL, simple = false, tab = "tab_Mix")

    @Test fun liveDutch() = screen(Lang.NL, simple = false, tab = "tab_Live")

    @Test fun liveFrench() = screen(Lang.FR, simple = false, tab = "tab_Live")

    @Test @Config(qualifiers = "w1280dp-h800dp-land") fun tabletRailDutch() = screen(Lang.NL, simple = false)

    @Test @Config(qualifiers = "w1280dp-h800dp-land") fun tabletSimpleDutch() = screen(Lang.NL, simple = true)

    @Test @Config(qualifiers = "w860dp-h400dp-land") fun lyingDownDutch() = screen(Lang.NL, simple = false)

    private companion object {
        /** « Touche presque »: less than half a label's height (about 22 px here). */
        const val NEAR = 10f
    }
}
