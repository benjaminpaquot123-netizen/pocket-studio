package com.pocketstudio.app.tuto

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Hit
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoLevel
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** S-tuto2-1: « Pendant une démo, « Chapitres » se tait, et une case touchée hors du panneau me dit que la démo joue, TalkBack aussi. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
internal class P65DemoTouchTest : P65Screen() {
    @Test
    fun chaptersIsOffWhileTheDemoShows() {
        for (open in listOf(true, false)) for (phase in TutoDemoPhase.entries) {
            var opened = 0
            show { TutoPanel(ui("techno", TutoLevel.Facile) { it.check.startsWith("lane:") }.copy(demo = phase, open = open), canShow = true, actions = TutoActions(chapters = { opened++ }), reducedMotion = true) }
            compose.onNode(hasTestTag("tuto_chapters")).performClick()
            assertEquals("open=$open $phase: the chapters came over the demonstration", 0, opened)
            assertTrue("open=$open $phase: TalkBack reads a button that is on", nodes("tuto_chapters").single().config.getOrNull(SemanticsProperties.Disabled) != null)
        }
        var opened = 0
        show { TutoPanel(ui("techno", TutoLevel.Facile) { it.check.startsWith("lane:") }, canShow = true, actions = TutoActions(chapters = { opened++ }), reducedMotion = true) }
        compose.onNode(hasTestTag("tuto_chapters")).performClick()
        assertEquals("no demonstration: the chapters open", 1, opened)
    }

    /** The caption read, and whether TalkBack says it by itself. */
    private fun caption(): Pair<String, Boolean> {
        val all = compose.onAllNodes(androidx.compose.ui.test.hasAnyAncestor(hasTestTag("tuto_demo_caption")), useUnmergedTree = true).fetchSemanticsNodes()
        val n = all.first { it.words().isNotEmpty() }
        return n.words() to (n.config.getOrNull(SemanticsProperties.LiveRegion) == LiveRegionMode.Polite)
    }

    @Test
    fun aCellTouchedOutsideSaysTheDemoPlays() {
        val scope = MainScope()
        try {
            val t = RepTuto1Course(scope, "techno", TutoLevel.Facile)
            t.goTo(t.ui.chapters.flatMap { it.steps }.first { it.check.startsWith("lane:") }.id)
            assertTrue("the demonstration starts", t.c.showMe())
            show { val u by t.c.ui.collectAsState(); TutoPanel(u!!, canShow = true, actions = TutoActions(), reducedMotion = true) }
            t.idle(20)
            compose.waitForIdle()
            assertEquals(TutoDemoPhase.SHOWING, t.ui.demo)
            assertEquals("Regarde, je le fais…", caption().first)
            // A cell of the grid touched: the project changes, the demonstration goes on.
            t.project.value = t.project.value.let { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(hits = l.hits + (3 to Hit())) else l })) }
            t.idle(20)
            compose.waitForIdle()
            assertEquals(TutoDemoPhase.SHOWING, t.ui.demo)
            assertEquals("La démo joue encore." to true, caption())
        } finally { scope.cancel() }
    }
}
