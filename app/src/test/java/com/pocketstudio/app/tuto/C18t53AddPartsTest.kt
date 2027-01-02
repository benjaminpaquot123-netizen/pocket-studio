package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.Duration

/** Lot C18T-53, V1-114 « Je touche « Y aller » : « + B · Intro » se voit en entier au-dessus du tuto. » (detroit, ch. 9). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t53AddPartsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        org.robolectric.RuntimeEnvironment.setFontScale(1f)
        TutoTestHooks.kitOffer = true
        TutoHints.reset()
        h.finish()
    }

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun nodes(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes()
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

    private fun secondPartIsWhole(font: Float) {
        org.robolectric.RuntimeEnvironment.setFontScale(font)
        TutoTestHooks.kitOffer = false
        val chapters = TutoCourse.of("detroit")!!.chaptersFor(TutoLevel.Facile)
        val done = chapters.take(CHAPTER - 1).flatMap { it.steps }.map { it.id }.toSet()
        h.start(simple = true, build = {
            session.edit { TutoAnchor.built(TutoTarget.of("detroit")!!.blank(), "detroit", TutoLevel.Facile, CHAPTER) {}!! }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("detroit", TutoLevel.Facile, done = done, current = chapters[CHAPTER - 1].steps.first().id))
        })
        await("the panel") { nodes("tuto_do").isNotEmpty() }
        settle()
        compose.onAllNodesWithTag("tuto_do").onFirst().performClick()
        await("the add buttons") { nodes("add_part_1").isNotEmpty() }
        settle()
        val add = nodes("add_part_1").first()
        val panel = nodes("tuto_panel").first().boundsInWindow
        val seen = add.boundsInWindow
        val overPanel = minOf(seen.bottom, panel.top) - seen.top
        assertEquals("« + B · Intro » at $font: $seen of ${add.size}, the panel at $panel", add.size.height, overPanel.toInt())
    }

    @Test
    fun theSecondPartIsWholeOverThePanelAt100() = secondPartIsWhole(1f)

    @Test
    fun theSecondPartIsWholeOverThePanelAt130() = secondPartIsWhole(1.3f)

    @Test
    fun theSecondPartIsWholeOverThePanelAt200() = secondPartIsWhole(2f)

    private companion object {
        const val CHAPTER = 9
    }
}
