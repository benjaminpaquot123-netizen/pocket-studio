package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.SoundTile
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tour 10, lot T10-PLACE: a sound's tile reads in full at 130 % text, each test one acceptance phrase. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi", fontScale = 1.3f)
class Tour10PlaceTileTest {
    @get:Rule
    val compose = createComposeRule()

    /** The texts [wanted] that are cut (an ellipsis, or lines that do not fit). */
    private fun cut(vararg wanted: String): List<String> {
        compose.waitForIdle()
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
        val seen = ArrayList<String>()
        val cut = ArrayList<String>()
        for (n in nodes) {
            val text = n.config[SemanticsProperties.Text].joinToString(" ") { it.text }
            if (text !in wanted) continue
            seen += text
            val r = ArrayList<TextLayoutResult>().also { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.first()
            if (r.hasVisualOverflow || (0 until r.lineCount).any { r.isLineEllipsized(it) }) cut += text
        }
        assertTrue("not shown: ${wanted.toList() - seen.toSet()}", seen.size == wanted.size)
        return cut
    }

    /** A4-L5: « Les sous-titres d'Instruments réels se lisent en entier » (two lines at 130 %). */
    @Test
    fun realInstrumentSubtitleReadsInFull() {
        val line = tr("Elle glisse d'une note à l'autre, rien à télécharger")
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(368.dp)) {
                    SoundTile(tr("Basse 808"), Icons.Filled.GraphicEq, Neon.Magenta, selected = false, onClick = {}, subtitle = line)
                }
            }
        }
        val cut = cut(line)
        assertTrue("cut: $cut", cut.isEmpty())
    }

    /** mo25: « Je lis les noms en entier » (a kept voice's name in a tile of a two-column grid). */
    @Test
    fun aLongNameReadsInFull() {
        val name = "Voix · Ma chanson de l'été"
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(180.dp)) {
                    SoundTile(name, Icons.Filled.MusicNote, Neon.Cyan, selected = false, onClick = {}, subtitle = "Ma voix")
                }
            }
        }
        val cut = cut(name)
        assertTrue("cut: $cut", cut.isEmpty())
    }
}
