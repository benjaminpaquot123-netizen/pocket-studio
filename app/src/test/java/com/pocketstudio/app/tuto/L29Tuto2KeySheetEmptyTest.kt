package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Scale
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * L29-TUTO-2, TUTOA-54 (t9-11, t9-15: « Dorian était déjà choisi tout seul », « la feuille a sauté »): the song already
 * had another key, so the sheet opened with that scale and root chosen, and the first touch changed the key at once.
 * The sheet opens with nothing chosen; the key is set once both a scale and a root are touched, and the picks stay shown.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class L29Tuto2KeySheetEmptyTest {
    @get:Rule
    val compose = createComposeRule()

    private val tags = Scale.entries.filter { it != Scale.Off }.map { "tuto_scale_${it.name}" } + (0..11).map { "tuto_root_$it" }

    private fun chosen() = tags.filter { compose.onNodeWithTag(it, useUnmergedTree = true).fetchSemanticsNode().config.getOrElse(SemanticsProperties.Selected) { false } }

    @Test
    fun nothingChosenAtOpeningOnASongWithAnotherKey() {
        val wanted = Harmony(root = 5, scale = Scale.Phrygian, lock = true)
        var harmony by mutableStateOf(Harmony(root = 7, scale = Scale.Dorian, lock = true))
        compose.setContent { PocketStudioTheme { Box(Modifier.verticalScroll(rememberScrollState())) { TutoKeySheetContent(harmony, wanted, { harmony = it }, {}) } } }
        compose.waitForIdle()
        assertTrue("chosen at opening: ${chosen()}", chosen().isEmpty())
        compose.onNodeWithTag("tuto_root_5").performClick()
        compose.waitForIdle()
        assertEquals("one touch must not change the key", Harmony(root = 7, scale = Scale.Dorian, lock = true), harmony)
        assertEquals(listOf("tuto_root_5"), chosen())
        compose.onNodeWithTag("tuto_scale_${Scale.Blues.name}").performClick()
        compose.waitForIdle()
        assertEquals(Harmony(root = 5, scale = Scale.Blues, lock = true), harmony)
        assertEquals(listOf("tuto_scale_${Scale.Blues.name}", "tuto_root_5"), chosen())
    }
}
