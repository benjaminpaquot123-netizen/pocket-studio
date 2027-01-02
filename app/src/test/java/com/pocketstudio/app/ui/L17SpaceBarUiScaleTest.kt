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
import com.pocketstudio.ui.UiScaled
import com.pocketstudio.ui.WholeWordsAutoSize
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot L17, ECRANS-RESTES-3 in the app: Réglages › Taille de l'interface at 130 % and 200 % (UiScaled, the phone's font
 * unchanged), every name of the bottom bar is whole: « Structure », never « Struct… » nor « Struc/ture ».
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class L17SpaceBarUiScaleTest {
    @get:Rule
    val compose = createComposeRule()

    private val five = listOf("Mon morceau", "Sons", "Structure", "Mix", "Plus")

    @Test
    fun wholeNamesAt200() = check(2f)

    @Test
    fun wholeNamesAt130() = check(1.3f)

    private fun check(scale: Float) {
        compose.setContent {
            PocketStudioTheme {
                UiScaled(scale) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                        SpaceBar(five.mapIndexed { i, l -> NavEntry("t$i", l, l, Icons.Filled.Star, i == 2) {} })
                    }
                }
            }
        }
        compose.waitForIdle()
        val cut = ArrayList<String>()
        var seen = 0
        for (i in five.indices) {
            val nodes = compose.onAllNodes(hasAnyAncestor(hasTestTag("tab_t$i")), useUnmergedTree = true)
                .fetchSemanticsNodes(atLeastOneRootRequired = false)
            for (n in nodes) {
                val results = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
                val t = results.firstOrNull() ?: continue
                seen++
                if (!WholeWordsAutoSize.fits(t, five[i])) cut += five[i]
            }
        }
        assertTrue("every tab shows its name ($seen of ${five.size})", seen == five.size)
        assertTrue("names cut at ${(scale * 100).toInt()} %: $cut", cut.isEmpty())
    }
}
