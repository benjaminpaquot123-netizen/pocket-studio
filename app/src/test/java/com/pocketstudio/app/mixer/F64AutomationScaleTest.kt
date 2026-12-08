package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Channel
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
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
 * F64, CMA-48 (« 18 0 ki / h » read on a curve's scale, Mix, mode pro): on an automation curve every word of the
 * scale is whole (« 18,0 kHz », « 40 Hz », « Temps » / « mesure »), in every language, at the phone's font
 * 130 % and 200 % and Réglages › Taille 130 %. Extends F128 (Tour9AutomationFinishTest, French at 130 % only).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F64AutomationScaleTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val channels = List(16) { if (it == 2) Channel().copy(inserts = listOf(Insert.of(EffectType.FILTER))) else Channel() }
    private val cutoff = AutoTarget(AutoTarget.INSERT_PARAM, 2, 0, 0)

    private fun texts(tag: String): List<String> =
        compose.onAllNodes((hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag))) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().map { n -> n.config[SemanticsProperties.Text].joinToString(" ") { it.text } }.filter { it.isNotBlank() }

    private fun cuts(uiScale: Float, fontScale: Float): List<String> {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(Lang.FR)
        // A song lane (« mesure ») and a loop lane of one bar (« temps »), both on the filter's cutoff.
        val ui = AutomationUi(listOf(AutomationLane(cutoff), AutomationLane(cutoff, mode = AutomationLane.SONG)), steps = 16, stepsPerBar = 16)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    PocketStudioTheme {
                        UiScaled(uiScale) {
                            Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) { AutomationCard(ui, channels, emptyList(), AutomationActions()) }
                        }
                    }
                }
            }
        }
        val problems = mutableListOf<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            val scale = "auto_scale_${cutoff.pack()}"
            val shown = texts(scale)
            if (shown.none { it.endsWith("Hz") }) problems += "$l: no Hz on the scale: $shown"
            for (i in 0..1) if (texts("auto_time_unit_$i").isEmpty()) problems += "$l: no time unit under lane $i"
            for (tag in listOf(scale, "auto_time_unit_0", "auto_time_unit_1")) {
                val cut = CutWords.under(compose, tag)
                if (cut.isNotEmpty()) problems += "$l $tag: $cut"
            }
        }
        return problems
    }

    @Test
    fun theScaleIsWholeWithThePhonesFontAt130() {
        val p = cuts(1f, 1.3f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    fun theScaleIsWholeWithThePhonesFontAt200() {
        val p = cuts(1f, 2f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }

    @Test
    fun theScaleIsWholeAtTaille130() {
        val p = cuts(1.3f, 1f)
        assertTrue(p.joinToString("\n"), p.isEmpty())
    }
}
