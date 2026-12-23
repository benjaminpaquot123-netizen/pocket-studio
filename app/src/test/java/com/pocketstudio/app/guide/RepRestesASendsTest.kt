package com.pocketstudio.app.guide

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.model.Macros
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideSheet
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * GUIDE-EFFET: « Quand une piste n'a que de la réverbe ou de l'écho d'envoi, sa fiche ne dit plus « Aucun effet : le son passe
 * tel quel » au-dessus de « Envois : réverbe 20 % ». »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h1600dp-xhdpi")
class RepRestesASendsTest {
    @get:Rule val compose = createComposeRule()

    private val song: Project by lazy {
        val style = StarterWizard.style("house")!!
        StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
    }

    private var shown by mutableStateOf<GuideSheet?>(null)

    /** The bass's sheet, no effect in its chain, its [reverb] and [echo] sends and its [macros]. */
    private fun sheet(reverb: Float, echo: Float, macros: List<Float> = Macros.DEFAULTS): GuideSheet {
        val key = "inst:${song.instrumentTracks.first { it.name == "Basse" }.id}"
        val at = GuideAnalyzer.analyze(song).sheets.first { it.track.key == key }.track.channel
        val worn = song.copy(mixer = song.mixer.copy(channels = song.mixer.channels.mapIndexed { i, c ->
            if (i == at) c.copy(inserts = emptyList(), macros = macros, sends = listOf(reverb, echo) + c.sends.drop(2)) else c
        }))
        return GuideAnalyzer.analyze(worn).sheets.first { it.track.key == key }
    }

    private fun texts(s: GuideSheet): List<String> {
        shown = s
        compose.waitForIdle()
        return compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }
    }

    @Test
    fun aTrackWithASendIsNotSaidUntouched() {
        compose.setContent {
            PocketStudioTheme { shown?.let { TrackSheet("Basse", it, listOf("Intro", "Drop"), listOf(SheetTarget(it.track.key, "Basse")), null, TrackSheetActions()) } }
        }
        val none = "Aucun effet : le son passe tel quel."
        val problems = ArrayList<String>()
        for ((reverb, echo) in listOf(0.2f to 0f, 0f to 0.15f, 0.2f to 0.15f)) {
            val said = texts(sheet(reverb, echo))
            assertTrue("the sends are said: $said", said.any { it.startsWith("Envois : réverbe ${Math.round(reverb * 100)} %, écho ${Math.round(echo * 100)} %") })
            if (none in said) problems += "réverbe $reverb, écho $echo: « $none »"
            if (reverb > 0 && echo > 0) compose.onRoot().captureRoboImage("screenshots/rep-restes-a/sends.png")
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
        // Nothing on it, or a send too small to be shown (« 0 % »): said as before.
        assertEquals(1, texts(sheet(0f, 0f)).count { it == none })
        assertEquals(1, texts(sheet(0.004f, 0f)).count { it == none })
        // Macros turned: they are named, a send on or not.
        val macros = Macros.DEFAULTS.mapIndexed { i, v -> if (i == 0) 0.9f else v }
        assertTrue(texts(sheet(0.2f, 0f, macros)).any { it.startsWith("Pas d'effet ajouté ; ces réglages changent le son : Couleur") })
    }
}
