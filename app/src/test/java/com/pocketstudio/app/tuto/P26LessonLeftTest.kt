package com.pocketstudio.app.tuto

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.guide.GuideListenPlayer
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.nav.AppHarness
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

/** Lot P-26, V1-185: « Je quitte la leçon pendant l'extrait : le son s'arrête aussitôt sur l'accueil. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h914dp")
class P26LessonLeftTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    /** What sounds: the example's own player, kept playing until it is stopped. */
    private object Sounding : GuideListenPlayer {
        @Volatile
        var on = false
        override fun play(pcm: Pcm, ended: () -> Unit): Boolean { on = true; return true }
        override fun stop() { on = false }
        override fun heard() = 1L
    }

    @After
    fun end() {
        TutoTestHooks.player = null
        h.finish()
    }

    private fun has(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
        }
    }

    private fun lessonSounding() {
        Sounding.on = false
        TutoTestHooks.player = Sounding
        val step = TutoCourse.of("house")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.first { it.listening }
        h.start(simple = true) {
            session.edit { TutoTarget.of("house")!!.blank() }
            PrefsTutoStore(h.app).save(projectId, TutoProgress("house", TutoLevel.Facile, current = step.id))
        }
        await("the lesson's panel") { has("tuto_listen") }
        // Robolectric has no engine to render the example: its player is set sounding by hand, as « Écouter l'exemple » leaves it.
        Sounding.on = true
        compose.waitForIdle()
        assertTrue("the example sounds in the lesson", Sounding.on)
    }

    @Test
    fun theExampleStopsAsIGoHome() {
        lessonSounding()
        var backs = 0
        while (!has("launch_new") && backs++ < 6) {
            compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
            compose.waitForIdle()
        }
        assertTrue("home after $backs Retour", has("launch_new"))
        assertEquals("the example still sounds on the home page", false, Sounding.on)
    }

    /** « Mes projets » over the lesson: it sounds no more there either. */
    @Test
    fun theExampleStopsAsIOpenMyProjects() {
        lessonSounding()
        compose.onNodeWithTag("top_projects").performClick()
        compose.waitForIdle()
        assertEquals("the example still sounds on « Mes projets »", false, Sounding.on)
    }
}
