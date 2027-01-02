package com.pocketstudio.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot P-10, V2-303: « Je touche « Partie : A » : la liste des parties s'ouvre, ou le texte n'a pas la couleur d'un bouton. » */
@RunWith(RobolectricTestRunner::class)
class P10PartHeaderTest {
    @get:Rule
    val compose = createComposeRule()

    private var parts by mutableStateOf<List<String>?>(null)

    private fun color(): Color {
        compose.waitForIdle()
        val out = ArrayList<TextLayoutResult>()
        compose.onNodeWithTag("part_header_title", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!(out)
        return out.first().layoutInput.style.color
    }

    @Test
    fun theTitleHasAButtonsColourOnlyWhenItOpensTheList() {
        var plain = Color.Unspecified
        var button = Color.Unspecified
        compose.setContent { PocketStudioTheme { plain = Neon.TextPrimary; button = Neon.Cyan; PartHeader(PartHeaderUi(tr("Partie : %s", "A")), parts = parts, newPart = parts?.let { {} }) } }
        assertEquals("no list to open", plain, color())
        parts = listOf("A", "B")
        assertEquals("control: the list opens", button, color())
    }
}
