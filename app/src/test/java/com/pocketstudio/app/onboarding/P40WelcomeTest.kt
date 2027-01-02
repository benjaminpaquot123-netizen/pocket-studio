package com.pocketstudio.app.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * P-40, S-07-4: « Je touche Pad Live à la bienvenue : je vois que ça travaille, une autre carte ne lance pas une seconde
 * création, et si l'ouverture rate les cartes répondent encore. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P40WelcomeTest {
    @get:Rule
    val compose = createComposeRule()

    private val asked = mutableListOf<String>()
    private var refused by mutableIntStateOf(0)
    private var show by mutableStateOf(true)

    private fun open() {
        compose.setContent {
            PocketStudioTheme {
                FirstLaunch(
                    show = show, inline = true, refused = refused, playDemo = {},
                    actions = WelcomeActions(
                        guided = { asked += "guided" }, learn = { asked += "learn" }, demo = { asked += "demo" }, empty = { asked += "empty" },
                        remix = { asked += "remix" }, padLive = { asked += "padLive" }, challenges = { asked += "challenges" },
                        voice = { asked += "voice" }, later = { asked += "later" },
                    ),
                )
            }
        }
        compose.waitForIdle()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    private val cards = listOf("welcome_guided", "welcome_learn", "welcome_demo", "welcome_empty", "welcome_remix", "welcome_voice", "launch_padlive", "launch_challenges")

    private fun oneOnly(card: String, way: String) {
        open()
        touch(card)
        compose.onNodeWithTag("welcome_busy").assertIsDisplayed()
        for (other in cards) {
            touch(other)
            compose.onNodeWithTag("mode_step").assertDoesNotExist()
        }
        assertEquals(listOf(way), asked)
    }

    @Test
    fun padLiveShowsItWorksAndNoOtherCardStartsASecondSong() = oneOnly("launch_padlive", "padLive")

    @Test
    fun challengesShowTheyWorkAndNoOtherCardStartsASecondSong() = oneOnly("launch_challenges", "challenges")

    @Test
    fun refusedTheCardsAnswerAgain() {
        open()
        touch("launch_padlive")
        compose.onNodeWithTag("welcome_busy").assertIsDisplayed()
        refused++
        compose.waitForIdle()
        compose.onNodeWithTag("welcome_busy").assertDoesNotExist()
        touch("launch_padlive")
        assertEquals(listOf("padLive", "padLive"), asked)
    }

    /** Pad Live open, the welcome does not stay over it. */
    @Test
    fun controlOnceOpenedTheWelcomeIsGone() {
        open()
        touch("launch_padlive")
        show = false
        compose.waitForIdle()
        compose.onNodeWithTag("welcome").assertDoesNotExist()
        compose.onNodeWithTag("welcome_busy").assertDoesNotExist()
    }

    /** « Plus tard » always leaves. */
    @Test
    fun controlLaterAnswersWhileItWorks() {
        open()
        touch("launch_padlive")
        touch("welcome_later")
        assertEquals(listOf("padLive", "later"), asked)
    }

    @Test
    fun controlNothingIsBusyAtFirst() {
        open()
        compose.onNodeWithTag("welcome_busy").assertDoesNotExist()
    }
}
