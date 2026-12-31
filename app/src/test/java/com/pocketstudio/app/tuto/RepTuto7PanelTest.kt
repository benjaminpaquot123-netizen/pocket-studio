package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot REP-TUTO-7, 2, in the whole app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w393dp-h851dp-xhdpi")
class RepTuto7PanelTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After fun end() {
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
        RuntimeEnvironment.setFontScale(1f)
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun has(tag: String) = nodes(tag).isNotEmpty()
    private fun tick() {
        // The tutorial looks at the song on a thread of its own, in real time: this clock runs ahead of it otherwise.
        Thread.sleep(20)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
    }
    private fun click(tag: String) {
        compose.onAllNodesWithTag(tag).onFirst().performClick()
        repeat(20) { tick() }
    }
    private fun words(n: SemanticsNode): String =
        (n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.map(::words)).filter { it.isNotBlank() }.joinToString(" ")
    private fun words(tag: String) = nodes(tag).joinToString(" ", transform = ::words)

    private fun start(style: String, id: String, project: Project) {
        TutoTestHooks.kitOffer = false
        h.start(simple = false, build = {
            session.edit { project }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, done = emptySet(), current = id))
        })
        repeat(20) { tick() }
    }

    /** « Je lis quoi faire sans devoir toucher « Lire ». »: the part just made is still said, after the instruction. */
    private fun afterTheDropIsMadeIReadWhatToDraw() {
        start("acid_techno", "filter", TutoTarget.of("acid_techno")!!.blank())
        if (!has("tuto_text")) click("tuto_fold")
        click("tuto_need")
        val wanted = "automatise la « Coupure »"
        fun unfolded() = assertTrue("unfolded: « $wanted »; read: ${words("tuto_panel")}", wanted in words("tuto_text"))
        fun folded() {
            assertTrue("folded: « $wanted »; read: ${words("tuto_folded_text")}", wanted in words("tuto_folded_text"))
            // Drawn, not only in the text: the line is cut at two rows.
            val t = compose.onAllNodesWithTag("tuto_folded_text", useUnmergedTree = true).fetchSemanticsNodes().first()
            val l = laidOut(t).first { wanted in it.layoutInput.text.text }
            val end = l.layoutInput.text.text.indexOf(wanted) + wanted.length
            assertTrue("folded: « $wanted » is cut at ${l.getLineEnd(l.lineCount - 1, visibleEnd = true)}", l.getLineEnd(l.lineCount - 1, visibleEnd = true) >= end)
        }
        if (has("tuto_text")) { unfolded(); click("tuto_fold"); folded() } else { folded(); click("tuto_fold"); unfolded() }
        assertTrue("the part made is still said; read: ${words("tuto_panel")}", "Partie « Drop » créée" in words("tuto_panel"))
    }

    private fun laidOut(n: SemanticsNode): List<TextLayoutResult> =
        ArrayList<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) } + n.children.flatMap(::laidOut)

    @Test fun afterTheDropIsMadeIReadWhatToDrawFolded() = afterTheDropIsMadeIReadWhatToDraw()
    @Test @Config(qualifiers = "w360dp-h640dp-xhdpi") fun afterTheDropIsMadeIReadWhatToDrawFoldedSmall() = afterTheDropIsMadeIReadWhatToDraw()
}
