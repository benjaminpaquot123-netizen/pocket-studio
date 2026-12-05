package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot T11-C, A4-L6. In Mode simple, « Mes pistes » put « Changer le son » on two lines under a track's name.
 * Acceptance: « "Changer le son" tient sur une ligne. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11ChangeSoundLineTest {
    @get:Rule val compose = createComposeRule()

    @After fun french() { I18n.lang = Lang.FR; I18n.everyday = false }

    private fun cut(l: TextLayoutResult) = l.lineCount != 1 || l.didOverflowHeight || l.isLineEllipsized(0) ||
        l.multiParagraph.intrinsics.maxIntrinsicWidth > l.size.width + 1f

    private fun oneLineEverywhere(scale: Float) {
        val problems = ArrayList<String>()
        val tracks = simpleTracks(com.pocketstudio.app.nav.acidTechnoSong())
        var lang by androidx.compose.runtime.mutableStateOf(Lang.FR)
        I18n.everyday = true
        compose.setContent {
            androidx.compose.runtime.key(lang) {
                PocketStudioTheme {
                    UiScaled(scale) {
                        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp)) {
                            SimpleTracksCard(tracks, SimpleTracksActions())
                        }
                    }
                }
            }
        }
        for (l in Lang.entries) {
            I18n.lang = l
            compose.runOnIdle { lang = l }
            compose.waitForIdle()
            val word = tr("Changer le son")
            val nodes = compose.onAllNodesWithText(word, useUnmergedTree = true).fetchSemanticsNodes()
            if (nodes.isEmpty()) problems += "$l: no « $word » on screen"
            nodes.forEach { node ->
                val out = mutableListOf<TextLayoutResult>()
                node.config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
                val s = node.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { it.text }
                if (s == word && cut(out.single())) problems += "$l: « $s » on ${out.single().lineCount} lines (${out.single().size.width} px)"
            }
        }
        assertTrue(problems.distinct().joinToString("\n"), problems.isEmpty())
    }

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 1.3f)
    fun oneLineWithBigText() = oneLineEverywhere(1f)

    @Test @Config(qualifiers = "w360dp-h640dp")
    fun oneLineWithABigInterface() = oneLineEverywhere(1.3f)

    @Test @Config(qualifiers = "w360dp-h640dp", fontScale = 2f)
    fun oneLineAt200() = oneLineEverywhere(1f)
}
