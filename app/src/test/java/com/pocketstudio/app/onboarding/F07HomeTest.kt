package com.pocketstudio.app.onboarding

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot F07: the home once a project exists (SEA-28, SEA-75). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class F07HomeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    /** SEA-28: « Écouter une démo » was only on the first launch's page; with a project, the home had none. */
    @Test
    fun withAProjectTheDemoIsStillOnTheHome() {
        var newSong = 0
        compose.setContent { PocketStudioTheme { LaunchScreen(LaunchUi(name = "Ma chanson"), LaunchActions(newSong = { newSong++ })) } }
        compose.waitForIdle()
        compose.onNodeWithTag("launch_demo").performScrollTo().assertIsDisplayed().performClick()
        compose.waitForIdle()
        // No action of its own: « Nouveau morceau » opened on its demos.
        assertTrue("« Nouveau morceau » opened", newSong == 1)
        assertTrue("asked to open on the demos", com.pocketstudio.app.projects.DemoShortcut.take())
    }

    /** SEA-75 (Turkish, a large font): the project's whole name on « Continuer », never cut by « … ». */
    @Test
    fun continueShowsTheWholeName() {
        I18n.lang = Lang.TR
        val name = "Yaz gecesi sahilde uzun bir parça, ikinci versiyon, son hali"
        compose.setContent {
            PocketStudioTheme { LaunchScreen(LaunchUi(name = name, style = "Techno", length = "3:05", edited = "Kaydedildi 2 saat önce"), LaunchActions()) }
        }
        compose.waitForIdle()
        for (tag in listOf("launch_name", "launch_details", "launch_edited")) {
            val node = compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed().fetchSemanticsNode()
            val layouts = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
            val layout = layouts.single()
            // didOverflowWidth is no cut here: the paragraph is laid out at the full width, the text narrower.
            val cut = layout.didOverflowHeight || (0 until layout.lineCount).any { layout.isLineEllipsized(it) } ||
                (layout.lineCount == 1 && layout.multiParagraph.intrinsics.maxIntrinsicWidth > layout.size.width + 1f)
            assertFalse("$tag is cut: ${layout.layoutInput.text}", cut)
        }
    }
}
