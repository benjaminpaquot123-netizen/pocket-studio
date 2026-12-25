package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.flow.MutableStateFlow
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
 * Tour 9, lot « tuto-fix-0.22.1 » (T24, seat lotT/e: German, 360 dp, 130 %, Pro): on the tempo step the open panel, its kit
 * offer pinned under the words, rose over the top bar and hid the « 120 BPM » chip the step asks to touch. « À 130 % sur un
 * petit téléphone, la puce BPM et « Remplir » restent visibles au-dessus du panneau du tuto. » The open panel's top stays
 * below the top bar (the tempo chip whole above it), in French and German, Simple and Pro; at 200 % (German, kick step),
 * the panel never covers the whole screen.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour9TutoPanelBelowTopTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val style = "techno"
    private val target = TutoTarget.of(style)!!

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        TutoTestHooks.packs = null
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 2000) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun bounds(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot

    /** Opens [style]'s course at [level] on the first step whose check is [check], the steps before it done, the kit offered. */
    private fun start(font: Float, lang: Lang, simple: Boolean, level: TutoLevel, check: String, byId: Boolean = false) {
        RuntimeEnvironment.setQualifiers("w360dp-h780dp-port-hdpi")
        RuntimeEnvironment.setFontScale(font)
        val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        val i = all.indexOfFirst { if (byId) it.id == check else it.check == check }
        check(i >= 0) { "no « $check » step" }
        val s = target.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        TutoTestHooks.packs = MutableStateFlow(PacksUi(IndexState.Ready(PackIndex(ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }))))
        h.start(simple = simple, lang = lang, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, done = all.take(i).map { it.id }.toSet(), current = all[i].id))
        })
        settle(3000)
    }

    private fun assertBelowTempo(what: String) {
        assertTrue("$what: no panel", has("tuto_panel"))
        val panel = bounds("tuto_panel")
        val chip = bounds("top_tempo")
        assertTrue("$what: the panel's top at ${panel.top} covers the tempo chip (bottom ${chip.bottom}; kit ${has("tuto_kit")}, open ${has("tuto_do")})", panel.top >= chip.bottom - 1f)
    }

    @Test
    fun germanProAt130() {
        start(1.3f, Lang.DE, false, TutoLevel.Pro, "tempo")
        assertBelowTempo("de, Pro, 130 %")
    }

    @Test
    fun frenchSimpleAt130() {
        start(1.3f, Lang.FR, true, TutoLevel.Facile, "tempo")
        assertBelowTempo("fr, Simple, 130 %")
    }

    @Test
    fun germanKickAt200LeavesTheTop() {
        val first = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "kick_do" }
        start(2f, Lang.DE, false, TutoLevel.Pro, first.id, byId = true)
        assertBelowTempo("de, Pro, 200 %, ${first.id}")
    }
}
