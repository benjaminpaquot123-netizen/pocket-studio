package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.tuto.TutoChecks
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Tour 11, #116 (report 0.22.1, Italian): on an effect step (a send, an insert), « Je le fais » touched from the Sons
 * space opened the effects box over the Sons screen. Acceptance: « “Je le fais” ouvre le bon écran (le Mix, pas les
 * effets de Sons) ; vérifié dans les 14 langues » : the Mix space is the one shown, its effects box open.
 */
@RunWith(ParameterizedRobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h740dp-port-xhdpi")
class T11DoItOpensTheMixTest(private val langTag: String) {
    companion object {
        @JvmStatic
        @ParameterizedRobolectricTestRunner.Parameters(name = "{0}")
        fun langs(): List<Array<Any>> = Lang.entries.map { arrayOf<Any>(it.code) }
    }

    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val lang = Lang.of(langTag)

    @After
    fun end() {
        TutoHints.reset()
        h.finish()
        I18n.lang = Lang.FR
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()
    private fun settle() = repeat(20) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun selected(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
        .any { it.config.getOrNull(SemanticsProperties.Selected) == true }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun doItFromSons(level: TutoLevel, id: String): String? {
        val style = "house"
        val target = TutoTarget.of(style)!!
        val steps = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
        if (steps.none { it.id == id }) return "${lang.code} ${level.code} $id: no such step"
        val simple = level == TutoLevel.Facile
        h.start(simple = simple, lang = lang, build = {
            var p = target.blank()
            for (s in steps) {
                if (s.id == id) break
                if (!TutoChecks.done(s, p, target)) p = TutoChecks.show(s, p, target) ?: p
            }
            session.edit { p }
            PrefsTutoStore(h.app).save(projectId, TutoProgress(style, level, current = id))
        })
        // On a Sons screen (the drums' grid), as the tester was.
        val sons = if (simple) "tab_simple_Rythme" else "tab_Sons"
        compose.onNodeWithTag(sons, useUnmergedTree = true).performClick()
        settle()
        await("$id: the panel") { has("tuto_do") || has("tuto_fold") }
        if (!has("tuto_do")) { compose.onNodeWithTag("tuto_fold", useUnmergedTree = true).performClick(); settle() }
        await("$id: « Je le fais »") { has("tuto_do") }
        compose.onNodeWithTag("tuto_do", useUnmergedTree = true).performClick()
        settle()
        val mix = if (simple) "tab_simple_Mix" else "tab_Mix"
        return buildList {
            if (!selected(mix)) add("not on the Mix")
            if (selected(sons)) add("still on Sons")
            if (!has("fx_close")) add("no effects box")
        }.takeIf { it.isNotEmpty() }?.let { "${lang.code} ${level.code} $id: ${it.joinToString()}" }
    }

    @Test
    fun sendStepOpensTheMix() {
        val fault = doItFromSons(TutoLevel.Pro, "lead_delay")
        assertTrue(fault ?: "", fault == null)
    }
}
