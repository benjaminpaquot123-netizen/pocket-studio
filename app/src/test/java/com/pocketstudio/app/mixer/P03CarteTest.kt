package com.pocketstudio.app.mixer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.export.ExportOptions
import com.pocketstudio.app.rhythm.ExportFade
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot P-03, the export card: what a loop's file lasts, « Piste par piste », the bars chosen. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h2600dp")
class P03CarteTest {
    @get:Rule
    val compose = createComposeRule()

    private var ui by mutableStateOf(ExportUi())

    @Before
    fun french() { I18n.lang = Lang.FR }

    private fun card(first: ExportUi, song: Boolean = true) {
        ui = first
        compose.setContent {
            PocketStudioTheme {
                ExportCard(
                    ui,
                    MixerActions(
                        setExportWhat = { ui = ui.copy(what = it) }, setExportFade = { ui = ui.copy(fade = it) },
                        pro = MasterProActions(setExportOptions = { ui = ui.copy(pro = it) }),
                    ),
                    hasSong = song,
                )
            }
        }
        compose.waitForIdle()
    }

    private fun shown(): String = compose.onAllNodes(SemanticsMatcher("text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString("\n") { it.text }

    private fun touch(tag: String) { compose.onNodeWithTag(tag).performClick(); compose.waitForIdle() }
    private fun top(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.top

    // V2-227: a loop's file goes on after its last bar: the card says so.
    @Test
    fun aLoopSaysWhatIsAddedAtItsEnd() {
        card(ExportUi(what = ExportWhat.Loop, bars = 8, fade = ExportFade.None))
        compose.onNodeWithTag("export_loop_end").assertTextEquals("Après la dernière mesure, le fichier laisse le son s'éteindre : 10 s de plus au maximum.")
        touch("export_what_Song")
        compose.onNodeWithTag("export_loop_end").assertDoesNotExist()
    }

    // V2-228: a fade chosen for the song, kept by the loop, is said.
    @Test
    fun aLoopWithAFadeWarns() {
        card(ExportUi(what = ExportWhat.Song, fade = ExportFade.Long))
        compose.onNodeWithTag("export_loop_end").assertDoesNotExist()
        touch("export_what_Loop")
        compose.onNodeWithTag("export_loop_end").assertTextEquals("Le fondu baisse le son à la fin : la boucle ne s'enchaînera pas. Pour qu'elle tourne, choisis « Aucun ».")
        touch("export_fade_None")
        assertFalse("ne s'enchaînera pas" in shown())
    }

    // V2-306: the chip stays under the finger, from the song or from the loop, there and back.
    @Test
    fun trackByTrackStaysInPlace() {
        card(ExportUi(what = ExportWhat.Song, fade = ExportFade.Short, songBars = 16))
        touch("export_advanced")
        for (from in listOf("export_what_Song", "export_what_Loop")) {
            touch(from)
            val before = top("export_what_Stems")
            touch("export_what_Stems")
            assertEquals("$from, on", before, top("export_what_Stems"), 0.5f)
            compose.onNodeWithTag("export_stems_master").assertIsDisplayed()
            compose.onNodeWithTag("export_fade_Short").assertIsNotEnabled()
            assertTrue(shown(), "Piste par piste, il n'y a pas de fondu de fin." in shown())
            touch("export_what_Stems")
            assertEquals("$from, off", before, top("export_what_Stems"), 0.5f)
            compose.onNodeWithTag(from).fetchSemanticsNode().let { assertEquals(true, it.config.getOrNull(SemanticsProperties.Selected)) }
        }
    }

    // V2-306, on a narrow phone (seen on a capture): « 32 bits flottants » took a second line above the chip.
    @Test
    @org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
    @Config(qualifiers = "w360dp-h2600dp-xhdpi")
    fun trackByTrackStaysInPlaceOnANarrowPhone() {
        card(ExportUi(what = ExportWhat.Song, format = ExportFormat.Wav, fade = ExportFade.Long, songBars = 16))
        touch("export_advanced")
        for (limited in listOf(true, false)) for (from in listOf("export_what_Song", "export_what_Loop")) {
            ui = ui.copy(noLimiter = !limited)
            touch(from)
            val before = top("export_what_Stems")
            touch("export_what_Stems")
            assertEquals("$from, limiter $limited", before, top("export_what_Stems"), 0.5f)
            touch("export_what_Stems")
        }
    }

    // V2-306, no song yet: the tracks last as long as the loop, whose length stays to be chosen.
    @Test
    fun trackByTrackOfALoopKeepsItsLength() {
        card(ExportUi(what = ExportWhat.Loop, bars = 4, fade = ExportFade.None), song = false)
        touch("export_advanced")
        val before = top("export_what_Stems")
        touch("export_what_Stems")
        assertEquals(before, top("export_what_Stems"), 0.5f)
        compose.onNodeWithTag("export_bars_4").assertIsDisplayed()
    }

    // V2-307: the report's choice stays, greyed, with its reason.
    @Test
    fun theReportStaysGreyedTrackByTrack() {
        card(ExportUi(what = ExportWhat.Stems, songBars = 16))
        touch("export_final")
        compose.onNode(hasTestTag("export_report") and hasText("Rapport avec le fichier")).assertIsNotEnabled()
        compose.onNodeWithTag("export_report_why").assertTextEquals("Le rapport mesure le morceau entier : il n'y en a pas piste par piste.")
        touch("export_what_Stems")
        compose.onNode(hasTestTag("export_report") and hasText("Rapport avec le fichier")).performClick()
        assertFalse(ui.pro.report)
        compose.onNodeWithTag("export_report_why").assertDoesNotExist()
    }

    // V2-411: the button says the bars, or the part, it makes.
    @Test
    fun theButtonSaysTheBarsChosen() {
        card(ExportUi(what = ExportWhat.Song, songBars = 64, parts = 4, pro = ExportOptions(fromBar = 36, toBar = 42)))
        compose.onNodeWithTag("export").assertTextEquals("Créer le fichier des mesures 36 à 42")
        ui = ui.copy(pro = ExportOptions(fromBar = 36, toBar = 36))
        compose.onNodeWithTag("export").assertTextEquals("Créer le fichier de la mesure 36")
        ui = ui.copy(pro = ExportOptions(part = 1))
        compose.onNodeWithTag("export").assertTextEquals("Créer le fichier de la partie 2")
        ui = ui.copy(pro = ExportOptions())
        compose.onNodeWithTag("export").assertTextEquals("Créer le fichier du morceau")
        ui = ui.copy(what = ExportWhat.Loop, bars = 8, pro = ExportOptions(fromBar = 36, toBar = 42))
        compose.onNodeWithTag("export").assertTextEquals("Créer le fichier de 8 mesures")
    }

    // V2-413: one bar at a time, never past the song nor before the start.
    @Test
    fun theBarsMoveOneByOne() {
        card(ExportUi(what = ExportWhat.Song, format = ExportFormat.Wav, songBars = 43, pro = ExportOptions(fromBar = 41, toBar = 42)))
        touch("export_advanced"); touch("export_final")
        touch("export_range_to_more")
        assertEquals(41 to 43, ui.pro.fromBar to ui.pro.toBar)
        compose.onNodeWithTag("export_range_to_more").assertIsNotEnabled()
        touch("export_range_to_less"); touch("export_range_to_less")
        assertEquals(41 to 41, ui.pro.fromBar to ui.pro.toBar)
        compose.onNodeWithTag("export_range_to_less").assertIsNotEnabled()
        touch("export_range_from_more")
        assertEquals("the end follows the start", 42 to 42, ui.pro.fromBar to ui.pro.toBar)
        touch("export_range_from_less")
        assertEquals(41 to 42, ui.pro.fromBar to ui.pro.toBar)
    }

    // V2-413: bars chosen, then the song made shorter: the lines, the choice and the button say the same bar, and « − » moves it.
    @Test
    fun theBarsStayInAShorterSong() {
        card(ExportUi(what = ExportWhat.Song, format = ExportFormat.Wav, songBars = 20, pro = ExportOptions(fromBar = 36, toBar = 42)))
        touch("export_advanced"); touch("export_final")
        compose.onNodeWithTag("export").assertTextEquals("Créer le fichier de la mesure 20")
        val said = shown()
        assertTrue(said, "Début : mesure 20" in said && "Fin : mesure 20" in said)
        assertFalse(said, "36" in said || "42" in said)
        compose.onNodeWithTag("export_range_from_more").assertIsNotEnabled()
        touch("export_range_from_less")
        assertEquals(19 to 20, ui.pro.fromBar to ui.pro.toBar)
    }
}
