package com.pocketstudio.app.live

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** V2-037: « Téléphone couché, le nom de chaque piste se lit en entier au-dessus de sa colonne. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w780dp-h360dp-land-xxhdpi")
class T1807NamesWholeTest {
    @get:Rule
    val compose = createComposeRule()

    private fun readable(names: List<String>) {
        val p = Project(drums = DrumPattern().toggle(0, 0), tracks = names.mapIndexed { i, n -> InstrumentTrack(i + 1, n, color = i) }).sanitized()
        compose.setContent { PocketStudioTheme { LiveScreen(LiveScreenUi(p, LiveState.on(0), clock = 0, playing = false), LiveActions()) } }
        compose.waitForIdle()
        val wrong = liveColumnsOf(p).mapNotNull { c ->
            val r = ArrayList<TextLayoutResult>()
            compose.onNodeWithTag("live_col_name_${c.key}", useUnmergedTree = true).fetchSemanticsNode()
                .config[SemanticsActions.GetTextLayoutResult].action!!.invoke(r)
            val t = r.first()
            // The size it is drawn at, from its line's height (15 sp lines for a 13 sp name).
            val sp = t.getLineBottom(0) / t.layoutInput.density.density * 13f / 15f
            "« ${c.name} » at $sp sp, ${t.lineCount} lines".takeIf { t.hasVisualOverflow || sp < 11f }
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun sixTracks() = readable(listOf("Basse", "Souffle montant", "Nappe de cordes", "Voix"))

    @Test
    fun eightTracks() = readable(listOf("Basse", "Piano", "Lead", "Souffle montant", "Nappe de cordes", "Voix"))

    @Test
    @Config(qualifiers = "w640dp-h360dp-land-xxhdpi")
    fun aSmallPhone() = readable(listOf("Basse", "Souffle montant", "Nappe de cordes", "Voix"))
}
