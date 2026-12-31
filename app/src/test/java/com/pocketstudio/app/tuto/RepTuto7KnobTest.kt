package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Project
import com.pocketstudio.model.SynthPatch
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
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

/** Lot REP-TUTO-7, the tester's way to the second knob of a sound step (six gestures lying down). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-hdpi")
class RepTuto7KnobTest {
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

    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.takeWhile { it.id != id })
            if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
        return p
    }

    /** The centre of [tag]'s first button is on the screen, above the tuto's panel: a finger gets it without a swipe. */
    private fun underTheFinger(tag: String): Boolean {
        val n = nodes(tag).firstOrNull() ?: return false
        val y = n.positionInRoot.y + n.size.height / 2f
        return n.boundsInRoot.height > 0f && y in n.boundsInRoot.top..n.boundsInRoot.bottom && y < nodes("tuto_panel").first().boundsInRoot.top
    }

    private fun turn(up: Float) = h.vm.session.edit { p ->
        val t = p.track(TutoChecks.trackFor(p, "lead")!!)
        p.withTrack(TutoChecks.withKnob(t, SynthPatch.CUTOFF, TutoChecks.knobValue(t, SynthPatch.CUTOFF)!! + up))
    }
    private val cutoff = "tuto_knob_${SynthPatch.CUTOFF}"
    private val resonance = "tuto_knob_${SynthPatch.RESONANCE}"

    /** « Le premier bouton réglé, le suivant vient sous mon doigt. » */
    private fun theNextKnobComes() {
        start("techno", "lead_knobs", upTo("techno", "lead_knobs"))
        click("tuto_do")
        if (!has("tuto_folded_text")) click("tuto_fold")
        // The tester's screen: « Coupure » in sight, « Résonance » not.
        compose.onAllNodesWithTag(cutoff).onFirst().performScrollTo()
        repeat(5) { tick() }
        assertTrue("both ringed at first", has(cutoff) && has(resonance))
        // The finger still turning, far past what is asked: nothing moves under it.
        val before = nodes(cutoff).first().positionInRoot.y
        repeat(12) { turn(if (it == 0) 0.17f else 0.002f); repeat(2) { tick() } }
        assertTrue("the page moved under the finger", has(cutoff) && nodes(cutoff).first().positionInRoot.y == before)
        repeat(30) { tick() }
        assertTrue("the knob done keeps its ring", !has(cutoff))
        assertTrue("the knob left, not under the finger: ${nodes(resonance).map { it.positionInRoot to it.boundsInRoot }}, panel ${nodes("tuto_panel").first().boundsInRoot}", underTheFinger(resonance))
        // Turned back down: it is asked again, its ring too.
        turn(-0.19f)
        repeat(30) { tick() }
        assertTrue("the knob undone has no ring", has(cutoff) && has(resonance))
    }

    @Test fun theNextKnobComesLyingDown() = theNextKnobComes()
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun theNextKnobComesOnASmallPhone() = theNextKnobComes()
}
