package com.pocketstudio.app.nav

import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.onboarding.LaunchActions
import com.pocketstudio.app.onboarding.LaunchScreen
import com.pocketstudio.app.onboarding.LaunchUi
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuidePageText
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.tr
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

/** T18-16, V1-050: a first song under way goes on at the step it was left at. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class T1816ReprendreEtapeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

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
        if (!node.isDisplayed()) runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun leftAfter(vararg settled: String): Project {
        val made = GuideStart.begin(song("house").copy(name = "House du soir"), GuideStart.FIRST, listOf(GuidePageText("Ton morceau House est prêt", listOf("Intro, Groove, Drop."))))
        return made.copy(guide = settled.fold(made.guide) { g, id -> g.withStatus(id, GuideStatus.DONE, 1_000L, "keep") })
    }

    private fun goesOnAt(card: String, vararg settled: String) {
        h.start(simple = true, launchChoice = true) { session.edit { leftAfter(*settled) } }
        h.awaitTag("launch_missions")
        val id = h.vm.projectId
        await("the song read") { !h.vm.guide.ui.value.loading }
        tap("launch_missions")
        await("the Guide on $card, it shows ${h.vm.guide.ui.value.next?.id}") { shown("guide_card_$card") }
        assertFalse(shown("launch") || shown("mode_step") || shown("wizard"))
        assertEquals(id, h.vm.projectId)
    }

    @Test
    fun itGoesOnAtTheSound() = goesOnAt("start.sound", "start.style", "start.ready")

    @Test
    fun itGoesOnAtTheMelody() = goesOnAt("start.melody", "start.style", "start.ready", "start.sound")

    @Test
    fun itGoesOnAtTheArrangement() = goesOnAt("start.arrange", "start.style", "start.ready", "start.sound", "start.melody")

    /** Another song open, no first song begun: the link begins one, it says no « Reprendre ». */
    @Test
    fun withNoFirstSongBegunNothingSaysReprendre() {
        h.start(simple = true, launchChoice = true) { session.edit { song("house") } }
        h.awaitTag("launch_missions")
        await("the song read") { !h.vm.guide.ui.value.loading }
        compose.onNodeWithTag("launch_missions").assertTextContains(tr("Mon premier morceau, avec le Guide"))
        compose.onAllNodesWithText(tr("Reprendre Mon premier morceau")).assertCountEquals(0)
    }

    /** No song at all: no « Continuer ». */
    @Test
    fun withNoSongAtAllThereIsNoContinuer() {
        compose.setContent { PocketStudioTheme { LaunchScreen(LaunchUi(name = "", hasProject = false), LaunchActions()) } }
        compose.waitForIdle()
        assertTrue(shown("launch_no_project"))
        assertFalse(shown("launch_continue"))
    }
}
