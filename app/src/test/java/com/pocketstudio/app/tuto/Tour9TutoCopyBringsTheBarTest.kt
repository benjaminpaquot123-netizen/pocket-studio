package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.track
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Tour 9, T4 (techno, Pro, « bass_end »): after « Copier » the roll went to the next note to write (bar 4, the low
 * « Fa# ») and left the other one of that time, the « Fa » an octave over it, above the rows: « Touche ici » once more.
 * The roll moved by the tutorial's own button counts as a touch on the line: every dotted note of the time in sight.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class Tour9TutoCopyBringsTheBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val t = NoteClip.TICKS_PER_STEP

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun node(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
    private fun text(tag: String) = node(tag).config[SemanticsProperties.Text].joinToString()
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

    private fun leftNotes(): List<Note> {
        val (track, dotted) = TutoHints.notes!!
        val written = h.vm.project.value.track(track).notes.notes
        return dotted.filter { d -> written.none { it.pitch == d.pitch && it.start == d.start } }.sortedWith(compareBy({ it.start }, { -it.pitch }))
    }

    /** [n] drawn whole in the roll, above the tutorial's panel. */
    private fun whole(n: Note): Boolean {
        val track = TutoHints.notes!!.first
        val canvas = node("piano_roll")
        val view = node("roll_view").boundsInRoot
        val bottom = minOf(node("tuto_panel").boundsInRoot.top, view.bottom)
        val rowPx = canvas.size.height / (108 - 24 + 1f)
        val stepPx = canvas.size.width / h.vm.project.value.track(track).notes.steps.toFloat()
        val y = canvas.positionInRoot.y + (108 - n.pitch) * rowPx
        val x = canvas.positionInRoot.x + n.start / t.toFloat() * stepPx
        val grid = canvas.boundsInRoot
        return y >= view.top - 1f && y + rowPx <= bottom + 1f && x >= grid.left - 1f && x + stepPx <= grid.right + 1f
    }

    private fun afterTheCopyBothNotesOfTheTimeAreInSight() {
        val style = "techno"
        val target = TutoTarget.of(style)!!
        h.start(simple = false, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Pro, current = "bass_end"))
        })
        await("the panel") { has("tuto_need") }
        compose.onNodeWithTag("tuto_need").performClick()
        await("the dotted notes") { has("piano_roll") && TutoHints.notes?.second?.isNotEmpty() == true }
        settle()
        val step = TutoCourse.of(style)!!.chapters.flatMap { it.steps }.first { it.id == "bass_end" }
        var guard = 0
        // Bar 1 written by hand, until « Copier » (the course's own rule).
        while (TutoChecks.need(step, h.vm.project.value, target) !is TutoNeed.Copy && guard++ < 40) {
            h.vm.addNote(leftNotes().first())
            settle()
        }
        assertTrue("bar 1 written reaches « Copier » ($guard notes)", TutoChecks.need(step, h.vm.project.value, target) is TutoNeed.Copy)
        await("« Copier » on the roll") { has("tuto_roll_copy") }
        compose.onNodeWithTag("tuto_roll_copy", useUnmergedTree = true).performClick()
        await("the notes to write after the copy") { !has("tuto_roll_copy") && leftNotes().isNotEmpty() }
        settle()
        val fa = leftNotes().firstOrNull { it.pitch == 53 && it.start == 62 * t }
        assertTrue("the « Fa » of bar 4 (step 62) left to write: ${leftNotes()}", fa != null)
        val said = text("tuto_notes_left_text")
        assertTrue("after « Copier » the « Fa » of step 62 is whole in sight (« $said »)", whole(fa!!))
        assertFalse("no « Touche ici » after « Copier » (« $said »)", has("tuto_notes_left_go"))
    }

    @Test
    fun technoBassProAfterTheCopyBothNotesOfTheTimeAreInSight() = afterTheCopyBothNotesOfTheTimeAreInSight()

    @Test
    @Config(fontScale = 1.3f)
    fun technoBassProAfterTheCopyBothNotesOfTheTimeAreInSightAt130() = afterTheCopyBothNotesOfTheTimeAreInSight()
}
