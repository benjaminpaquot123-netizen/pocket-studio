package com.pocketstudio.app.mixer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.app.ui.acidPlays
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * F64, guards (no code changed):
 * - SONS-54 « quand le morceau a une piste Acid 303 et une piste Voix, je les retrouve sous ces noms dans Mon morceau
 *   et dans le Mix »: « Mes pistes » (Mon morceau, drawn by AppRoot, another lot) and the Mode simple's Mix take
 *   their names from simpleTracks: its list is checked, and the Mix on screen, for « Acid 303 » and « Voix »
 *   (in each language).
 * - SONS-17, the SimpleMix side « police grande (130 à 200 %), les noms des pistes du Mix sans coupure au milieu
 *   d'un mot »: the same project (drums, Acid 303, the instruments, Voix) on a 360 dp phone, every language.
 *   The pro Console's names are another lot (Console.kt).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F64TrackNamesTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val song = acidTechnoSong().let { it.copy(audioTracks = listOf(AudioTrack(0, "Voix"))) }

    private fun texts(tag: String): List<String> =
        compose.onAllNodes((hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag))) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().map { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }

    /** Shows the Mix in each language and gives [check] the names it should show; returns what went wrong. */
    private fun eachLanguage(fontScale: Float, check: (Lang, List<String>) -> List<String>): List<String> {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(Lang.FR)
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(1f) {
                        PocketStudioTheme {
                            SimpleMixScreen(
                                SimpleMixUi(DefaultNames.shown(song.name), simpleTracks(song), emptyMap(), 0f, false, null, null),
                                { meters }, { loudness }, SimpleMixActions(), words = { OutputWords.GOOD },
                            )
                        }
                    }
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            problems += check(l, simpleTracks(song).map { it.name })
        }
        return problems
    }

    @Test
    fun sons54_theAcidAndTheVoiceKeepTheirNames() {
        assertTrue("the song's Acid 303 plays nowhere", acidPlays(song))
        val problems = eachLanguage(1f) { l, names ->
            val acid = tr("Acid 303")
            val voice = DefaultNames.shown("Voix")
            val shown = texts("simple_mix")
            buildList {
                if (l == Lang.FR && (acid != "Acid 303" || voice != "Voix")) add("fr: « $acid », « $voice »")
                // « Mes pistes » in Mon morceau.
                if (acid !in names || voice !in names) add("${l.code} Mes pistes: $names")
                // The Mix's columns.
                if (shown.none { it == acid } || shown.none { it == voice }) add("${l.code} Mix: $shown")
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    private fun cutNames(fontScale: Float) = eachLanguage(fontScale) { l, names ->
        val cut = CutWords.under(compose, "simple_mix").filterNot { it.text.startsWith(" · ") || it.tags.any { t -> t.startsWith("help_") } }
        val shown = texts("simple_mix")
        cut.map { "${l.code} font ${(fontScale * 100).toInt()} %: $it" } +
            // The drums say « Batterie ▸ » (they open on their sounds).
            names.filter { n -> shown.none { it == n || it.startsWith("$n ") } }.map { "${l.code}: « $it » not shown whole" }
    }

    @Test
    fun sons17_theTrackNamesAreWholeWithThePhonesFontAt130() {
        val problems = cutNames(1.3f)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun sons17_theTrackNamesAreWholeWithThePhonesFontAt200() {
        val problems = cutNames(2f)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
