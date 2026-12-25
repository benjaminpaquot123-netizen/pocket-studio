package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onRoot
import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Tour 9, series 3, T34 redo ( seat lotT/a: French, Simple, 360 dp, 130 %, chapter 9 step 1): the song's map got a
 * sliver of the panel, its « Énergie » line drawn over « ▸ Pourquoi ? » and the rest under it. « Rien de l'écran ne
 * transparaît à travers le panneau du tuto. » The map in the panel is whole or not there, never drawn over its neighbours;
 * the step's words keep a line in sight and « Pourquoi ? » stays whole under it (Spanish at 200 %: the words had none).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T9S3MapWholeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "techno"

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 2000) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }

    private fun all(): List<SemanticsNode> {
        val out = ArrayList<SemanticsNode>()
        // What is laid out only: a line the map leaves out (measured, not placed) is not on the screen.
        fun walk(n: SemanticsNode) { out += n; n.children.filter { it.layoutInfo.isPlaced }.forEach(::walk) }
        walk(compose.onRoot(useUnmergedTree = true).fetchSemanticsNode())
        return out
    }
    private fun tag(n: SemanticsNode) = n.config.getOrNull(SemanticsProperties.TestTag)

    private fun check(font: Float, lang: Lang, simple: Boolean, level: TutoLevel, screen: String = "w360dp-h780dp-port-hdpi", mapWanted: Boolean = false) {
        RuntimeEnvironment.setQualifiers(screen)
        RuntimeEnvironment.setFontScale(font)
        val chapters = TutoCourse.of(style)!!.chaptersFor(level)
        val chapter = chapters.indexOfFirst { it.map } + 1
        val ch = chapters[chapter - 1]
        val done = chapters.take(chapter - 1).flatMap { it.steps }.map { it.id }.toSet()
        TutoTestHooks.kitOffer = false
        h.start(simple = simple, lang = lang, build = {
            session.edit { TutoAnchor.built(TutoTarget.of(style)!!.blank(), style, level, chapter)!! }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = done, current = ch.steps[0].id))
        })
        settle(3000)
        val what = "$lang ${(font * 100).toInt()} % ${if (simple) "Simple" else "Pro"}, chapter $chapter"
        val nodes = all()
        // The step's words keep a line in sight (Spanish at 200 %: the map took the whole room, the words none).
        val text = nodes.first { tag(it) == "tuto_text" }.boundsInRoot
        assertTrue("$what: the step's words are out of sight ($text) under the map", text.height >= 30f)
        val map = nodes.firstOrNull { tag(it) == "tuto_map" }?.takeIf { it.boundsInRoot.height > 0f }
        // Where the room holds it (a tablet), the map is there: it is only left out while the panel is too small.
        if (map == null) { assertTrue("$what: no map though the room holds it", !mapWanted); return }
        val r = map.boundsInRoot
        // Every line it shows inside it, wholly (the names of the colours, its last line, among them when shown): a map
        // measured shorter than itself spills out of it.
        for (n in nodes.filter { tag(it)?.startsWith("tuto_map_") == true }) {
            val nr = n.boundsInRoot
            assertTrue("$what: the map is cut (map $r, ${tag(n)} $nr of ${n.size.height} px)", nr.bottom <= r.bottom + 1f && nr.height >= n.size.height - 1f)
        }
        assertTrue("$what: the map without its parts", nodes.any { tag(it)?.let { t -> t.startsWith("tuto_map_block_") || t.startsWith("tuto_map_lit_") } == true })
        // Nothing of the panel's own lines drawn over the map, and « Pourquoi ? » whole under it.
        val over = nodes.filter { n ->
            val t = tag(n)
            t != null && !t.startsWith("tuto_map") && t.startsWith("tuto_") && t != "tuto_panel" && n.size.height > 0 &&
                n.boundsInRoot.overlaps(r.deflate(1f)) && !n.boundsInRoot.contains(r.center) && !contains(n.boundsInRoot, r)
        }
        assertTrue("$what: drawn over the map ($r): ${over.map { tag(it) + " " + it.boundsInRoot }}", over.isEmpty())
        nodes.firstOrNull { tag(it) == "tuto_why" }?.let { w ->
            assertTrue("$what: « Pourquoi ? » squeezed under the map (${w.boundsInRoot}, ${w.size.height} px)", w.boundsInRoot.height >= 30f)
        }
    }

    private fun contains(outer: Rect, inner: Rect) = outer.left <= inner.left + 1f && outer.top <= inner.top + 1f && outer.right >= inner.right - 1f && outer.bottom >= inner.bottom - 1f

    @Test
    fun frenchSimpleAt130() = check(1.3f, Lang.FR, true, TutoLevel.Facile)

    @Test
    fun germanProAt130() = check(1.3f, Lang.DE, false, TutoLevel.Pro)

    @Test
    fun spanishSimpleAt200() = check(2f, Lang.ES, true, TutoLevel.Facile)

    /** A tablet at 130 %: room enough, the map is there, whole. */
    @Test
    fun frenchSimpleAt130OnATablet() = check(1.3f, Lang.FR, true, TutoLevel.Facile, "w800dp-h1280dp-port-hdpi", mapWanted = true)

    @Test
    fun germanProAt130OnATablet() = check(1.3f, Lang.DE, false, TutoLevel.Pro, "w600dp-h1006dp-port-hdpi", mapWanted = true)
}
