package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.time.Duration

/** C18T-56, V1-050: « Reprendre Mon premier morceau », from the launch. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class C18t56ReprendreTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun house(): Project {
        val style = StarterWizard.style("house")!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    /** As the app makes it: the assistant's song, started in the Guide ([mode]), its guide kept with it. */
    private fun made(mode: String = GuideStart.SONG) = GuideStart.begin(house().copy(name = "House du soir"), mode,
        listOf(com.pocketstudio.model.guide.GuidePageText("Ton morceau House est prêt", listOf("Intro, Groove, Drop."))))

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            compose.waitForIdle()
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
        compose.waitForIdle()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun tap(tag: String) {
        val node = compose.onNodeWithTag(tag)
        if (!node.isDisplayed()) node.performScrollTo()
        node.performClick()
        compose.waitForIdle()
    }

    private fun status(card: String) = h.vm.project.value.guide.statusOf(card)

    /** None of the old surfaces is on screen. */
    private fun noOldSurface() {
        listOf("next_step_strip", "next_steps", "mission_overlay", "mission_card", "song_ready", "song_ready_bar").forEach { assertFalse(it, shown(it)) }
    }

    /** « Reprendre Mon premier morceau »: the song under way goes on in its Guide; no question, no new song. */
    @Test
    fun reprendreMonPremierMorceauContinueLeMien() {
        h.start(simple = true, launchChoice = true) { session.edit { made(GuideStart.FIRST) } }
        h.awaitTag("launch_missions")
        val id = h.vm.projectId
        val before = h.vm.project.value.guide.start
        assertEquals(GuideStart.FIRST, before)
        tap("launch_missions")
        await("its Guide") { shown("guide_card_start.ready") }
        assertFalse(shown("launch") || shown("mode_step") || shown("wizard"))
        assertEquals(id, h.vm.projectId)
        assertEquals(before, h.vm.project.value.guide.start)
    }
}
