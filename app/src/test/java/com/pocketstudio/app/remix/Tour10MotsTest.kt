package com.pocketstudio.app.remix

import com.pocketstudio.app.sounds.SoundLooks
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.separation.Demucs
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Tour 10, lot T10-MOTS (lexicon and texts): what the user reads, in the words the app uses everywhere.
 *  - mo4: « Je ne lis jamais "projet" pour mon morceau (sauf "Mes projets"). »
 *  - mo5: « La même action s'appelle partout "Partager" : je ne lis ni "Renvoyer" ni "l'export". »
 *  - G-7: « Quand je dépose une voix, la phrase me dit que ma voix se cale sur le tempo de mon morceau, avec les deux
 *    nombres justes. »
 *  - mo8, mo9: « Chanson », « Solo » and the pads' names are translated in every language (Hindi included).
 *  - mo29: « Une piste garde la même couleur partout (Stems, Remix). »
 *  - MISC-06: « La bannière du guide tient sur une ligne. »
 *  - T10 (Remix): « Sur tablette en paysage, Remix remplit la hauteur ou se centre. »
 */
class Tour10MotsTest {
    private val root = "src/main/java/com/pocketstudio/app/"
    private val files = listOf(
        "remix/RemixScreen.kt", "export/MyExports.kt", "export/SaveProjectZip.kt", "projects/ProjectsScreen.kt",
        "settings/SettingsScreen.kt", "guide/GuideViewModel.kt", "guide/GuidePanel.kt", "live/LiveRemixCells.kt",
    )

    @After fun french() { I18n.lang = Lang.FR }

    /** Every French text these screens show through tr(…). */
    private fun shownTexts(): List<Pair<String, String>> = files.flatMap { f ->
        val src = File(root + f).readText()
        Regex("""\btr\(\s*"((?:[^"\\]|\\.)*)"""").findAll(src).map { f to it.groupValues[1] }.toList()
    }

    @Test
    fun mo4_noProjectWordForTheSong() {
        val wrong = shownTexts().filter { (_, t) ->
            Regex("""\bprojets?\b""", RegexOption.IGNORE_CASE).containsMatchIn(t.replace("Mes projets", ""))
        }
        assertTrue("« projet » still shown:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun mo5_shareIsTheOneVerb() {
        val wrong = shownTexts().filter { (_, t) -> Regex("renvoy|export", RegexOption.IGNORE_CASE).containsMatchIn(t) }
        assertTrue("« Renvoyer » / « export » still shown:\n" + wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test
    fun g7_theSongFollowsMySongsTempoWithBothNumbers() {
        I18n.lang = Lang.FR
        assertEquals(
            "La chanson (120 BPM) se cale sur le tempo de ton morceau (174 BPM), sans changer de hauteur.",
            tempoLine(followTempo = true, songBpm = 120.0, projectBpm = 174.0),
        )
        assertEquals(
            "Ton morceau est à 174 BPM, la chanson à 120,5 BPM : les pistes gardent leur vitesse et se décalent.",
            tempoLine(followTempo = false, songBpm = 120.5, projectBpm = 174.0),
        )
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            I18n.lang = lang
            val line = tempoLine(followTempo = true, songBpm = 120.0, projectBpm = 174.0)
            assertTrue("$lang: both tempos in « $line »", "120" in line && "174" in line && "chanson" !in line)
        }
    }

    @Test
    fun mo8_mo9_songSoloAndPadsTranslatedEverywhere() {
        val live = File(root + "live/LiveRemixCells.kt").readText()
        assertTrue("the Live's song column says tr(\"Chanson\")", "ifBlank { tr(\"Chanson\") }" in live)
        val keys = listOf("Chanson", "Solo") + DefaultNames.KIT_VOICES + DefaultNames.KIT_PADS
        for (lang in Lang.entries.filter { it != Lang.FR }) {
            val table = I18n.table(lang)
            val missing = keys.filter { table[it].isNullOrBlank() }
            assertTrue("$lang misses: $missing", missing.isEmpty())
        }
        val hi = I18n.table(Lang.HI)
        // The pads' Hindi names stay as the tutorials write them (tuto_*.json, lot L6): only « Chanson » and « Solo » here.
        val latin = listOf("Chanson", "Solo").filter { Regex("[A-Za-z]").containsMatchIn(hi.getValue(it)) }.map { "$it=${hi[it]}" }
        assertTrue("Hindi still in Latin letters: $latin", latin.isEmpty())
    }

    @Test
    fun mo29_aStemHasItsFamilyColourOnEveryScreen() {
        val family = mapOf("drums" to "batterie", "bass" to "basse", "vocals" to "voix")
        Demucs.STEMS.forEachIndexed { i, stem ->
            assertEquals("stem $stem", SoundLooks.of(family[stem] ?: "claviers").color, stemColor(i))
        }
    }

    @Test
    fun misc06_theGuideBannerHoldsOnOneLine() {
        val bar = File(root + "guide/GuidePanel.kt").readText()
        assertTrue("the folded guide step holds on one line", "maxLines = if (open) Int.MAX_VALUE else 1" in bar)
    }

    @Test
    fun t10_remixCentresItsPanesOnALyingTablet() {
        val src = File(root + "remix/RemixScreen.kt").readText()
        assertTrue("Remix centres its columns when two panes show", "Arrangement.spacedBy(12.dp, Alignment.CenterVertically)" in src)
    }
}
