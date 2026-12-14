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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 11, lot RESTES2, mo11: « Sur un petit téléphone (360 dp), je lis le titre et "Défi" en haut des pads du Live. »
 * The word « Défi » was dropped below 420 dp (the star alone). The title's half of mo11 (« P… » at 320 dp) is lot T11-R's
 * (PadLiveScreen's bar on two lines); here, the « Défi » row only.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Tour11R2PadLiveDefiTest {
    @get:Rule val compose = createComposeRule()

    private val density get() = ApplicationProvider.getApplicationContext<android.content.Context>().resources.displayMetrics.density

    private fun show() {
        val pads = PadLive.placed(LivePads(), 0, LiveStarter.PADS.map { p -> LiveClip("x.wav", p.name, if (p.oneShot) 1 else p.beats, p.oneShot, p.gain) })
        val ui = PadLiveUi(pads, List(LivePads.ALL) { 0 }, page = 0, pack = "fete", playing = false, tempoBpm = 124.0, beatsPerBar = 4)
        compose.setContent {
            PocketStudioTheme {
                PadLiveScreen(ui, PadLiveActions(), clockOf = { 0 }, record = { com.pocketstudio.app.live.RecordButton(com.pocketstudio.app.live.TakeUi.Ready) {} }, still = true)
            }
        }
        compose.waitForIdle()
    }

    private fun texts(s: String) = compose.onAllNodes(
        SemanticsMatcher("text $s") { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { it.text.trim() == s } == true }, useUnmergedTree = true,
    ).fetchSemanticsNodes()

    private fun bounds(tag: String) = compose.onAllNodes(
        SemanticsMatcher("tag $tag") { it.config.getOrNull(SemanticsProperties.TestTag) == tag }, useUnmergedTree = true,
    ).fetchSemanticsNodes().first().boundsInRoot

    private fun check(word: String = "Défi") {
        show()
        val defi = texts(word)
        assertTrue("« $word » is written on the challenge button", defi.isNotEmpty())
        val inButton = bounds("padlive_challenge_open")
        assertTrue("« $word » sits in its button", defi.any { inButton.contains(it.boundsInRoot.center) })
        val cuts = LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filter { it.what.contains(word) }
        assertTrue("« $word » whole: $cuts", cuts.isEmpty())
    }

    /** CI 46778952615: on the lying phone (side column of about 250 dp), Dutch « Uitdaging » lost its line. */
    private fun checkIn(lang: com.pocketstudio.model.i18n.Lang, word: String) {
        val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
        com.pocketstudio.app.settings.SettingsStore.update(ctx) { it.copy(language = lang, englishNotes = lang != com.pocketstudio.model.i18n.Lang.FR) }
        try { check(word) } finally {
            com.pocketstudio.app.settings.SettingsStore.update(ctx) { it.copy(language = com.pocketstudio.model.i18n.Lang.FR, englishNotes = false) }
        }
    }

    @Config(qualifiers = "w360dp-h640dp-xxhdpi") @Test fun defiOn360() = check()

    @Config(qualifiers = "w320dp-h568dp-xhdpi") @Test fun defiOn320() = check()

    @Config(qualifiers = "w411dp-h891dp-xxhdpi") @Test fun defiOn411() = check()

    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi") @Test fun uitdagingOnLyingPhone() = checkIn(com.pocketstudio.model.i18n.Lang.NL, "Uitdaging")

    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi") @Test fun defiOnLyingPhone() = check()
}
