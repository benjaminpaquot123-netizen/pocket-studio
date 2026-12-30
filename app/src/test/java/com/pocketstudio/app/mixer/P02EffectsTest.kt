package com.pocketstudio.app.mixer

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.click
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.FxPresets
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Macros
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.withFx
import com.pocketstudio.model.withInsertScenes
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Lot P-02, a track's effects.
 * V2-216: « Je regarde une tranche puis sa fiche : le nombre d'effets est le même. »
 * V2-248: « Le compte des effets tient compte de l'ambiance, ou dit qu'elle est à part. »
 * V2-255: « Éteindre la dernière partie ne me remet pas l'effet partout sans me le dire. »
 * V2-313: « J'enregistre et j'ouvre les effets d'une piste : un voyant d'enregistrement reste visible. »
 * V2-380: « Je touche « Remplacer » : l'ambiance choisie reste à l'écran. »
 * V2-279: « Je lis dans la question tout ce qui va partir : effets, écho et courbe dessinée. »
 * V2-379: « Je n'ai réglé aucun effet : la question ne dit pas que je l'ai fait. »
 * V2-381: « Je retouche une ambiance : son nom reste, marqué « retouché ». »
 * V2-382: « Je touche deux fois un curseur : il revient à la valeur de l'ambiance, ou l'aide dit qu'il revient à 0. »
 * V2-383: « En grande police, je lis en entier les quatre bords du carré. »
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h640dp-port-hdpi")
class P02EffectsTest {
    @get:Rule
    val compose = createComposeRule()

    private var channel by mutableStateOf(Channel())
    private val quick = QuickFxActions(
        applyFx = { _, id -> channel = channel.withFx(FxPresets.byId(id)!!) },
        setMacro = { _, m, v -> channel = channel.copy(macros = channel.macros.mapIndexed { i, o -> if (i == m) v else o }) },
    )

    @Before
    fun full() = SettingsStore.update(ApplicationProvider.getApplicationContext<Application>()) { it.copy(simpleMode = false) }

    @After
    fun clear() { PlayedCurves.ui = null }

