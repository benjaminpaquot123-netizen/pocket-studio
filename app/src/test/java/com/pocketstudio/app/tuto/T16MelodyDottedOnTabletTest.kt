package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.Lang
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
import java.time.Duration

/**
 * Lot TUTO-9-V37, T16-05 (seat Ia, pt-BR, tablet, chapter 7 « melodia »): « Eu faço » left « 0 nota ». Acceptation:
 * « Quand je touche "Je le fais", les notes se posent ». « Je le fais » stays a way there (F033, DECISIONS 2026-12-16):
 * what it owes here is the melody's roll open on the lead, its dotted notes drawn and counted, never an empty roll.
 * The seven styles whose melody is chapter 7, in pt-BR on a tablet, Facile and Pro.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w800dp-h1280dp-port-xhdpi")
class T16MelodyDottedOnTabletTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun text(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        .config[SemanticsProperties.Text].joinToString()
    private fun settle() = repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun tap(tag: String) { compose.onNodeWithTag(tag, useUnmergedTree = true).performClick(); settle() }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun walk(style: String, level: TutoLevel) {
        val target = TutoTarget.of(style)!!
        val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        h.start(simple = level == TutoLevel.Facile, lang = Lang.PT_BR, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == "lead_do") break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, current = "lead_do"))
        })
        TutoTestHooks.kitOffer = false
        await("the panel") { has("tuto_panel") }
        settle()
        // « Je le fais » (the need's button when the step asks for one first, as the panel shows it).
        tap(listOf("tuto_need", "tuto_do", "tuto_do_folded").first { has(it) })
        if (!has("piano_roll")) listOf("tuto_do", "tuto_do_folded").firstOrNull { has(it) }?.let { tap(it) }
        await("$style: the melody's roll") { has("piano_roll") }
        await("$style: the dotted notes") { TutoHints.notes?.second?.isNotEmpty() == true }
        settle()
        assertEquals("$style: the dotted notes are the lead's", TutoChecks.trackFor(h.vm.project.value, "lead"), TutoHints.notes!!.first)
        assertTrue("$style: the roll shows the count of dotted notes", has("tuto_notes_left_text"))
        val count = text("tuto_notes_left_text")
        assertTrue("$style: « $count » counts notes still to place", Regex("[1-9]").containsMatchIn(count))
    }

    @Test fun afrobeatsFacile() = walk("afrobeats", TutoLevel.Facile)
    @Test fun drillFacile() = walk("drill", TutoLevel.Facile)
    @Test fun popFacile() = walk("pop", TutoLevel.Facile)
    @Test fun reggaetonFacile() = walk("reggaeton", TutoLevel.Facile)
    @Test fun synthwaveFacile() = walk("synthwave", TutoLevel.Facile)
    @Test fun technoFacile() = walk("techno", TutoLevel.Facile)
    @Test fun trapFacile() = walk("trap", TutoLevel.Facile)
    @Test fun popPro() = walk("pop", TutoLevel.Pro)
    @Test fun trapPro() = walk("trap", TutoLevel.Pro)
}
