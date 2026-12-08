package com.pocketstudio.app.mixer

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.app.ui.simpleTracks
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
 * F64, CMA-74 (seats t9-16, t9-40: « carte Batterie plus haute que ses voisines », « tira Batería desalineada »):
 * in the Mode simple's Mix every column (the drums', each track's, « Sortie ») starts and ends on the same lines, and
 * their faders start on the same line, at the phone's font at 100 % and 130 % and Réglages › Taille 130 %.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F64MixColumnsTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val song = acidTechnoSong()

    private fun misaligned(label: String, uiScale: Float, fontScale: Float, langs: List<Lang>): List<String> {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(langs.first())
        val meters = FloatArray(NativeEngine.METERS)
        val loudness = FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE }
        val tracks = simpleTracks(song)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(uiScale) {
                        PocketStudioTheme {
                            SimpleMixScreen(
                                SimpleMixUi("Acid techno", simpleTracks(song), emptyMap(), 0f, false, null, null),
                                { meters }, { loudness }, SimpleMixActions(), words = { OutputWords.GOOD },
                            )
                        }
                    }
                }
            }
        }
        val problems = ArrayList<String>()
        for (l in langs) {
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            for (open in listOf(false, true)) {
                if (open) {
                    compose.onNodeWithTag("mix_drums_expand").performSemanticsAction(SemanticsActions.OnClick)
                    compose.waitForIdle()
                }
                val columns = tracks.map { "mix_strip_${it.ch}" } + "mix_out"
                // A column scrolled out of sight (the drums open on their sounds) has no bounds: only those seen are compared.
                val boxes = columns.associateWith { compose.onAllNodesWithTag(it, useUnmergedTree = true).fetchSemanticsNodes().first().boundsInRoot }
                    .filterValues { it.width > 0f }
                val faders = (tracks.map { "mix_fader_${it.ch}" } + "mix_out_fader")
                    .associateWith { compose.onNodeWithTag(it, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot }
                    .filterValues { it.width > 0f }
                val state = "$label ${l.code} ${if (open) "open" else "folded"}"
                if (boxes.size < 2 && !open) problems += "$state: only ${boxes.keys} seen"
                val top = boxes.getValue("mix_strip_0").top
                val bottom = boxes.getValue("mix_strip_0").bottom
                boxes.forEach { (tag, b) ->
                    if (kotlin.math.abs(b.top - top) > 1f || kotlin.math.abs(b.bottom - bottom) > 1f)
                        problems += "$state: $tag from ${b.top} to ${b.bottom}, the drums' column from $top to $bottom"
                }
                val faderTop = faders.getValue("mix_fader_0").top
                faders.forEach { (tag, b) ->
                    if (kotlin.math.abs(b.top - faderTop) > 1f) problems += "$state: $tag starts at ${b.top}, the drums' fader at $faderTop"
                }
            }
            compose.onNodeWithTag("mix_drums_expand").performSemanticsAction(SemanticsActions.OnClick)
            compose.waitForIdle()
        }
        return problems
    }

    @Test
    fun theColumnsAreAlignedAtTheUsualSize() {
        val problems = misaligned("font 100 %", 1f, 1f, listOf(Lang.FR, Lang.ES, Lang.IT, Lang.DE))
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun theColumnsAreAlignedWithThePhonesFontAt130() {
        val problems = misaligned("font 130 %", 1f, 1.3f, Lang.entries)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun theColumnsAreAlignedAtTaille130() {
        val problems = misaligned("Taille 130 %", 1.3f, 1f, Lang.entries)
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
