package com.pocketstudio.app.projects

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.library.QuickUi
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 11, A4-L5b (screens review, tour 10, the « Nouveau morceau » part of A4-L5): at big text, the styles' and the
 * other starts' lines stopped on « … ». Every line of the page (styles, demos, starting beats, import) reads whole.
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 2f)
class Tour11NewSongWholeLinesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun cut(lang: Lang): List<String> {
        I18n.lang = lang
        val starters = listOf(
            ProjectStarter("Rythme de départ", "Un rythme prêt à jouer, avec sa basse et ses accords qui tournent en boucle.", "beat_0", StarterGroup.Style),
            ProjectStarter("Démo", "Une démo complète à écouter avant d'en faire ton propre morceau, partie par partie.", "demo_0", StarterGroup.Demo),
        )
        compose.setContent { PocketStudioTheme { NewProjectPage(starters, QuickUi(), ProjectsActions(), close = {}) } }
        compose.waitForIdle()
        compose.onNodeWithTag("start_others").performScrollTo().performClick()
        compose.waitForIdle()
        // Every family open: each style's own line.
        for (family in listOf("Techno", "House", "Bass music", "Hip-hop")) {
            compose.onNodeWithTag("quick_family_$family").performScrollTo().performClick()
            compose.waitForIdle()
        }
        val root = compose.onNodeWithTag("new_project_list", useUnmergedTree = true).fetchSemanticsNode()
        val out = mutableListOf<String>(); var seen = 0
        fun walk(n: SemanticsNode) {
            val layouts = mutableListOf<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            layouts.firstOrNull()?.let { l -> seen++; if ((0 until l.lineCount).any { l.isLineEllipsized(it) }) out += l.layoutInput.text.text }
            n.children.forEach(::walk)
        }
        walk(root); org.junit.Assert.assertTrue("no text seen", seen > 10)
        return out
    }

    @Test
    fun everyLineReadsWholeInFrench() = assertEquals("cut on « … »", emptyList<String>(), cut(Lang.FR))

    @Test
    fun everyLineReadsWholeInGerman() = assertEquals("cut on « … »", emptyList<String>(), cut(Lang.DE))
}
