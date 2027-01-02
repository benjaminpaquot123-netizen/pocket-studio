package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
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
 * T18-14, V1-023 « Je touche « Je le fais » : le panneau se replie, et la case à adoucir est visible et marquée. »: the boom
 * bap's snares all hit but its two ghosts too loud, both on bar 2, in the whole app.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class T1814DouxTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After fun end() {
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
    }

    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
    private fun tick() {
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
    }

    private fun loud(p: Project, lane: Int) = p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l ->
        if (i == lane) l.copy(hits = l.hits.mapValues { (_, hit) -> hit.copy(velocity = 1f) }) else l
    }))

    /** « Je le fais » with every snare laid loud; the cells still to soften, from 0. */
    private fun doIt(): Set<Int> {
        TutoTestHooks.kitOffer = false
        val target = TutoTarget.of("boom_bap")!!
        val steps = TutoCourse.of("boom_bap")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val done = steps.takeWhile { it.id != "snare_do" }
        val step = steps[done.size]
        var asked = emptySet<Int>()
        h.start(simple = false, build = {
            var p = target.blank()
            for (s in done) if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            p = TutoChecks.show(step, p, target)!!
            val lane = TutoChecks.padOf(step, p, target)!!
            p = loud(p, lane)
            asked = TutoChecks.loudToSoften(step, p, target)[lane].orEmpty()
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("boom_bap", TutoLevel.Pro, done = done.map { it.id }.toSet(), current = "snare_do"))
        })
        repeat(20) { tick() }
        assertTrue("witness: two ghosts to soften, both on bar 2: $asked", asked.size == 2 && asked.all { it in 16..31 })
        compose.onAllNodesWithTag("tuto_do").onFirst().performClick()
        repeat(20) { tick() }
        return asked
    }

    private fun marked() {
        val asked = doIt()
        val top = nodes("tuto_panel").first().boundsInRoot.top
        val marks = nodes("tuto_soften")
        assertEquals("each hit to soften is marked, on its bar", asked.size, marks.size)
        val cut = marks.filter { it.boundsInRoot.height < it.size.height - 1 || it.boundsInRoot.width < it.size.width - 1 || it.boundsInRoot.bottom > top + 1 }
        assertEquals("every mark whole over the panel (top $top)", emptyList<Rect>(), cut.map { it.boundsInRoot })
        assertEquals("one of them is ringed: the one to begin with", 1, nodes("tuto_hint_ring").size)
        for (c in asked) {
            val said = compose.onAllNodesWithTag("step_$c").fetchSemanticsNodes().first().config.getOrNull(SemanticsProperties.StateDescription).orEmpty()
            assertTrue("TalkBack says cell $c is to soften: « $said »", "à adoucir" in said)
        }
    }

    @Test fun theHitToSoftenIsMarkedOverTheFoldedPanel() = marked()

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xhdpi")
    fun theHitToSoftenIsMarkedOverTheFoldedPanelLyingDown() = marked()
}
