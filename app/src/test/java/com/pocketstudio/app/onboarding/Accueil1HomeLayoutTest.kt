package com.pocketstudio.app.onboarding

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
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

/** Lot ACCUEIL-1, SEA-75: the home's cards whole at a large font, nothing under the bottom bar. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class Accueil1HomeLayoutTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun cut(text: String): Boolean {
        val node = compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        val layouts = mutableListOf<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val layout = layouts.single()
        return layout.didOverflowHeight || (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
    }

    /** SEA-75 (Turkish, a large font): every card's help line whole, and the last link clear of the bottom. */
    @Test
    fun helpLinesWholeAndNothingUnderTheBottom() {
        I18n.lang = Lang.TR
        compose.setContent {
            PocketStudioTheme {
                LaunchScreen(
                    LaunchUi(name = "Yaz gecesi sahilde uzun bir parça", style = "Techno", length = "3:05"),
                    LaunchActions(voice = {}, learn = {}),
                )
            }
        }
        compose.waitForIdle()
        val lines = listOf(
            "Un style en une touche, ou « Fais-moi un morceau ».", "Ouvrir un autre morceau, le copier ou le renommer.",
            "Le micro enregistre par-dessus ta musique, pile en rythme.",
            "Tu fais tout le morceau toi-même, étape par étape : je t'explique et je vérifie.",
            // Lot REP-ACCUEIL, SEA-73 and T12-85: the three cards cut at three lines.
            "Séparation des pistes : batterie, basse, voix et le reste.",
            "Des pads prêts à jouer, tes sons, des effets live. Ça sonne tout de suite.",
            "Écoute un rythme, refais-le sur les pads : gagne des étoiles.",
        )
        for (fr in lines) {
            val shown = tr(fr)
            compose.onNodeWithText(shown, useUnmergedTree = true).performScrollTo()
            assertFalse("cut: $shown", cut(shown))
        }
        compose.onNodeWithTag("launch_demo").performScrollTo().assertIsDisplayed()
        val bottom = compose.onNodeWithTag("launch_demo").fetchSemanticsNode().boundsInRoot.bottom
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot.bottom
        assertTrue("the last link ($bottom) inside the screen ($screen)", bottom <= screen + 1f)
    }
}
