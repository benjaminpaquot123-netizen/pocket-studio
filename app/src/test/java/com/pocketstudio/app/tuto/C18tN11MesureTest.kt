package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.track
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

/** Lot C18T-N11, on the piano roll of the tutorial: V1-258, the bar the words name is the one of the note they speak of. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18tN11MesureTest {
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

    /** [n]'s place in the root, by its bounds in the roll. */
    private fun place(n: Note): Rect {
        val canvas = node("piano_roll")
        val rowPx = canvas.size.height / (108 - 24 + 1f)
        val stepPx = canvas.size.width / h.vm.project.value.track(TutoHints.notes!!.first).notes.steps.toFloat()
        val x = canvas.positionInRoot.x + n.start / t.toFloat() * stepPx
        val y = canvas.positionInRoot.y + (108 - n.pitch) * rowPx
        return Rect(x, y, x + n.length / t.toFloat() * stepPx, y + rowPx)
    }

    private fun open(style: String, step: String, project: Project) {
        h.start(simple = false, build = {
            session.edit { project }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, TutoLevel.Facile, current = step))
        })
        await("the panel") { has("tuto_need") || has("tuto_do") }
        compose.onNodeWithTag(if (has("tuto_need")) "tuto_need" else "tuto_do", useUnmergedTree = true).performClick()
        await("the dotted notes") { has("piano_roll") && TutoHints.notes?.second?.isNotEmpty() == true }
        settle()
    }

    /** V1-258 « La consigne nomme […] la mesure exactement comme je les vois », for the notes to write and for the one to erase. */
    @Test
    fun laMesureNommeeEstCelleDeLaNote() {
        open("techno", "bass_do", TutoTarget.of("techno")!!.blank())
        val bar = 16 * t
        val faults = ArrayList<String>()
        fun named() = node("tuto_roll_where").config[androidx.compose.ui.semantics.SemanticsProperties.Text].joinToString { it.text }
        fun check(what: String, n: Note) {
            val at = place(n).center
            val grid = node("piano_roll").boundsInRoot
            if (at.x < grid.left || at.x > grid.right) return
            val want = com.pocketstudio.model.i18n.tr("mesure %1\$d/%2\$d", n.start / bar + 1, h.vm.project.value.track(TutoHints.notes!!.first).notes.steps / 16)
            if (!named().endsWith(want)) faults += "$what: « ${named()} », the note is in « $want »"
        }
        // A wrong note beside the first one asked, in bar 1: it is the only thing left once the others are written.
        val first = leftNotes().first()
        val stray = first.copy(pitch = first.pitch + 1)
        h.vm.addNote(stray)
        settle()
        while (leftNotes().isNotEmpty()) {
            val n = leftNotes().first()
            check("to write", n)
            h.vm.addNote(n)
            settle()
        }
        assertEquals("a note to erase", listOf(stray.pitch to stray.start), TutoHints.strays?.second?.map { it.pitch to it.start })
        check("to erase", stray)
        assertEquals("the bar named", emptyList<String>(), faults)
    }
}
