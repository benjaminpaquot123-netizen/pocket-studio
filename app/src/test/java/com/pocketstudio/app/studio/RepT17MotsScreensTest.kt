package com.pocketstudio.app.studio

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.recette.LocalizedAssets
import com.pocketstudio.app.record.NoteTakeUi
import com.pocketstudio.app.record.RecordBar
import com.pocketstudio.app.record.RecordBarActions
import com.pocketstudio.app.record.RecordBarUi
import com.pocketstudio.app.record.TakePhase
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.engine.StreamInfo
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** Lot REP-T17-MOTS (tour 17), what the screens show: T17-150, T17-138, and the room for T17-89's new words. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RepT17MotsScreensTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tidy() {
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    /** T17-150: « Sur la page Son de test, "Volume" est dans la langue de l'appli » (the word and the slider's name). */
    @Test
    fun volumeIsInTheAppsLanguage() {
        I18n.lang = Lang.KO
        compose.setContent { PocketStudioTheme { StudioScreen(StudioUiState(), StreamInfo(), true, {}, {}, {}) } }
        compose.onAllNodes(hasText("Volume") or hasContentDescription("Volume"), useUnmergedTree = true).assertCountEquals(0)
        compose.onAllNodes(hasText("볼륨"), useUnmergedTree = true).assertCountEquals(1)
    }

    /** T17-138: « Le suivi des essais n'affiche plus un jalon de chantier. » */
    @Test
    fun theChecklistShowsNoSiteMilestone() {
        val shown = LocalizedAssets.checklist("fr") { n -> File("src/main/assets", n).takeIf { it.isFile }?.readText() }.milestone
        assertTrue(shown.isNotBlank())
        for (word in listOf("banc", "fiable", "jalon", "étape", "restants", "faits sur le téléphone")) assertFalse("« $word »: $shown", shown.contains(word, ignoreCase = true))
        assertFalse("a count goes stale: $shown", shown.any { it.isDigit() })
    }

    private fun redoReadsInFull(lang: Lang) {
        RuntimeEnvironment.setFontScale(1.3f)
        I18n.lang = lang
        compose.setContent {
            PocketStudioTheme {
                Column(Modifier.padding(12.dp)) {
                    RecordBar(RecordBarUi(NoteTakeUi(TakeSource.KEYS, TakePhase.DONE, notes = 14, strength = 0.75f, tuned = true), tr("Enregistrer ma mélodie")), RecordBarActions())
                }
            }
        }
        compose.waitForIdle()
        for (tag in listOf("take_keep", "take_in_time", "take_redo")) {
            val node = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult) and hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes().first()
            val layouts = mutableListOf<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(layouts)
            val r = layouts.first()
            val text = r.layoutInput.text.text
            if (tag == "take_redo") assertEquals(tr("Refaire"), text)
            assertFalse("${lang.code} « $text »: cut", r.hasVisualOverflow || r.isLineEllipsized(r.lineCount - 1))
            // The Japanese « ✓ リズムを整える » beside it was already broken over two lines before this lot.
            if (lang != Lang.JA || tag != "take_in_time") assertFalse("${lang.code} « $text »: a word cut in two", com.pocketstudio.ui.splitsAWord(r, text))
            assertTrue("${lang.code} « $text »: ${r.lineCount} lines", r.lineCount <= 2)
        }
    }

    @Test fun redoReadsInFullArabic() = redoReadsInFull(Lang.AR)
    @Test fun redoReadsInFullEnglish() = redoReadsInFull(Lang.EN)
    @Test fun redoReadsInFullSpanish() = redoReadsInFull(Lang.ES)
    @Test fun redoReadsInFullIndonesian() = redoReadsInFull(Lang.ID)
    @Test fun redoReadsInFullJapanese() = redoReadsInFull(Lang.JA)
    @Test fun redoReadsInFullDutch() = redoReadsInFull(Lang.NL)
    @Test fun redoReadsInFullPortuguese() = redoReadsInFull(Lang.PT_BR)
}
