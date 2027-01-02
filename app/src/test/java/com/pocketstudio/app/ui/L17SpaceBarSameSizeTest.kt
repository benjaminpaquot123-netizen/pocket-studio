package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L17, ECRANS-RESTES-3: « À 200 %, les noms de la barre compacte ont tous la même taille. » Every tab's name is
 * drawn at one shared size (the size the longest one needs), not each at its own (DESIGN.md, principle 11).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class L17SpaceBarSameSizeTest {
    @get:Rule
    val compose = createComposeRule()

    private val seven = listOf("Mon morceau", "Rythme", "Clavier", "Sons", "Mix", "Partager", "Plus")
    private val five = listOf("Mon morceau", "Sons", "Structure", "Mix", "Plus")

    @Test @Config(fontScale = 2f)
    fun sevenTabsAt200() = check(seven)

    @Test @Config(fontScale = 2f)
    fun fiveTabsAt200() = check(five)

    @Test @Config(fontScale = 1.3f)
    fun fiveTabsAt130() = check(five)

    private fun check(labels: List<String>) {
        // The first word of each name as drawn at 10 sp, unscaled: its drawn width over this gives the size it was drawn at.
        val reference = HashMap<String, Float>()
        compose.setContent {
            PocketStudioTheme {
                val measurer = androidx.compose.ui.text.rememberTextMeasurer()
                val style = androidx.compose.material3.MaterialTheme.typography.labelSmall
                for (l in labels) {
                    val w = l.substringBefore(' ')
                    reference[l] = measurer.measure(w, style.copy(fontSize = androidx.compose.ui.unit.TextUnit(10f, androidx.compose.ui.unit.TextUnitType.Sp), letterSpacing = androidx.compose.ui.unit.TextUnit(0f, androidx.compose.ui.unit.TextUnitType.Sp)), softWrap = false).size.width.toFloat()
                }
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                    SpaceBar(labels.mapIndexed { i, l -> NavEntry("t$i", l, l, Icons.Filled.Star, i == 0) {} })
                }
            }
        }
        compose.waitForIdle()
        val sizes = LinkedHashMap<String, Float>()
        for (i in labels.indices) {
            val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag("tab_t$i")), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            for (n in nodes) {
                val results = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                val t = results.firstOrNull() ?: continue
                val word = labels[i].substringBefore(' ').length
                val drawn = t.getBoundingBox(word - 1).right - t.getBoundingBox(0).left
                sizes[labels[i]] = 10f * drawn / reference.getValue(labels[i])
            }
        }
        assertTrue("every tab shows its name: $sizes", sizes.size == labels.size)
        val spread = sizes.values.max() - sizes.values.min()
        assertTrue("the names differ in size: $sizes", spread < 0.3f)
    }
}
