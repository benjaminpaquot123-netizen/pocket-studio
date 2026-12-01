package com.pocketstudio.app.instruments

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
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

/**
 * Tour 11, lot T11-RESTES1, mo25 (library part): « Je lis les noms en entier (Voix · Ma chanson) ». A kept sound's tile in
 * « Ma bibliothèque » (badge « À moi », edit and « Poser » after the name) at 200 % on a 360 dp phone: the name takes the
 * largest size that holds it whole, down to 11 sp as seen at 100 %; past that it rolls by, never « … ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 2f)
class Tour11RestesTileNameTest {
    @get:Rule
    val compose = createComposeRule()

    private fun nameLayout(name: String): TextLayoutResult {
        compose.waitForIdle()
        val node = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true).fetchSemanticsNodes()
            .single { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } == name }
        return ArrayList<TextLayoutResult>().also { node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(it) }.first()
    }

    private fun tile(name: String, width: Int) {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(width.dp)) {
                    SoundTile(
                        name, Icons.Filled.MusicNote, Neon.Cyan, selected = false, onClick = {}, subtitle = "Voix · 0:04", badge = "À moi",
                        trailing = {
                            Row {
                                IconButton(onClick = {}) { Icon(Icons.Filled.Edit, contentDescription = null) }
                                FilledTonalButton(onClick = {}) { Text("Poser") }
                            }
                        },
                    )
                }
            }
        }
    }

    private fun assertWhole(name: String, width: Int) {
        tile(name, width)
        val r = nameLayout(name)
        val ellipsized = (0 until r.lineCount).any { r.isLineEllipsized(it) }
        val shown = r.layoutInput.style.fontSize.value * 2f
        assertTrue("« $name » in $width dp: ellipsized=$ellipsized overflow=${r.hasVisualOverflow} lines=${r.lineCount}", !ellipsized && !r.hasVisualOverflow)
        assertTrue("« $name » at $shown sp on screen (under 11)", shown >= 10.99f)
    }

    @Test
    fun aKeptVoiceNameReadsWholeAt200() = assertWhole("Voix · Ma chanson", 344)

    @Test
    fun aLongKeptNameNeverEndsInDots() = assertWhole("Voix · Ma chanson de l'été au bord de la mer", 344)
}
