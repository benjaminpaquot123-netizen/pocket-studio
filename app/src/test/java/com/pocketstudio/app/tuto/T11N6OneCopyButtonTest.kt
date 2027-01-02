package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Note
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoNeed
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import com.pocketstudio.model.track
import org.junit.After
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
/**
 * Tour 11, N6 (tour 9 seat t9-09: « Copier » touched twice, ch. 5 and 6): during the copy step, one « Copier » on the
 * screen. Replay: the techno bass (Pro, « bass_end ») and house drums, up to the tutorial's « Copier »; every
 * clickable node whose words start with « Copier » is counted.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class T11N6OneCopyButtonTest {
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

    private fun leftNotes(): List<Note> {
        val (track, dotted) = TutoHints.notes!!
        val written = h.vm.project.value.track(track).notes.notes
        return dotted.filter { d -> written.none { it.pitch == d.pitch && it.start == d.start } }.sortedWith(compareBy({ it.start }, { -it.pitch }))
    }

    /** The clickable « Copier… » on the screen, by their words. */
    private fun copies(): List<String> = compose.onAllNodes(hasClickAction(), useUnmergedTree = false).fetchSemanticsNodes()
        .map { n -> (n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()).joinToString(" ") }
        .filter { it.trim().startsWith("Copier") }

    @Test
    fun technoBassCopyStepShowsOneCopy() {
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
        while (TutoChecks.need(step, h.vm.project.value, target) !is TutoNeed.Copy && guard++ < 40) {
            h.vm.addNote(leftNotes().first())
            settle()
        }
        await("« Copier » on the roll") { has("tuto_roll_copy") }
        settle()
        val all = copies()
        assertTrue("${all.size} « Copier » on the screen: $all", all.size == 1)
    }
}
