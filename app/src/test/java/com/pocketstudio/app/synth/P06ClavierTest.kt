package com.pocketstudio.app.synth

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.percent
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import kotlin.math.roundToInt
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot P-06, the keyboards: S-92-4 (the floating title whole), S-16-9 (one percent at the keys and in Mix), S-10-5 (the first note). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class P06ClavierTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        if (whole) h.finish()
        RuntimeEnvironment.setFontScale(1f)
        I18n.lang = Lang.FR
    }

    private var whole = false

    private fun words(root: String): List<TextLayoutResult> {
        val all = ArrayList<TextLayoutResult>()
        fun walk(n: SemanticsNode) { n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(all); n.children.forEach(::walk) }
        walk(compose.onNodeWithTag(root, useUnmergedTree = true).fetchSemanticsNode())
        return all
    }

    /** S-92-4, « Avec l'interface agrandie, le titre du clavier flottant se lit en entier. », below and above the big letters' threshold. */
    @Test
    fun theFloatingTitleReadsWholeAtEverySizeOfTheInterface() {
        var scale by mutableStateOf(1f)
        var wide by mutableStateOf(360)
        var lang by mutableStateOf(Lang.FR)
        var chords by mutableStateOf(false)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(wide.dp).fillMaxSize()) {
                    UiScaled(scale) {
                        key(scale, wide, lang, chords) {
                            Box(Modifier.fillMaxSize().testTag("float_box")) { FloatingKeyboard(true, false, {}, 4, 2, 90.dp, SynthActions(), Harmony(), chords, { _, _ -> }, {}) }
                        }
                    }
                }
            }
        }
        val wrong = ArrayList<String>()
        for (s in listOf(1.05f, 1.1f, 1.14f, 1.15f, 1.2f, 1.3f)) for (w in listOf(320, 360)) for (l in Lang.entries) for (c in listOf(false, true)) {
            I18n.lang = l
            scale = s
            wide = w
            lang = l
            chords = c
            repeat(6) { org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idleFor(java.time.Duration.ofMillis(60)); compose.waitForIdle() }
            val title = if (c) tr("  Pads d'accords") else tr("  Clavier")
            val r = words("float_box").firstOrNull { it.layoutInput.text.text == title }
            if (r == null) wrong += "$l × $s, $w dp: « $title » is not there"
            else if (r.lineCount > 1 || r.getLineRight(0) - r.getLineLeft(0) > r.size.width + 1f) wrong += "$l × $s, $w dp: « $title » takes ${r.lineCount} lines"
        }
        assertTrue("${wrong.size}:\n${wrong.take(30).joinToString("\n")}", wrong.isEmpty())
    }

    /** S-16-9, « Je lis le même pourcentage au clavier et au Mix. »: the arpeggio's length written as the Mix writes its own percents. */
    @Test
    fun thePercentAtTheKeysIsTheMixOne() {
        var value by mutableStateOf(0.5f)
        compose.setContent {
            PocketStudioTheme {
                Column {
                    Box(Modifier.testTag("keys")) { PlayPanel(com.pocketstudio.app.rhythm.PlayUi(arp = com.pocketstudio.app.rhythm.ArpUi(on = true, gate = value)), PlayActions()) }
                    Column(Modifier.testTag("mix")) { com.pocketstudio.app.mixer.SendSliders(1, listOf(value), com.pocketstudio.app.mixer.MixerActions()) }
                }
            }
        }
        fun percents(root: String) = words(root).map { it.layoutInput.text.text }.filter { '%' in it && it.any(Char::isDigit) }
        for (v in listOf(0.57f, 0.29f, 0.07f, 0.296f, 0.996f, 0.5f)) {
            value = v
            compose.waitForIdle()
            assertEquals("at $v", listOf(percent((v * 100).roundToInt())), percents("mix"))
            assertEquals("at $v", percents("mix"), percents("keys"))
        }
    }

    private val keyTag = SemanticsMatcher("a key") { n -> n.config.getOrNull(SemanticsProperties.TestTag)?.matches(Regex("key_\\d+")) == true }

    /** S-10-5, « Texte à 130 %, première note : la touche du milieu se voit en entier au-dessus des onglets. » */
    @Test
    fun afterTheFirstNoteInBigTextTheMiddleKeyIsWholeAboveTheTabs() {
        whole = true
        RuntimeEnvironment.setFontScale(1.3f)
        h.start(simple = true, scale = 1f)
        compose.onNodeWithTag("tab_simple_Clavier").performClick()
        compose.waitForIdle()
        h.vm.playingForTest = true
        h.vm.recordPositionForTest = 1.0
        h.vm.playedClockForTest = 1.0
        val keys = compose.onAllNodes(keyTag, useUnmergedTree = true).fetchSemanticsNodes().sortedBy { it.boundsInRoot.center.x }
        val middle = keys[keys.size / 2].config[SemanticsProperties.TestTag]
        fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        val before = bounds(middle)
        compose.onNodeWithTag(middle, useUnmergedTree = true).performTouchInput { down(Offset(centerX, 40f)) }
        h.vm.recordPositionForTest = 2.0
        h.vm.playedClockForTest = 2.0
        compose.onNodeWithTag(middle, useUnmergedTree = true).performTouchInput { up() }
        h.vm.recordPositionForTest = 2.5
        h.vm.playedClockForTest = 2.5
        compose.waitForIdle()
        assertTrue("something to keep", h.vm.canKeepPlayed.value)
        val after = bounds(middle)
        assertEquals("$middle stays under the finger", before, after)
        val top = minOf(bounds("tab_simple_Clavier").top, bounds("thumb_bar").top)
        assertTrue("$middle ends at ${after.bottom}, the bars start at $top", after.bottom <= top && after.top.value > 0f)
    }
}
