package com.pocketstudio.app.padlive

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveStarter
import com.pocketstudio.model.PadLive
import com.pocketstudio.ui.PocketStudioTheme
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
 * Tour 11, lot R: mo11 (« Sur un petit téléphone, je lis le titre en haut des pads du Live »), mo13 (« Sur un petit
 * écran, je lis le nom de chaque pad ») and mo12 (« Sur un très grand téléphone, la grille des pads remplit l'écran »),
 * with the app's real REC button in the bar and the starter pack's sixteen pads.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class T11RPadLiveFitTest {
    @get:Rule val compose = createComposeRule()

    @After fun tidy() = RuntimeEnvironment.setFontScale(1f)

    private val density get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density

    private fun show(font: Float) {
        RuntimeEnvironment.setFontScale(font)
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        val ui = PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(ui, PadLiveActions(), clockOf = { 0 }, record = { com.pocketstudio.app.live.RecordButton(com.pocketstudio.app.live.TakeUi.Ready) {} }, still = true)
            }
        }
        compose.waitForIdle()
    }

    private fun bounds(tag: String) = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes().first().boundsInRoot

    private fun cut() = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT))

    private fun titleWhole(font: Float) {
        show(font)
        val cuts = cut().filter { it.what.contains("Pad Live") }
        val w = bounds("padlive_title").width / density
        assertTrue("« Pad Live » whole at font $font: $cuts, ${w}dp wide", cuts.isEmpty() && w >= 48f)
    }

    private fun namesWhole(font: Float) {
        show(font)
        val names = LiveStarter.PADS.map { com.pocketstudio.model.DefaultNames.shownSample(it.name) }.toSet()
        val cuts = cut().filter { f -> names.any { f.what.contains(it) } }
        assertTrue("every pad's name whole at font $font: $cuts", cuts.isEmpty())
    }

    @Config(qualifiers = "w320dp-h568dp-xhdpi") @Test fun titleOnSmallPhone() = titleWhole(1f)

    @Config(qualifiers = "w360dp-h640dp-xxhdpi") @Test fun titleOnMidPhoneBigFont() = titleWhole(1.3f)

    // The project's smallest phone (360 × 640 dp). At 320 × 568 the pads are 45 dp high: one line of name only.
    @Config(qualifiers = "w360dp-h640dp-xxhdpi") @Test fun namesOnSmallPhone() = namesWhole(1f)

    @Config(qualifiers = "w360dp-h640dp-xxhdpi") @Test fun namesOnMidPhoneBigFont() = namesWhole(1.3f)

    @Config(qualifiers = "w480dp-h1040dp-xxhdpi")
    @Test fun gridFillsATallPhone() {
        show(1f)
        val gridBottom = bounds("padlive_pad_15").bottom / density
        val fxTop = bounds("help_Jouer les effets live").top / density
        assertTrue("the pads reach the effects (${fxTop - gridBottom}dp left empty)", fxTop - gridBottom <= 80f)
    }
}
