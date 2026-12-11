package com.pocketstudio.app.ui

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.oneMore
import com.pocketstudio.app.tuto.PrefsTutoStore
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/**
 * Lot BARRE-4 (from the unmerged F28 guard): DIALOG-100, « Quand je touche « Aide » dans le menu ⋮ pendant le tuto, une aide s'ouvre. »
 * The ⋮ of the audit opened a menu of bare lines (« more_help » did nothing); it now opens the Plus page.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class Barre4HelpInTutoTest {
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
    private fun settle() = repeat(10) { idle(100); compose.mainClock.advanceTimeBy(100); compose.waitForIdle() }
    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        settle()
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            idle(50)
            compose.mainClock.advanceTimeBy(50)
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun tutoShown() = has("tuto_panel") || has("tuto_fold") || has("tuto_folded_text")

    /** DIALOG-100: the tutorial open, ⋮ then « Aide » opens the help page. */
    @Test
    fun helpFromTheMoreMenuOpensDuringTheTutorial() {
        val target = TutoTarget.of("house")!!
        val first = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).first().steps.first()
        h.start(simple = true, build = {
            session.edit { target.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, current = first.id))
        })
        await("the tutorial") { tutoShown() }
        tap(compose.oneMore())
        await("the Plus page") { has("tool_Aide") }
        check(!has("help_page")) { "the help page shows before « Aide » is touched" }
        check(tutoShown()) { "⋮ closed the tutorial" }
        tap("tool_Aide")
        await("the help page") { has("help_page") }
    }
}
