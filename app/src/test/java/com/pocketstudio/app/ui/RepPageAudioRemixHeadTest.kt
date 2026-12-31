package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.oneMore
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-PAGE-AUDIO: the Mode simple's Remix shares the head of « Ma voix » : beside the way back while it fits, under it else. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepPageAudioRemixHeadTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun box(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun remix(ui: Float, font: Float) {
        RuntimeEnvironment.setFontScale(font)
        h.start(simple = true, scale = ui)
        compose.onNodeWithTag(compose.oneMore()).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("plus_remix").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("simple_audio_title").assertIsDisplayed()
        compose.onNodeWithTag("remix_back").assertIsDisplayed()
    }

    /** One line of letters, never one letter a line. */
    private fun titleOnOneLine(ui: Float, font: Float) {
        remix(ui, font)
        val title = box("simple_audio_title")
        assertTrue("the title is broken: $title", title.width > title.height)
    }

    @Test
    fun atTheUsualSizeTheTitleStaysBesideTheWayBack() {
        remix(1f, 1f)
        val back = box("remix_back")
        val title = box("simple_audio_title")
        assertTrue("$title beside $back", title.left >= back.right && title.center.y in back.top..back.bottom)
    }

    @Test fun titleOnOneLineAt130() = titleOnOneLine(1f, 1.3f)

    @Test fun titleOnOneLineAt200() = titleOnOneLine(1f, 2f)

    @Test fun titleOnOneLineWithTheInterfaceAt130AndTheTextAt200() = titleOnOneLine(1.3f, 2f)
}
