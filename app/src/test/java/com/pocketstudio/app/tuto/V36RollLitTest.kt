package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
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
 * BenStudio Test v36, CMA-31, TUTOB-47, SONS-29: the robot's route (Mode simple, tuto techno, « Chapitres », the bass
 * chapter or the stab's, « Clavier », « Notes ») waited for the lit note on the grid (roll_lit) and its count.
 * Acceptance: « la touche jouée s'allume dans le piano roll (roll_lit) ». The route goes on to the step that writes
 * notes (past the bass chapter's listening step, through « Créer la piste Accords »): the note is lit there.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "fr-rFR-w411dp-h914dp")
class V36RollLitTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun await(what: String, timeoutMs: Long = 30_000, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun tap(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true)
        runCatching { n.performScrollTo() }
        n.performClick()
        compose.waitForIdle()
    }

    private fun theNoteIsLitOnChapter(chapter: Int) {
        val target = TutoTarget.of("techno")!!
        h.start(simple = true, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("techno", TutoLevel.Facile, kit = TutoProgress.KIT_BUILT_IN))
        })
        await("panel") { has("tuto_panel") }
        tap("tuto_chapters")
        await("the chapter list") { has("tuto_chapter_$chapter") }
        tap("tuto_chapter_$chapter")
        idle(300)
        // The bass chapter opens on its listening step: « Suivant » reaches the notes to write.
        if (!has("tuto_need") && !has("tuto_do")) tap("tuto_next")
        // The stab chapter first asks for its track: created, the roll opens on the step, its note lit.
        if (has("tuto_need")) { tap("tuto_need"); idle(300) }
        if (has("tab_simple_Clavier")) tap("tab_simple_Clavier")
        if (has("mode_notes")) tap("mode_notes")
        if (runCatching { await("the lit note", 4_000) { has("roll_lit") } }.isFailure) {
            // The keyboard opened folds the panel: unfolded, « Y aller » (tuto_do) brings the note to touch, lit.
            if (has("tuto_folded_more")) tap("tuto_folded_more")
            await("« Y aller »") { has("tuto_do") }
            tap("tuto_do")
            await("the lit note", 15_000) { has("roll_lit") }
        }
        assertTrue("the notes left said", has("tuto_notes_left_text"))
    }

    @Test
    fun theNoteToWriteIsLitOnTheBassChapter() = theNoteIsLitOnChapter(4)

    @Test
    fun theNoteToWriteIsLitOnTheStabChapter() = theNoteIsLitOnChapter(5)
}
