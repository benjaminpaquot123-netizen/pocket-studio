package com.pocketstudio.app

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.TextLayoutResult
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/**
 * V1-088, in the whole app: « Lettres à 200 % : je lis le nom de chaque onglet du bas. » The seat saw them become dots
 * after chapter 7 of the tutorial: the panel over the bar left it 10.7 dp instead of 48.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-xxhdpi")
class C18t44BarTutoTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
    }

    @Test
    fun appSize200() = everyChapter(2f)

    @Test
    @Config(fontScale = 2f)
    fun phoneFont200() = everyChapter(1f)

    private fun everyChapter(scale: Float) {
        val target = TutoTarget.of("house")!!
        val chapters = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile)
        val last = chapters.drop(7).first()
        h.start(simple = true, scale = scale, build = {
            var p = target.blank()
            for (s in chapters.take(7).flatMap { it.steps }) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, current = last.steps.first().id))
        })
        h.awaitTag("space_bar")
        repeat(20) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100)); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
        val panel = listOf("tuto_panel", "tuto_fold").filter { compose.onAllNodesWithTag(it, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
        assert(panel.isNotEmpty()) { "the tutorial is not on screen" }
        compose.onRoot().captureRoboImage("screenshots/c18t-44/bar_tuto_$scale.png")
        val dp = compose.activity.resources.displayMetrics.density
        val bad = ArrayList<String>()
        val bar = compose.onNodeWithTag("space_bar", useUnmergedTree = true).fetchSemanticsNode()
        val said = names(bar).map { n ->
            val out = ArrayList<TextLayoutResult>()
            n.config[SemanticsActions.GetTextLayoutResult].action!!(out)
            val r = out.first()
            val word = r.layoutInput.text.text
            val line = (r.getLineBottom(0) - r.getLineTop(0)) / dp
            if (n.boundsInRoot.height + 0.5f < n.size.height) bad += "$word cut: ${n.boundsInRoot} of ${n.size}"
            if (r.isLineEllipsized(r.lineCount - 1) || r.hasVisualOverflow) bad += "$word with « … »"
            if (line < 9f) bad += "$word: a line of $line dp"
            "$word $line"
        }
        val high = bar.boundsInRoot.height / dp
        println("C18T44 edge tuto $scale: bar $high dp, $said")
        if (said.size < 4) bad += "names: $said"
        if (high < 48f) bad += "the bar is $high dp high"
        assertEquals("the names of the tabs", emptyList<String>(), bad)
    }

    private fun names(n: SemanticsNode): List<SemanticsNode> =
        (if (SemanticsActions.GetTextLayoutResult in n.config) listOf(n) else emptyList()) + n.children.flatMap { names(it) }
}
