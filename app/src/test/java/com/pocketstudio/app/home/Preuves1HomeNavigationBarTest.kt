package com.pocketstudio.app.home

import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.pocketstudio.app.onboarding.LaunchActions
import com.pocketstudio.app.onboarding.LaunchChoice
import com.pocketstudio.app.onboarding.LaunchUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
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

/**
 * Lot PREUVES-1, SEA-75: « Quand j'ouvre l'accueil, la carte « Continuer » montre le nom de mon projet, sa phrase d'aide
 * entière, et rien n'est caché sous la vraie barre du bas. »
 *
 * The home as the app shows it ([LaunchChoice], inline over the studio), edge to edge, with a real status bar (24 dp)
 * and a 3-button navigation bar (48 dp) dispatched to the window: Turkish, a large font, a long project name.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Preuves1HomeNavigationBarTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun cut(node: androidx.compose.ui.semantics.SemanticsNode): Boolean {
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val layout = layouts.single()
        return layout.didOverflowHeight || (0 until layout.lineCount).any { layout.isLineEllipsized(it) } ||
            (layout.lineCount == 1 && layout.multiParagraph.intrinsics.maxIntrinsicWidth > layout.size.width + 1f)
    }

    @Test
    fun continueWholeAndNothingUnderTheRealNavigationBar() {
        I18n.lang = Lang.TR
        compose.runOnUiThread { WindowCompat.setDecorFitsSystemWindows(compose.activity.window, false) }
        val ui = LaunchUi(
            name = "Yaz gecesi sahilde uzun bir parça, ikinci versiyon", style = "Techno", length = "3:05",
            edited = "Kaydedildi 2 saat önce",
        )
        compose.setContent { PocketStudioTheme { LaunchChoice(show = true, ui = ui, actions = LaunchActions(voice = {}, learn = {}), inline = true) } }
        val d = compose.activity.resources.displayMetrics.density
        compose.runOnUiThread {
            val insets = WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, (24 * d).toInt(), 0, 0))
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, (48 * d).toInt()))
                .build()
            ViewCompat.dispatchApplyWindowInsets(compose.activity.findViewById<ViewGroup>(android.R.id.content), insets)
        }
        compose.waitForIdle()
        val screen = compose.onRoot().getBoundsInRoot().bottom.value
        val barTop = screen - 48f

        // « Continuer »: the project's name, its style and length, when it was saved, whole and above the bar.
        compose.onNodeWithTag("launch_continue").performScrollTo()
        for (tag in listOf("launch_name", "launch_details", "launch_edited")) {
            val node = compose.onNodeWithTag(tag, useUnmergedTree = true).assertIsDisplayed()
            assertFalse("$tag is cut", cut(node.fetchSemanticsNode()))
            val bottom = node.getBoundsInRoot().bottom.value
            assertTrue("$tag ends at $bottom dp, the navigation bar starts at $barTop dp", bottom <= barTop + 0.5f)
        }
        // Every card's help line whole, then the last link of the page clear of the navigation bar.
        for (fr in listOf("Un style en une touche, ou « Fais-moi un morceau ».", "Ouvrir un autre morceau, le copier ou le renommer.")) {
            val shown = tr(fr)
            val node = compose.onNodeWithText(shown, useUnmergedTree = true).performScrollTo()
            assertFalse("cut: $shown", cut(node.fetchSemanticsNode()))
            assertTrue("« $shown » under the navigation bar", node.getBoundsInRoot().bottom.value <= barTop + 0.5f)
        }
        val demo = compose.onNodeWithTag("launch_demo").performScrollTo().assertIsDisplayed().getBoundsInRoot().bottom.value
        assertTrue("the last link ends at $demo dp, the navigation bar starts at $barTop dp", demo <= barTop + 0.5f)
    }
}
