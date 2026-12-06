package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Report 0.22.1: the Live's track names were each fitted alone (« Batterie » small, « Acid 303 » big on two lines,
 * « Souffle montant » small): a row of headers of three sizes. « Les noms des pistes du Live ont tous la même taille,
 * et « Acid 303 » tient sur une ligne. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xxhdpi")
class LiveColumnNamesOneSizeTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun theTrackNamesShareOneSize() {
        I18n.lang = Lang.FR
        val names = listOf("Basse", "Piano", "Lead", "Souffle montant", "Voix")
        val p = Project(drums = DrumPattern().toggle(0, 0), tracks = names.mapIndexed { i, n -> InstrumentTrack(i + 1, n, color = i) }).sanitized()
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p, LiveState.on(0, 0), clock = 0, playing = false), LiveActions()) } }
        compose.waitForIdle()
        val shown = compose.onAllNodes(SemanticsMatcher("a column name") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("live_col_name_") == true }, useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false).mapNotNull { n ->
                val r = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(r)
                r.firstOrNull()
            }
        assertTrue("headers found: ${shown.size}", shown.size >= 5)
        // The size an auto-sized text was drawn at: its first line's height (its style keeps the largest size asked).
        val sizes = shown.map { it.layoutInput.text.text to it.getLineBottom(0) }
        assertTrue("line heights $sizes", sizes.maxOf { it.second } - sizes.minOf { it.second } <= 1f)
        val acid = shown.first { it.layoutInput.text.text == "Acid 303" }
        assertTrue("« Acid 303 » on ${acid.lineCount} lines at ${acid.layoutInput.style.fontSize}", acid.lineCount == 1)
    }
}
