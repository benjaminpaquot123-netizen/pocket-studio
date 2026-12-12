package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.settings.ProjectModes
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot F24 (home 2): the home screen's « Continuer », « Défis » and microphone cards, as a user reads them. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class F24HomeTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun back() = h.finish()

    private fun exists(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** DIALOG-30: Pro chosen for a new song then given up; « Continuer » still says the old project's own mode. */
    @Test
    fun continueKeepsTheProjectsOwnModeAfterAnotherIsChosen() {
        h.start(simple = true, launchChoice = true)
        val context = compose.activity
        compose.runOnIdle { ProjectModes.set(context, h.vm.projectId, true) }
        compose.onNodeWithTag("launch_mode_of_project", useUnmergedTree = true).assertTextEquals("Simple")
        // « Nouveau morceau » › Pro, then Retour: the choice is the next song's, not this project's.
        compose.runOnIdle { ProjectModes.choose(context, false) }
        compose.waitForIdle()
        compose.onNodeWithTag("launch_mode_of_project", useUnmergedTree = true).assertTextEquals("Simple")
    }

    /** SEA-78 (guard): someone looking for a game finds a « Défis » card, its stars before its words. */
    @Test
    fun theHomeScreenHasAChallengesCardWithItsPicture() {
        h.start(launchChoice = true)
        h.awaitTag("launch_challenges")
        val card = compose.onNodeWithTag("launch_challenges")
        if (!card.isDisplayed()) card.performScrollTo()
        card.assert(hasContentDescription("Défis", substring = true))
        assertTrue("its arrow", exists("launch_challenges_arrow"))
    }

    /** DIALOG-109: the welcome's microphone card says a whole verse goes in at once, no song to build first. */
    @Test
    fun theWelcomesMicrophoneSaysAWholeVerseNeedsNothingBuiltFirst() {
        h.start(simple = true, firstLaunch = true)
        h.awaitTag("welcome_voice")
        val said = compose.onAllNodesWithText("couplet entier", substring = true, useUnmergedTree = true).fetchSemanticsNodes()
        assertTrue("the welcome's microphone card speaks of a whole verse", said.isNotEmpty())
    }
}
