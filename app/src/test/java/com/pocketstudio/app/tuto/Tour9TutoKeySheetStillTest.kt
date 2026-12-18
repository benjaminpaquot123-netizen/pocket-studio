package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tour 9, T25 (key sheet, Spanish at 200 %): touching « Frigia » moved « Fa » away from under the finger (the check
 * mark widened the chosen chip and the « Tonalité du morceau » line grew), so the second touch fell on another note.
 * Every chip of the sheet stays where it was after each touch: the scale, then the root.
 */
@RunWith(RobolectricTestRunner::class)
class Tour9TutoKeySheetStillTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun reset() { I18n.lang = Lang.FR }

    private val tags = Scale.entries.filter { it != Scale.Off }.map { "tuto_scale_${it.name}" } + (0..11).map { "tuto_root_$it" }

    private fun places(): Map<String, Rect> = tags.associateWith { compose.onNodeWithTag(it, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }

    private fun moved(before: Map<String, Rect>, after: Map<String, Rect>) =
        tags.filter { t -> val a = before.getValue(t); val b = after.getValue(t); kotlin.math.abs(a.left - b.left) > 1f || kotlin.math.abs(a.top - b.top) > 1f || kotlin.math.abs(a.width - b.width) > 1f }
            .map { "$it ${before[it]} -> ${after[it]}" }

    private fun chipsStayPut(lang: Lang) {
        I18n.lang = lang
        val wanted = Harmony(root = 5, scale = Scale.Phrygian, lock = true)
        var harmony by mutableStateOf(Harmony())
        compose.setContent { PocketStudioTheme { Box(Modifier.verticalScroll(rememberScrollState())) { TutoKeySheetContent(harmony, wanted, { harmony = it }, {}) } } }
        compose.waitForIdle()
        val start = places()
        compose.onNodeWithTag("tuto_scale_${Scale.Phrygian.name}").performClick()
        compose.waitForIdle()
        val afterScale = places()
        val m1 = moved(start, afterScale)
        assertTrue("$lang: chips moved after the scale was touched:\n" + m1.joinToString("\n"), m1.isEmpty())
        compose.onNodeWithTag("tuto_root_5").performClick()
        compose.waitForIdle()
        val m2 = moved(afterScale, places())
        assertTrue("$lang: chips moved after the root was touched:\n" + m2.joinToString("\n"), m2.isEmpty())
    }

    @Test
    @Config(qualifiers = "b+es-w360dp-h800dp", fontScale = 2f)
    fun spanishAt200() = chipsStayPut(Lang.ES)

    @Test
    @Config(qualifiers = "w360dp-h800dp", fontScale = 1.3f)
    fun frenchAt130() = chipsStayPut(Lang.FR)

    @Test
    @Config(qualifiers = "w360dp-h800dp", fontScale = 2f)
    fun germanAt200() = chipsStayPut(Lang.DE)

    @Test
    @Config(qualifiers = "w800dp-h1280dp", fontScale = 1.3f)
    fun englishOnATablet() = chipsStayPut(Lang.EN)
}
