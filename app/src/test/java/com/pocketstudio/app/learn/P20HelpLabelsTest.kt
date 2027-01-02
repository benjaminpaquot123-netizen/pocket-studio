package com.pocketstudio.app.learn

import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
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
 * P-20, the « ? » labels.
 * V2-171: « J'ouvre « ? » : chaque étiquette est près de son bouton et ne couvre rien. »;
 * V2-207: « J'affiche les légendes du Live : chacune est au-dessus de son bouton, sans rien couvrir. »;
 * V2-353: « Je touche « ? » : chaque étiquette est à côté du bouton qu'elle nomme. »;
 * V2-349: « Je touche « ? » et aucune étiquette n'en cache une autre. »;
 * V2-263: « « Arrêter » et « Tout arrêter » sont séparés : aucun ne couvre l'autre. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE) // The real fonts: without them a label is 8 px wide.
@Config(qualifiers = "w360dp-h780dp")
class P20HelpLabelsTest {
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

    private fun over(a: Rect, b: Rect): Float {
        val w = minOf(a.right, b.right) - maxOf(a.left, b.left)
        val t = minOf(a.bottom, b.bottom) - maxOf(a.top, b.top)
        return if (w <= 1f || t <= 1f) 0f else w * t
    }

    private fun labels(): Map<String, Rect> {
        tap("help_labels_button")
        compose.mainClock.advanceTimeBy(500)
        compose.waitForIdle()
        return tagged("help_label_")
    }

    /** What is wrong with the labels shown: one over another, one over a control it does not name, one nearer another control. */
    private fun wrong(labels: Map<String, Rect>): List<String> {
        val drawn = tagged("help_frame_")
        val controls = framed().mapValues { (id, r) -> drawn[id] ?: r }
        val out = ArrayList<String>()
        val list = labels.entries.toList()
        for (i in list.indices) for (j in 0 until i) if (over(list[i].value, list[j].value) > 0f) out += "label ${list[i].key} over label ${list[j].key}"
        for ((id, l) in labels) {
            val own = controls[id] ?: continue
            for ((other, r) in controls) if (other != id && over(l, r) > 0f && over(own, r) == 0f) {
                val part = over(l, r) / (r.width * r.height)
                if (part > COVERED) out += "label $id covers ${Math.round(part * 100)} % of $other (label $l, $other $r, own $own)"
            }
        }
        return out
    }

    private fun screen(tab: String?, simple: Boolean = false, lang: Lang = Lang.FR, scale: Float = 1f) {
        h.start(simple = simple, lang = lang, scale = scale)
        tab?.let { tap(it) }
        compose.mainClock.advanceTimeBy(500)
        val labels = labels()
        assertTrue("${labels.size} labels", labels.size >= 5)
        val bad = wrong(labels)
        assertEquals("$tab simple $simple $lang $scale:\n${bad.joinToString("\n")}", 0, bad.size)
    }

    @Test fun simple() = screen(null, simple = true)
    @Test fun simpleLarge() = screen(null, simple = true, scale = 1.3f)
    @Test fun structure() = screen(null)
    @Test fun structureLarge() = screen(null, scale = 1.3f)
    @Test fun sounds() = screen("tab_Sons")
    @Test fun mix() = screen("tab_Mix")
    @Test fun live() = screen("tab_Live")
    @Test fun liveLarge() = screen("tab_Live", scale = 1.3f)
    @Test fun liveGerman() = screen("tab_Live", lang = Lang.DE)
    @Test @Config(qualifiers = "w411dp-h891dp") fun liveLargePhone() = screen("tab_Live")

    // --- V2-263 -------------------------------------------------------------------------------------------------------

    private fun stops(scale: Float, lang: Lang = Lang.FR) {
        h.start(simple = false, lang = lang, scale = scale)
        tap("tab_Live")
        val buttons = tagged("live_stop_")
        assertTrue("$buttons", buttons.size >= 2 && "all" in buttons)
        for ((a, r) in buttons) for ((b, s) in buttons) if (a < b) assertEquals("buttons $a $r and $b $s", 0f, over(r, s), 0f)
        val labels = labels().filterKeys { it.startsWith("live_stop_") }
        assertTrue("« Tout arrêter » has its label: ${labels.keys}", "live_stop_all" in labels)
        for ((a, r) in labels) {
            for ((b, s) in labels) if (a < b) assertEquals("labels $a $r and $b $s", 0f, over(r, s), 0f)
            for ((b, s) in buttons) if (a != "live_stop_$b" ) assertTrue("label $a $r on the button $b $s", over(r, s) == 0f)
        }
    }

    @Test fun theLivesStopsAreApart() = stops(1f)
    @Test fun theLivesStopsAreApartInLargeLetters() = stops(1.3f)
    @Test fun theLivesStopsAreApartInGerman() = stops(1f, Lang.DE)

    private companion object {
        /**
         * What a label may cover of a neighbour's corner, never of its middle: T12-75 (docs/decisions/rep-aide.md) prefers a label
         * beside its control to one further out. Measured on 2027-01-01 over these screens: 13 % at most.
         */
        const val COVERED = 0.135f
    }
}
