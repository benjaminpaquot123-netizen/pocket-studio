package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Note
import com.pocketstudio.model.track
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.withTrack
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Tour 11, S17 (seat t9-17 a, detroit chapter 5 « La cloche »): « Je le fais » on the long note's step went back to
 * notes already written, in a loop. Acceptance: « “Je le fais” sur l'étape de note longue fait la note une fois et
 * valide, sans boucler » : each touch aims at a note still missing (never one written), the notes written stay, and
 * once the missing ones are written the step ticks.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-port-xhdpi")
class T11S17LongNoteDoItTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun settle() = repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun key(n: Note) = n.pitch to n.start

    private fun doItLoop(level: TutoLevel, id: String) {
        val style = "detroit"
        val target = TutoTarget.of(style)!!
        val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        val step = steps.first { it.id == id }
        h.start(simple = level == TutoLevel.Facile, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == id) break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, current = id))
        })
        await("$id: the panel") { has("tuto_need") || has("tuto_do") }
        if (has("tuto_need")) {
            compose.onNodeWithTag("tuto_need", useUnmergedTree = true).performClick()
            settle()
        }
        val (track, all) = TutoChecks.ghostNotes(step, h.vm.project.value, target)!!
        val longNote = all.maxBy { it.length }
        // The user writes every dotted note but the long one and one other.
        val skip = setOf(key(longNote), key(all.first { it != longNote }))
        val mine = all.filter { key(it) !in skip }
        h.vm.session.edit { q -> val t = q.track(track); q.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes.filter { key(it) !in all.map(::key) } + mine))) }
        settle()
        repeat(3) { round ->
            if (has("tuto_folded_text") || has("tuto_next_folded") || has("tuto_need_folded")) {
                compose.onNodeWithTag("tuto_fold", useUnmergedTree = true).performClick()
                settle()
            }
            await("$id: « Je le fais » (round $round)") { has("tuto_do") }
            compose.onNodeWithTag("tuto_do", useUnmergedTree = true).performClick()
            settle()
            val p = h.vm.project.value
            val written = p.track(track).notes.notes.map(::key).toSet()
            assertTrue("$id round $round: notes written taken away", mine.all { key(it) in written })
            val (again, dotted) = TutoChecks.ghostNotes(step, p, target)!!
            assertEquals("$id round $round: the track shown", track, again)
            val toTouch = dotted.filter { key(it) !in written }.map(::key).toSet()
            assertEquals("$id round $round: « Je le fais » aims at the notes still missing, not the ones written", skip, toTouch)
        }
        // The missing ones written (the long one held): the step ticks.
        h.vm.session.edit { q -> val t = q.track(track); q.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes + all.filter { key(it) in skip }))) }
        settle()
        // The bars dotted now written: « Copier sur les mesures suivantes » writes the rest of the line.
        if (TutoChecks.need(step, h.vm.project.value, target) is TutoNeed.Copy) {
            val copy = listOf("tuto_need", "tuto_need_folded", "tuto_roll_copy").firstOrNull(::has)
            if (copy == null) {
                val tags = compose.onAllNodes(androidx.compose.ui.test.SemanticsMatcher("all") { true }, useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n -> n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null } }
                System.err.println("DIAG copyInSight=${TutoHints.copyInSight} panelTop=${TutoHints.panelTop} copy=${TutoHints.copy != null} step=${TutoHints.step} tags=$tags")
            }
            assertTrue("$id: « Copier » offered once the dotted bars are written", copy != null)
            compose.onNodeWithTag(copy!!, useUnmergedTree = true).performClick()
            settle()
        }
        assertTrue("$id: done once the missing notes are written: ${h.vm.project.value.track(track).notes.notes.map { "${it.pitch}@${it.start}/${it.length}" }} wanted ${all.map { "${it.pitch}@${it.start}/${it.length}" }}", TutoChecks.done(step, h.vm.project.value, target))
    }

    @Test
    fun proBellDoItAimsAtWhatIsMissing() = doItLoop(TutoLevel.Pro, "lead_do")

    @Test
    fun facileLongNoteDoItAimsAtWhatIsMissing() = doItLoop(TutoLevel.Facile, "lead_2")
}
