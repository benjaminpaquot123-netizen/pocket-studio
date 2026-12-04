package com.pocketstudio.app.projects

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot RESTES-B, FIX-ER2 reste: on a phone lying down, « Mes projets » put its three ways in on one line below a fixed
 * font size (130 %), whatever the language: in Dutch the names came cut (« Een nummer importer… »). The line is chosen
 * by measuring the names: they share it only when the three fit whole.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WaysInMeasuredTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private val tags = listOf("project_wizard", "project_new", "project_import")

    private fun show(lang: Lang, fontScale: Float = 1f) {
        I18n.lang = lang
        compose.setContent {
            val d = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale)) {
                PocketStudioTheme { ProjectsScreen(ProjectsUi(loading = false), "none", emptyList(), ProjectsActions()) }
            }
        }
        compose.waitForIdle()
    }

    private fun cut(tag: String): List<String> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes().mapNotNull { n ->
            val get = n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action ?: return@mapNotNull null
            val out = ArrayList<TextLayoutResult>()
            get(out)
            out.firstOrNull()?.takeIf { it.isLineEllipsized(it.lineCount - 1) }?.layoutInput?.text?.text
        }

    private fun top(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top

    @Test
    @Config(qualifiers = "w640dp-h360dp")
    fun aLongLanguageKeepsItsNamesWhole() {
        show(Lang.NL)
        val cut = tags.flatMap { cut(it) }
        assertTrue("names cut: $cut", cut.isEmpty())
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp")
    fun aNameTooLongAtThisSizeStacksTheWaysIn() {
        show(Lang.FR)
        assertTrue("the ways in still share one line", top("project_new") > top("project_wizard") + 1f)
        val cut = tags.flatMap { cut(it) }
        assertTrue("names cut: $cut", cut.isEmpty())
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp")
    fun namesThatFitStillShareOneLine() {
        show(Lang.FR, fontScale = 0.8f)
        assertEquals(top("project_wizard"), top("project_new"), 1f)
        assertTrue("names cut: ${tags.flatMap { cut(it) }}", tags.flatMap { cut(it) }.isEmpty())
    }
}
