package com.pocketstudio.app.rhythm

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * Lot TUTO-4, TUTOA-17 (tour 9: t9-23#1 « le badge « FX » chevauche le nom des pads (Kick studyjny, Werbel) », 200 %;
 * t9-11#1, t9-31#1, Mode simple: « les pastilles « FX », « R 45 » chevauchent les noms (« Mid tom », « Drum rim ») »):
 * « Quand je regarde les pads, je lis chaque nom en entier, les pastilles FX et R ne le couvrent pas. » In the app, the
 * tuto open on the drums, every pad with effects of its own and a pan: each name's drawn lines start under the badges,
 * are whole (no line cut, no word lost) and stay inside the pad. Real fonts (NATIVE): the legacy ones measure « FX » 3 px
 * wide. Already right on the base since F047 (the room under the badges grows with the text size); with the room fixed
 * at 14 dp as before, FR and PL at 200 % go red (« name from -643, badges down to -631 »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T4PadNamesClearOfFxTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.cells = null
        TutoHints.notes = null
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 20_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    /** Where a node is laid out, even when the page has scrolled it out of sight. */
    private fun rect(n: SemanticsNode) = androidx.compose.ui.geometry.Rect(n.positionInWindow, androidx.compose.ui.geometry.Size(n.size.width.toFloat(), n.size.height.toFloat()))

    private fun check(simple: Boolean, lang: Lang) {
        val target = TutoTarget.of("jump_up")!!
        h.start(simple = simple, lang = lang, build = {
            session.edit {
                val start = target.blank()
                val channels = start.mixer.channels.toMutableList()
                for (lane in start.drums.lanes.indices) channels[Mixer.padChannel(lane)] = channels[Mixer.padChannel(lane)].let { c -> c.copy(sends = c.sends.mapIndexed { i, v -> if (i == 0) 0.3f else v }) }
                start.copy(drums = start.drums.copy(lanes = start.drums.lanes.mapIndexed { i, l -> l.copy(pan = if (i % 2 == 0) 0.45f else -1f) }), mixer = start.mixer.copy(channels = channels))
            }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("jump_up", TutoLevel.Pro, current = "snare_do"))
        })
        await("the pads") { has("tuto_need") && has("pad_0") }
        repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
        val fx = compose.onAllNodesWithContentDescription(com.pocketstudio.model.i18n.tr("  Effets du pad").trim(), useUnmergedTree = true).fetchSemanticsNodes().map { rect(it) }
        val pads = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("a pad") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("pad_\\d+")) == true }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("pad_\\d+")) == true }
        val seen = pads.count { rect(it).height >= 4f }
        assertTrue("$lang: ${pads.size} pads, $seen in sight: ${pads.map { it.config[SemanticsProperties.TestTag] + " " + rect(it) }}", seen >= 8)
        val bad = pads.mapNotNull { pad ->
            val tag = pad.config[SemanticsProperties.TestTag]
            val box = rect(pad)
            if (box.height < 4f) return@mapNotNull null
            val badge = fx.firstOrNull { box.contains(it.center) } ?: return@mapNotNull "$tag: no FX badge"
            fun walk(n: SemanticsNode): SemanticsNode? =
                if (n.config.contains(SemanticsActions.GetTextLayoutResult) && n.config.getOrNull(SemanticsProperties.ContentDescription) == null) n
                else n.children.firstNotNullOfOrNull { walk(it) }
            val node = walk(pad) ?: return@mapNotNull "$tag: no name"
            val layout = mutableListOf<TextLayoutResult>().also { node.config[SemanticsActions.GetTextLayoutResult].action!!(it) }.first()
            val text = layout.layoutInput.text.text
            val y = node.positionInWindow.y
            val top = y + layout.getLineTop(0)
            val last = layout.lineCount - 1
            val whole = !layout.hasVisualOverflow && (0..last).none { layout.isLineEllipsized(it) } && layout.getLineEnd(last, visibleEnd = true) >= text.length
            val bottom = y + layout.getLineBottom(last)
            when {
                top < badge.bottom - 1f -> "$tag « $text »: name from $top, badges down to ${badge.bottom}"
                !whole -> "$tag « $text »: cut"
                bottom > box.bottom + 1f -> "$tag « $text »: past the pad ($bottom > ${box.bottom})"
                else -> null
            }
        }
        assertTrue("$lang: $bad", bad.isEmpty())
    }

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2f)
    fun polishAt200() = check(simple = false, lang = Lang.PL)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun polishAt130() = check(simple = false, lang = Lang.PL)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
    fun englishSimpleAt130() = check(simple = true, lang = Lang.EN)

    @Test
    @Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2f)
    fun frenchSimpleAt200() = check(simple = true, lang = Lang.FR)

    @Test
    @Config(qualifiers = "w411dp-h914dp-port-xxhdpi")
    fun englishSimple() = check(simple = true, lang = Lang.EN)
}
