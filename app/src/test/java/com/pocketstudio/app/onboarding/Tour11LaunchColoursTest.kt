package com.pocketstudio.app.onboarding

import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, mo3: « Je ne vois que deux couleurs d'accent sur les boutons : pas de jaune, de violet ni de bleu en
 * plus. » On « Que veux-tu faire ? » and the first launch, every card's coloured pixels are the accent orange or
 * the green (DESIGN rule 15); none is yellow, red, blue or violet.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h1500dp-xxhdpi")
class Tour11LaunchColoursTest {
    @get:Rule
    val compose = createComposeRule()

    /** The share of a card's clearly coloured pixels whose hue is neither orange (10–38°) nor green (85–150°). */
    private fun thirdColourShare(tag: String): Float {
        compose.onNodeWithTag(tag).performScrollTo()
        compose.waitForIdle()
        val img = compose.onNodeWithTag(tag).captureToImage()
        val px = IntArray(img.width * img.height)
        img.readPixels(px)
        val other = px.count { c ->
            val r = ((c shr 16) and 0xff) / 255f
            val g = ((c shr 8) and 0xff) / 255f
            val b = (c and 0xff) / 255f
            val max = maxOf(r, g, b)
            val min = minOf(r, g, b)
            if (max - min < 0.25f || max < 0.35f) return@count false
            val h = when (max) {
                r -> 60f * (((g - b) / (max - min)) % 6f)
                g -> 60f * ((b - r) / (max - min) + 2f)
                else -> 60f * ((r - g) / (max - min) + 4f)
            }.let { if (it < 0) it + 360f else it }
            !(h in 10f..38f || h in 85f..150f)
        }
        return other.toFloat() / px.size
    }

    private fun check(tags: List<String>) {
        val problems = tags.mapNotNull { tag ->
            val s = thirdColourShare(tag)
            if (s > 0.003f) "$tag: ${"%.1f".format(s * 100)} % of its pixels in a third colour" else null
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun homeCardsUseTwoAccents() {
        compose.setContent {
            PocketStudioTheme { LaunchScreen(LaunchUi(name = "Ma chanson", style = "Techno", length = "3:05"), LaunchActions(voice = {}, learn = {})) }
        }
        compose.waitForIdle()
        check(listOf("launch_continue", "launch_new", "launch_projects", "launch_remix", "launch_padlive", "launch_challenges", "launch_voice", "launch_learn"))
    }

    @Test
    fun welcomeCardsUseTwoAccents() {
        compose.setContent { PocketStudioTheme { WelcomeScreen(WelcomeActions()) } }
        compose.waitForIdle()
        check(listOf("welcome_guided", "welcome_learn", "welcome_demo", "welcome_empty", "welcome_remix", "welcome_voice"))
    }

    @Test
    fun modeCardsUseTwoAccents() {
        compose.setContent { PocketStudioTheme { com.pocketstudio.app.ui.ModeStep(choose = {}, back = {}) } }
        compose.waitForIdle()
        check(listOf("mode_card_simple", "mode_card_pro"))
    }

    @Test
    fun newSongCardsUseTwoAccents() {
        val starters = listOf(com.pocketstudio.app.projects.ProjectStarter("Vide", "", "empty"))
        compose.setContent {
            PocketStudioTheme {
                com.pocketstudio.app.projects.NewProjectPage(starters, com.pocketstudio.app.library.QuickUi(), com.pocketstudio.app.projects.ProjectsActions(), close = {})
            }
        }
        compose.waitForIdle()
        check(listOf("start_learn", "starter_wizard", "one_touch_styles", "start_empty"))
    }
}
