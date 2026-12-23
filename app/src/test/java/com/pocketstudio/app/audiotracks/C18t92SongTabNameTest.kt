package com.pocketstudio.app.audiotracks

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.oneMore
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18T-92, V1-246: « En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran », on the voice page. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t92SongTabNameTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After
    fun end() {
        RuntimeEnvironment.setFontScale(1f)
        h.finish()
    }

    private fun texts(root: String): List<String> =
        compose.onAllNodes((hasTestTag(root) or hasAnyAncestor(hasTestTag(root))) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    /** The app itself, a song with no part yet: ● › the microphone › « Enregistrer sur ». */
    private fun voicePage(lang: Lang) {
        h.start(simple = true, lang = lang) { }
        compose.onNodeWithTag("tab_simple_Rythme").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("top_record").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("record_choice_mic").performClick()
        compose.waitForIdle()
        val tab = texts("tab_simple_Morceau").first { it.isNotBlank() }
        val card = texts("audio_target")
        assertTrue("the card names the tab « $tab »: $card", card.any { tab in it })
        assertFalse("no « Structure » in the Mode simple: $card", card.any { "Structure" in it || tr("Structure") in it })
        compose.onNode(hasText(tab, substring = true) and hasAnyAncestor(hasTestTag("audio_target")), useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        val cut = CutWords.under(compose, "audio_target").filter { tab in it.text }
        assertTrue("read whole: $cut", cut.isEmpty())
    }

    @Test fun theModeSimpleNamesItsOwnTab() = voicePage(Lang.FR)

    @Test fun inEnglishToo() = voicePage(Lang.EN)

    @Test
    fun wholeAt200() {
        RuntimeEnvironment.setFontScale(2f)
        voicePage(Lang.FR)
    }

    /** The latency tip under the tracks: the Mode simple has no « Plus » tab, the way there is ⋮ › Réglages › Latence. */
    private fun latencyTip(lang: Lang) {
        voicePage(lang)
        val page = texts("audio_tracks")
        val way = "${tr("Réglages")} › ${tr("Latence")}"
        assertTrue("the page says « $way »: $page", page.any { way in it })
        assertFalse("no « Plus › »: $page", page.any { "${tr("Plus")} ›" in it })
        compose.onNode(hasText(way, substring = true), useUnmergedTree = true).performScrollTo().assertIsDisplayed()
        val cut = CutWords.under(compose, "audio_tracks").filter { way in it.text }
        assertTrue("read whole: $cut", cut.isEmpty())
    }

    @Test fun theLatencyTipNamesTheWayOfTheModeSimple() = latencyTip(Lang.FR)

    @Test fun theLatencyTipInEnglishToo() = latencyTip(Lang.EN)

    @Test
    fun theLatencyTipIsWholeAt200() {
        RuntimeEnvironment.setFontScale(2f)
        latencyTip(Lang.FR)
    }

    /** The way the tip names, walked: Réglages holds a « Latence » button in the Mode simple. */
    @Test
    fun theWayOfTheTipExists() {
        h.start(simple = true) { }
        compose.onNodeWithTag(compose.oneMore()).performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("tool_Reglages").performScrollTo().performClick()
        compose.waitForIdle()
        assertTrue(tr("Latence") in texts("settings_page_Latence"))
    }

    /** What must not change: the full app has a « Structure » tab, its words stay. */
    @Test
    fun theFullAppKeepsStructure() {
        SettingsStore.forgetForTests()
        SettingsStore.update(h.app) { it.copy(simpleMode = false) }
        compose.setContent { PocketStudioTheme { AudioTracksScreen(AudioTracksUi(listOf(AudioTrack(0, "Voix"))), AudioTracksActions()) } }
        compose.waitForIdle()
        assertTrue("${texts("audio_target")}", texts("audio_target").any { "Structure" in it })
        assertTrue("${texts("audio_tracks")}", texts("audio_tracks").any { "Plus › Latence" in it })
    }
}