    private fun texts(tag: String): String {
        val out = StringBuilder()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { out.append(it.text).append(' ') }
            n.children.forEach(::walk)
        }
        walk(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode())
        return out.toString()
    }

    private fun page(scale: Float = 1f, height: Int = 600, content: @androidx.compose.runtime.Composable () -> Unit) {
        compose.setContent {
            PocketStudioTheme {
                val d = LocalDensity.current
                CompositionLocalProvider(LocalDensity provides Density(d.density, scale)) {
                    Column(Modifier.height(height.dp).testTag("page").verticalScroll(rememberScrollState())) { content() }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun box() = page { EffectsBox(1, channel, MixerActions(quick = quick)) }

    /** An effect and two quick controls moved: the strip's number is the sheet's. */
    @Test
    fun theStripAndItsSheetCountTheSameEffects() {
        val both = Channel(inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION))), macros = listOf(0.5f, 0.4f, 0.3f, 0f))
        compose.setContent {
            PocketStudioTheme {
                Column {
                    Box(Modifier.height(380.dp)) {
                        Console(BASIC_STRIPS, Project().mixer.channels.mapIndexed { i, c -> if (i == 0) both else c }, { FloatArray(64) }, MixerActions(), emptyMap(), {}, {})
                    }
                    EffectsBox(0, both, MixerActions(quick = quick), compact = true)
                }
            }
        }
        compose.waitForIdle()
        assertEquals("3", texts("strip_fx_0").trim())
        assertTrue(texts("fx_chain_0"), texts("fx_chain_0").contains(tr("Effets · %d", 3)))
    }

    @Test
    fun theSheetCountsTheAmbiencesQuickControls() {
        channel = Channel(inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION))), macros = listOf(0.5f, 0.4f, 0.3f, 0f))
        box()
        assertTrue(texts("fx_chain_1"), texts("fx_chain_1").contains(tr("Effets · %d", 3)))
    }

    @Test
    fun theLastPartPutOutLeavesTheEffectNowhereAndSaysSo() {
        val song = Project(scenes = listOf(Scene("A"), Scene("B"), Scene("C")), song = listOf(SongPart(scene = 0), SongPart(scene = 2)))
        var inserts by mutableStateOf(Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION).copy(scenes = setOf(0)))))
        var picked: Set<Int>? = setOf(-1)
        val actions = MixerActions(scenes = MutableStateFlow(playsInLabels(song)), setInsertScenes = { _, _, s ->
            picked = s
            inserts = Project(mixer = Project().mixer.copy(channels = Project().mixer.channels.mapIndexed { i, c -> if (i == 0) c.copy(inserts = inserts) else c }))
                .withInsertScenes(0, 0, s).mixer.channels[0].inserts
        })
        page { InsertChain(0, inserts, actions) }
        compose.onNodeWithTag("fx_scene_0_0_0").performScrollTo().performClick()
        compose.waitForIdle()
        assertFalse("the effect is back everywhere", picked == null)
        assertTrue("it plays in a part of the song: $picked", listOf(0, 2).none { inserts[0].playsIn(it) })
        compose.onNodeWithTag("fx_scenes_none_0_0").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun theRecordingLightStaysOverATracksEffects() {
        PlayedCurves.ui = AutomationUi(recording = true)
        box()
        compose.onNodeWithText(tr("● Enregistrement")).assertIsDisplayed()
        PlayedCurves.ui = AutomationUi(recording = false)
        compose.waitForIdle()
        assertEquals(0, compose.onAllNodesWithText(tr("● Enregistrement")).fetchSemanticsNodes().size)
    }

    /** The strip's sheet and the pads' one: the light is there as they open, and still there down at the effects. */
    @Test
    fun theRecordingLightStaysWhenTheSheetScrolls() {
        PlayedCurves.ui = AutomationUi(recording = true)
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxSize()) { Console(BASIC_STRIPS, Project().mixer.channels, { FloatArray(64) }, MixerActions(quick = quick), emptyMap(), {}, {}) } }
        }
        compose.waitForIdle()
        fun light(where: String) {
            assertEquals(where, 1, compose.onAllNodesWithText(tr("● Enregistrement")).fetchSemanticsNodes().size)
            compose.onNodeWithText(tr("● Enregistrement")).assertIsDisplayed()
        }
        compose.onNodeWithTag("strip_0").performTouchInput { click(Offset(centerX, 4f * density)) }
        compose.waitForIdle()
        light("the strip's sheet as it opens")
        compose.onNodeWithTag("send_0_0").performScrollTo()
        compose.waitForIdle()
        light("the strip's sheet at its foot")
        compose.onNodeWithTag("strip_pads_0").performScrollTo().performClick()
        compose.waitForIdle()
        light("the pads' sheet as it opens")
        compose.onNodeWithTag("send_${Mixer.padChannel(0)}_0").performScrollTo()
        compose.waitForIdle()
        light("the pads' sheet at its foot")
    }

    @Test
    fun theAmbienceChosenStaysOnScreenAfterReplacing() {
        channel = Channel(inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION))))
        val many = FxPresets.ALL.maxBy { p -> p.inserts.count { it.effect != EffectType.NONE } }
        box()
        compose.onNodeWithTag("fx_category_${many.category}").performScrollTo().performClick()
        compose.waitForIdle()
        val chip = compose.onNodeWithTag("fx_preset_${many.id}")
        chip.performScrollTo()
        // The chip near the foot of the page, where a longer chain above pushes it out.
        compose.onNodeWithTag("page").performTouchInput { down(Offset(width / 2f, height * 0.3f)); moveBy(Offset(0f, height * 0.05f)); up() }
        compose.waitForIdle()
        chip.performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("fx_overwrite_ok").performClick()
        compose.waitForIdle()
        val page = compose.onNodeWithTag("page").getUnclippedBoundsInRoot()
        val at = chip.getUnclippedBoundsInRoot()
        assertTrue("the chip $at is out of the page $page", at.top >= page.top && at.bottom <= page.bottom)
    }

    private fun question(id: String): String {
        val p = FxPresets.byId(id)!!
        page { QuickFxPanel(1, channel, quick) }
        compose.onNodeWithTag("fx_category_${p.category}").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("fx_preset_$id").performScrollTo().performClick()
        compose.waitForIdle()
        return texts("fx_overwrite")
    }

    @Test
    fun theQuestionSaysEffectsEchoAndCurve() {
        channel = Channel(inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION))), sends = listOf(0.3f, 0.2f))
        PlayedCurves.ui = AutomationUi(lanes = listOf(AutomationLane(AutoTarget(AutoTarget.INSERT_PARAM, 1, 0, 0))))
        val asked = question("far_away")
        assertTrue(asked, asked.contains("les effets"))
        assertTrue(asked, asked.contains("l'écho"))
        assertTrue(asked, asked.contains("La courbe de l'effet"))
    }

    @Test
    fun theQuestionNeverSaysISetTheEffects() {
        channel = Channel(inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION))))
        val asked = question("far_away")
        assertFalse(asked, asked.contains("tu as réglé"))
        assertTrue(asked, asked.contains("les effets en place"))
    }

    @Test
    fun anAmbienceTouchedUpKeepsItsNameMarked() {
        channel = Channel().withFx(FxPresets.byId("far_away")!!)
        page { QuickFxPanel(1, channel, quick) }
        channel = channel.copy(macros = channel.macros.mapIndexed { i, v -> if (i == Macros.DIRT) 0.37f else v })
        compose.waitForIdle()
        val all = texts("quick_fx_1")
        assertTrue(all, all.contains(tr("« %s » (retouché)", tr(FxPresets.byId("far_away")!!.name))))
    }

    /** The sheet closed and opened again: nothing remembered, the name is still found. */
    @Test
    fun anAmbienceTouchedUpIsStillNamedWhenTheSheetOpensAgain() {
        val made = Channel().withFx(FxPresets.byId("far_away")!!)
        channel = made.copy(macros = made.macros.mapIndexed { i, v -> if (i == Macros.DIRT) 0.37f else v })
        page { QuickFxPanel(1, channel, quick) }
        assertTrue(texts("quick_fx_1").contains(tr("« %s » (retouché)", tr(FxPresets.byId("far_away")!!.name))))
    }

    /** An effect put by hand is no ambience touched up. */
    @Test
    fun anEffectPutByHandTakesNoAmbiencesName() {
        channel = Channel(inserts = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.DISTORTION))))
        page { QuickFxPanel(1, channel, quick) }
        assertFalse(texts("quick_fx_1").contains("retouché"))
    }

    @Test
    fun twoTouchesOnAKnobGiveTheAmbiencesValueBack() {
        val p = FxPresets.ALL.first { it.macros[Macros.SPACE] > 0.1f }
        channel = Channel().withFx(p)
        page { QuickFxPanel(1, channel, quick) }
        channel = channel.copy(macros = channel.macros.mapIndexed { i, v -> if (i == Macros.SPACE) 0.93f else v })
        compose.waitForIdle()
        compose.onNodeWithTag("macro_1_${Macros.SPACE}").performScrollTo().performTouchInput { doubleClick(Offset(width / 2f, 30f)) }
        compose.waitForIdle()
        assertEquals(p.macros[Macros.SPACE], channel.macros[Macros.SPACE], 0.001f)
    }

    @Test
    fun theFourEdgesOfTheSquareAreReadWholeInBigText() {
        page(scale = 2f) {
            Box(Modifier.width(300.dp)) { QuickFxPanel(1, channel, quick) }
        }
        val edges = compose.onAllNodes(SemanticsMatcher("an edge") { n ->
            n.config.getOrNull(SemanticsProperties.Text)?.any { t -> "↑←↓".any { t.text.startsWith("$it ") } || t.text.endsWith(" →") } == true
        }, useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals(4, edges.size)
        val cut = edges.mapNotNull { node ->
            val out = mutableListOf<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action!!(out)
            val l = out.first()
            l.layoutInput.text.text.takeIf { l.hasVisualOverflow || (0 until l.lineCount).any { k ->
                // A word is never cut in two either (« Sombr / e »).
                l.isLineEllipsized(k) || (k > 0 && !it[l.getLineStart(k) - 1].isWhitespace())
            } }
        }
        assertTrue("cut: $cut", cut.isEmpty())
    }
}
