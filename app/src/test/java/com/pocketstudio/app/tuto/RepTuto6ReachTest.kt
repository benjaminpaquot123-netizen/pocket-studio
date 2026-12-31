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
import com.pocketstudio.model.allScenes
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

/** Lot REP-TUTO-6, in the whole app. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w800dp-h360dp-land-hdpi")
class RepTuto6ReachTest {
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

    /** Defect 7a: « J'ajoute mes parties à la suite sans refaire défiler. » */
    private fun addsInARow() {
        val target = TutoTarget.of("techno")!!
        val step = TutoCourse.of("techno")!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }.first { it.id == "song_order" }
        start("techno", "song_order", upTo("techno", "song_order").copy(song = emptyList()))
        click("tuto_do")
        if (!has("tuto_folded_text") && has("tuto_fold")) click("tuto_fold")
        val lost = mutableListOf<String>()
        for (label in TutoChecks.orderOf(step, h.vm.project.value).first) {
            val i = h.vm.project.value.allScenes.indexOfFirst { it.label == label }
            assertTrue("no part « $label »", i >= 0)
            val tag = "add_part_$i"
            if (!underTheFinger(tag)) {
                lost += "$label ${nodes(tag).firstOrNull()?.let { "${it.positionInRoot} ${it.boundsInRoot}" }}"
                compose.onAllNodesWithTag(tag).onFirst().performScrollTo()
            }
            click(tag)
        }
        assertTrue("the parts are all in: ${h.vm.project.value.song.size}", TutoChecks.done(step, h.vm.project.value, target))
        assertTrue("out of the finger's reach: $lost, panel ${nodes("tuto_panel").first().boundsInRoot}", lost.isEmpty())
    }

    @Test fun everyPartIsAddedWithoutASwipeLyingDown() = addsInARow()
    @Test @Config(qualifiers = "w360dp-h780dp-xhdpi") fun everyPartIsAddedWithoutASwipeOnASmallPhone() = addsInARow()

    /** Defect 7b: « Je lis le réglage à toucher sans déplier. » */
    @Test fun theKnobLeftIsReadOnTheFoldedLine() {
        start("techno", "lead_knobs", upTo("techno", "lead_knobs"))
        click("tuto_do")
        if (!has("tuto_folded_text")) click("tuto_fold")
        val untouched = words("tuto_folded_text")
        assertTrue("nothing turned yet, the way there first: $untouched", untouched.startsWith("À toi"))
        h.vm.session.edit { p ->
            val t = p.track(TutoChecks.trackFor(p, "lead")!!)
            p.withTrack(TutoChecks.withKnob(t, SynthPatch.CUTOFF, (TutoChecks.knobValue(t, SynthPatch.CUTOFF)!! + 0.2f).coerceAtMost(1f)))
        }
        repeat(20) { tick() }
        assertTrue("the knob left, first: ${words("tuto_folded_text")}", words("tuto_folded_text").startsWith("Résonance"))
    }
}
