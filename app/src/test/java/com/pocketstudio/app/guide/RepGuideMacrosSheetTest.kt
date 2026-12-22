package com.pocketstudio.app.guide

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.model.Channel
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Macros
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideSheet
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.withFx
import com.pocketstudio.ui.PocketStudioTheme
import kotlin.math.roundToInt
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot REP-GUIDE, TUTOA-48: « Quand un son n'a que des macros (« Petite pièce », « Croustillant », « Distorsion », « Sous
 * l'eau »), sa fiche ne dit pas à la fois « Aucun effet » et « C'est la chaîne « Petite pièce » ». » These four chains add
 * no effect of their own, they only turn the track's macros: the sheet says which ones.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1300dp-xhdpi")
class RepGuideMacrosSheetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    private val macrosOnly = listOf("small_room", "crunch", "distortion", "underwater")

    private val song: Project by lazy {
        val style = StarterWizard.style("jump_up")!!
        StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun worn(c: Channel, preset: String): Channel =
        if (preset == "none") c.copy(inserts = emptyList(), macros = Macros.DEFAULTS) else c.withFx(FxPresets.ALL.first { it.id == preset })

    /** The bass's sheet, its strip wearing chain [preset] (« none »: nothing at all). */
    private fun sheet(preset: String): GuideSheet {
        val bass = song.instrumentTracks.first { it.name == "Basse" }.id
        val at = GuideAnalyzer.analyze(song).sheets.first { it.track.key == "inst:$bass" }.track.channel
        val worn = song.copy(mixer = song.mixer.copy(channels = song.mixer.channels.mapIndexed { i, c -> if (i == at) worn(c, preset) else c }))
        return GuideAnalyzer.analyze(worn).sheets.first { it.track.key == "inst:$bass" }
    }

    private var shown by mutableStateOf<GuideSheet?>(null)

    private fun texts(): List<String> {
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }
    }

    private fun show() = compose.setContent {
        PocketStudioTheme {
            shown?.let { TrackSheet("Basse", it, listOf("Intro", "Drop"), listOf(SheetTarget(it.track.key, "Basse")), null, TrackSheetActions()) }
        }
    }

    @Test
    fun aChainOfMacrosOnlyIsNotCalledNoEffect() {
        show()
        val problems = ArrayList<String>()
        for (lang in listOf(Lang.FR, Lang.DE, Lang.AR)) {
            I18n.lang = lang
            for (id in macrosOnly) {
                shown = null
                compose.waitForIdle()
                shown = sheet(id)
                val said = texts()
                val name = tr(FxPresets.ALL.first { it.id == id }.name)
                assertTrue("${lang.code} $id: the chain's name « $name » is not said:\n" + said.joinToString("\n"), said.any { name in it })
                val none = tr("Aucun effet : le son passe tel quel.")
                if (said.any { it == none || lang == Lang.FR && "Aucun effet" in it }) problems += "${lang.code} $id: « $none » beside « $name »"
                // The macros it turns, each with its value.
                FxPresets.ALL.first { it.id == id }.macros.forEachIndexed { m, v ->
                    val word = tr(Macros.NAMES[m]) + " " + percent((v * 100).roundToInt())
                    if (v != Macros.DEFAULTS[m] && said.none { word in it }) problems += "${lang.code} $id: « $word » is not said"
                }
                if (id == "small_room") compose.onRoot().captureRoboImage("screenshots/rep-guide/macros_${lang.code}.png")
            }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun aTrackWithNothingStillSaysNoEffect() {
        show()
        shown = sheet("none")
        assertEquals("nothing touched: « Aucun effet » once", 1, texts().count { it == "Aucun effet : le son passe tel quel." })
    }
}
