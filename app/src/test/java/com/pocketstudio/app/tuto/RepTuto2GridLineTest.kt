package com.pocketstudio.app.tuto

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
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
 * REP-TUTO-2, T12-09: « Après la dernière case d'une étape (téléphone, ko, Simple), la ligne de la grille me dit en mots
 * la suite, pas seulement un bouton. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp")
class RepTuto2GridLineTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() { I18n.lang = Lang.FR; TutoHints.reset() }

    private class Case(val name: String, val says: String, val elsewhere: Pair<Int, Int>? = null, val copy: (() -> Unit)? = null, val toPad: Pair<String, () -> Unit>? = null)

    @Test
    fun afterTheLastCellTheLineSaysWhatComesNext() {
        val wrong = ArrayList<String>()
        val cases = listOf(
            Case("copy", "", copy = {}),
            Case("other bar", "3", elsewhere = 2 to 4),
            Case("other pad", "Clap", toPad = "Clap" to {}),
        )
        var shown by mutableStateOf(cases.first())
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            val c = shown
            androidx.compose.runtime.key(lang, c) {
                PocketStudioTheme { Box(Modifier.width(296.dp)) { TutoGridLine(bar = 0, bars = 4, pad = "Kick", here = 0, elsewhere = c.elsewhere, go = {}, copy = c.copy, toPad = c.toPad) } }
            }
        }
        for (l in listOf(Lang.FR, Lang.KO)) for (c in cases) {
            I18n.lang = l
            lang = l; shown = c
            compose.waitForIdle()
            val text = compose.onNodeWithTag("tuto_grid_status", useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text)?.joinToString { it.text }.orEmpty()
            val words = text.removePrefix("Kick").removePrefix(" · ")
            if (words.isBlank() || !words.contains(c.says)) wrong += "$l ${c.name}: « $text »"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }
}
