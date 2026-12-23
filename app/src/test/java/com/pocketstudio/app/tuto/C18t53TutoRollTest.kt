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

/** Lot C18T-53, on the piano roll of the tutorial: the next bar comes in sight, what is to erase is crossed in red. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class C18t53TutoRollTest {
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

    /**
     * V1-266 « Je finis la mesure 3 : la grille défile et la mesure 4 à faire est visible. » On the drill melody: bar 1
     * written by hand, bar 2 comes; bars 1 and 2 written, « Copier » writes bar 3, bar 4 comes.
     */
    @Test
    fun theBarWrittenTheNextOneToWriteComesInSight() {
        open("drill", "lead_3", TutoTarget.of("drill")!!.blank())
        val bar = 16 * t
        assertEquals("two bars are left to write by hand", listOf(0, 1), leftNotes().map { it.start / bar }.distinct())
        write(0)
        inSight(1)
        write(1)
        await("« Copier »") { has("tuto_need") }
        compose.onNodeWithTag("tuto_need", useUnmergedTree = true).performClick()
        settle()
        inSight(3)
    }

    /** The dotted notes of [bar] written one by one. */
    private fun write(bar: Int) {
        while (leftNotes().firstOrNull()?.let { it.start / (16 * t) } == bar) {
            h.vm.addNote(leftNotes().first())
            settle()
        }
    }

    private fun inSight(bar: Int) {
        val next = leftNotes().first()
        assertEquals("the next bar to write", bar, next.start / (16 * t))
        val grid = node("piano_roll").boundsInRoot
        val at = place(next)
        println("C53 bar ${bar + 1} next=$at grid=$grid")
        assertTrue("the first dotted note of bar ${bar + 1} at $at is in the grid in sight ($grid)", at.left >= grid.left - 1f && at.right <= grid.right + 1f)
    }

    /** V1-258 « La consigne nomme la couleur de la croix et la mesure exactement comme je les vois. » The words say « croix rouge ». */
    @Test
    fun theNoteToEraseIsCrossedInRed() {
        open("techno", "bass_do", TutoTarget.of("techno")!!.blank())
        val near = leftNotes().first()
        h.vm.addNote(near.copy(pitch = near.pitch + 1))
        settle()
        await("the note beside the dotted ones is known") { TutoHints.strays?.second?.isNotEmpty() == true }
        val stray = TutoHints.strays!!.second.first()
        val at = place(stray)
        val px = compose.onRoot().captureToImage().toPixelMap()
        val columns = (at.left.toInt() + 3..at.right.toInt() - 3).toList()
        fun columnsWith(ok: (Color) -> Boolean) = columns.count { x -> (at.top.toInt() + 2..at.bottom.toInt() - 2).any { y -> ok(px[x, y]) } }
        val red = columnsWith { it.red > 0.7f && it.red - it.green > 0.35f && it.red - it.blue > 0.2f }
        val amber = columnsWith { it.red > 0.7f && it.green > 0.5f && it.blue < 0.45f }
        println("C53 cross red=$red amber=$amber of ${columns.size}")
        assertTrue("« $stray » crossed at $at: red in $red columns of ${columns.size}, amber in $amber", red * 10 >= columns.size * 8 && amber == 0)
    }
}
