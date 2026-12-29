package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.human.TutoAnchor
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.tuto.TutoCourse
import com.pocketstudio.model.tuto.TutoLevel
import com.pocketstudio.model.tuto.TutoProgress
import com.pocketstudio.model.tuto.TutoTarget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Duration

/**
 * C18T-56, C18-tuto-08: a tab touched by hand folds the tuto's panel for the step to do; the app folded it, not the user, so the
 * step after opens on its words, as after « Je le fais » (the control).
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
class C18t56PliTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() {
        TutoTestHooks.kitOffer = true
        h.finish()
    }

    private fun idle(ms: Long = 50) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))
    private fun settle(ms: Long = 1500) { var t = 0L; while (t < ms) { idle(50); compose.mainClock.advanceTimeBy(50); compose.waitForIdle(); t += 50 } }
    private fun has(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** Neurofunk Pro, chapter 15 « levels » (two faders), then « meters », a step to read. */
    private fun nextStepOpens(go: () -> Unit) {
        val target = TutoTarget.of("neurofunk")!!
        val chapters = TutoCourse.of("neurofunk")!!.chaptersFor(TutoLevel.Pro)
        val at = chapters.indexOfFirst { c -> c.steps.any { it.id == "levels" } }
        val id = "levels"
        val done = chapters.take(at).flatMap { it.steps }.map { it.id }.toSet()
        TutoTestHooks.kitOffer = false
        h.start(simple = false, build = {
            val built = TutoAnchor.built(target.blank(), "neurofunk", TutoLevel.Pro, at + 1)!!
            session.edit { built }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("neurofunk", TutoLevel.Pro, done = done, current = id))
        })
        settle(2000)
        assertTrue("the panel starts unfolded on « levels »", has("tuto_do"))
        go()
        settle(2000)
        assertTrue("folded for the gesture", !has("tuto_do"))
        // The gesture: the two faders the step names, moved.
        h.vm.session.edit { it.copy(mixer = it.mixer.copy(channels = it.mixer.channels.map { c -> c.copy(volume = c.volume * 0.6f) })) }
        settle(4000)
        // The look answers from Dispatchers.Default, in real time: on a loaded machine it comes after [settle]'s own clock.
        val end = System.currentTimeMillis() + 30_000
        while (!has("tuto_next_folded") && System.currentTimeMillis() < end) { Thread.sleep(20); settle(50) }
        assertTrue("the step is ticked", has("tuto_next_folded"))
        compose.onNodeWithTag("tuto_next_folded").performClick()
        settle(2500)
        assertTrue("the next step (to read) shows its words, unfolded", !has("tuto_folded_text"))
    }

    @Test
    fun apresJeLeFaisLEtapeSuivanteSOuvre() = nextStepOpens { compose.onNodeWithTag("tuto_do").performClick() }

    @Test
    fun apresUnOngletToucheLEtapeSuivanteSOuvre() = nextStepOpens { compose.onNodeWithTag("tab_Mix").performClick() }

    /** Packet 52: the look that ticks the step runs on Dispatchers.Default, in real time; its threads are kept busy, as on a loaded machine. */
    @Test
    fun sousChargeLEtapeSuivanteSOuvreAussi() {
        val busy = Job()
        try {
            nextStepOpens {
                val scope = CoroutineScope(Dispatchers.Default + busy)
                repeat(2 * Runtime.getRuntime().availableProcessors().coerceAtLeast(2)) {
                    scope.launch {
                        while (isActive) {
                            val until = System.nanoTime() + 300_000_000L
                            while (System.nanoTime() < until) Unit
                            yield()
                        }
                    }
                }
                compose.onNodeWithTag("tuto_do").performClick()
            }
        } finally {
            runBlocking { busy.cancelAndJoin() }
        }
    }
}
