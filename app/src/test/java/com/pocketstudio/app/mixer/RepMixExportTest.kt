package com.pocketstudio.app.mixer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.pocketstudio.app.rhythm.ExportFormat
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.stemSkips
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-MIX: « Piste par piste » names the user's own tracks (T12-44) and says when the file's bits change (T12-43). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h1600dp")
class RepMixExportTest {
    @get:Rule
    val compose = createComposeRule()

    private val beat = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized()
    private val names = mapOf(0 to "Ma batterie", 1 to "Acid 303", 2 to "Synthé", 3 to "Ma chanson")

    private fun shown(): String = compose.onAllNodes(SemanticsMatcher("text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString("\n") { it.text }

    private fun card(ui: ExportUi, p: Project, song: Boolean = false) = compose.setContent {
        PocketStudioTheme { ExportCard(ui, MixerActions(), hasSong = song, stemSkips = stemSkips(p, song, names)) }
    }

    @Test
    fun trackByTrackNamesMyTracksAndWhatIWillGet() {
        card(ExportUi(what = ExportWhat.Stems, bars = 4), beat)
        val text = shown()
        assertTrue(text, "Tu recevras un fichier WAV par piste, sur 4 mesures : Ma batterie." in text)
        assertTrue(text, "Sans fichier : Acid 303 (vide), Synthé (vide)." in text)
        assertFalse("the fixed list is still there: $text", "batterie, acide, synthé, remix" in text)
    }

    @Test
    fun theRemixStemsAreNamedWithTheirSong() {
        card(ExportUi(what = ExportWhat.Stems, format = ExportFormat.M4a), beat.copy(remix = Remix(setId = "s")))
        val text = shown()
        assertTrue(text, "un fichier M4A par piste" in text && "Ma batterie, Voix (Ma chanson), Batterie (Ma chanson)" in text)
    }

    @Test
    fun nothingToReceiveIsSaid() {
        card(ExportUi(what = ExportWhat.Stems), Project())
        val text = shown()
        assertTrue(text, "Aucun fichier à recevoir : toutes les pistes sont vides ou coupées." in text)
    }

    /** Separate tracks leave in 32-bit float, the mix in 24 bits: the chip touched, a word says it. */
    @Test
    fun theBitsChangedByTrackByTrackAreSaid() {
        var ui by mutableStateOf(ExportUi(what = ExportWhat.Stems))
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(setExportWhat = { ui = ui.copy(what = it) }), hasSong = true) } }
        compose.waitForIdle()
        assertFalse("nothing changed yet: ${shown()}", "l'export passe de" in shown())
        compose.onNodeWithTag("export_what_Stems").performClick()
        compose.waitForIdle()
        assertTrue(shown(), "Avec ce choix, l'export passe de 32 bits flottants à 24 bits." in shown())
        compose.onNodeWithTag("export_what_Stems").performClick()
        compose.waitForIdle()
        assertTrue(shown(), "Avec ce choix, l'export passe de 24 bits à 32 bits flottants." in shown())
        // FLAC: another choice than « Piste par piste » made the bits change, the line goes.
        ui = ui.copy(format = ExportFormat.Flac)
        compose.waitForIdle()
        assertFalse(shown(), "l'export passe de" in shown())
    }

    @Test
    fun theSameBitsSayNothing() {
        var ui by mutableStateOf(ExportUi(what = ExportWhat.Stems, format = ExportFormat.Flac))
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(setExportWhat = { ui = ui.copy(what = it) }), hasSong = true) } }
        compose.onNodeWithTag("export_what_Stems").performClick()
        compose.waitForIdle()
        assertFalse(shown(), "l'export passe de" in shown())
    }

    /**
     * Packet 43: while the files are made every choice is locked, so what explains them folds away and « Annuler » comes
     * up near the progress; the explanations are back once the export is over.
     */
    @Test
    fun aRunningExportBringsCancelUpInsteadOfExplainingLockedChoices() {
        var ui by mutableStateOf(ExportUi(bars = 8, what = ExportWhat.Stems))
        val help = "Sans les effets ni le limiteur de la sortie générale : remises ensemble, les pistes redonnent le mix."
        compose.setContent { PocketStudioTheme { ExportCard(ui, MixerActions(), hasSong = true) } }
        compose.onNodeWithText(help).assertExists()
        ui = ui.copy(running = true, progress = 0.4f)
        compose.onNodeWithText(help).assertDoesNotExist()
        compose.onNodeWithTag("export_cancel").assertExists()
        ui = ui.copy(running = false)
        compose.onNodeWithText(help).assertExists()
    }
}
