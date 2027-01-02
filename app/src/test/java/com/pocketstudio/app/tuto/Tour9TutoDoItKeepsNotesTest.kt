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
 * Tour 9, series 2 (Pro, chapter 7 « Les accords »): « Je le fais » touched with some of the chords' notes already
 * written took them away. Acceptance: « j'ai écrit une partie des notes, je touche « Je le fais » : mes notes sont
 * toujours là, sur la piste qu'on me montre ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp-port-hdpi")
class Tour9TutoDoItKeepsNotesTest {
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

    private fun keepsNotes(style: String, id: String) {
        val target = TutoTarget.of(style)!!
        val steps = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }
        val step = steps.first { it.id == id }
        h.start(simple = false, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == id) break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, current = id))
        })
        await("$style/$id: the panel") { has("tuto_need") || has("tuto_do") }
        // The track to write on, made by the step's own button when it is not there yet.
        if (has("tuto_need")) {
            compose.onNodeWithTag("tuto_need", useUnmergedTree = true).performClick()
            settle()
        }
        val (track, ghosts) = TutoChecks.ghostNotes(step, h.vm.project.value, target)!!
        assertTrue("$style/$id: notes to write", ghosts.size >= 3)
        // The user wrote some of them (not all: the step is not done).
        val mine: List<Note> = ghosts.take(2)
        h.vm.session.edit { q -> val t = q.track(track); q.withTrack(t.copy(notes = t.notes.copy(notes = t.notes.notes + mine))) }
        settle()
        val written = h.vm.project.value.track(track).notes.notes
        assertTrue("$style/$id: written", written.containsAll(mine))
        // The panel folded out of the roll's way: opened again, as the user does to find « Je le fais ».
        if (has("tuto_folded_text") || has("tuto_next_folded") || has("tuto_need_folded")) {
            compose.onNodeWithTag("tuto_fold", useUnmergedTree = true).performClick()
            settle()
        }
        val shown = listOf("tuto_do", "tuto_need", "tuto_mark", "tuto_next", "tuto_fold", "tuto_prev").filter { has(it) }
        await("$style/$id: « Je le fais » (shown: $shown)") { has("tuto_do") }
        compose.onNodeWithTag("tuto_do", useUnmergedTree = true).performClick()
        settle()
        val p = h.vm.project.value
        assertTrue("$style/$id: « Je le fais » took the notes written away: ${p.track(track).notes.notes} (had $written)", p.track(track).notes.notes.containsAll(mine))
        assertEquals("$style/$id: the roll shows the track written on", track, h.vm.selectedTrack.value)
    }

    @Test
    fun jumpUpChordsKeepTheNotesWritten() = keepsNotes("jump_up", "pad_do")

    @Test
    fun technoChordsKeepTheNotesWritten() = keepsNotes("techno", "pad_do")
}
