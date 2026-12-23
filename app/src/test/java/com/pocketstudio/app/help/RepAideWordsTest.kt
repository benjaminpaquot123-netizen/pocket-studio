package com.pocketstudio.app.help

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.learn.LearnLayer
import com.pocketstudio.app.mixer.OutputWords
import com.pocketstudio.app.mixer.SimpleMixActions
import com.pocketstudio.app.mixer.SimpleMixScreen
import com.pocketstudio.app.mixer.SimpleMixUi
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.HelpDot
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot REP-AIDE: the words of the helps and of three buttons. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class RepAideWordsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private fun simple(on: Boolean) = SettingsStore.update(ApplicationProvider.getApplicationContext<Context>()) { it.copy(simpleMode = on) }

    @After
    fun back() {
        simple(false)
        I18n.lang = Lang.FR
    }

    private fun shown(): String = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { root ->
        val all = ArrayList<String>()
        fun walk(n: SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { all += it.text }
            n.children.forEach(::walk)
        }
        walk(root)
        all
    }.joinToString("\n")

    /** REV-L1193. Acceptance: the simple Mix's button says what it brings back, and its help names it as it is written. */
    @Test
    fun theSimpleMixSaysPutEverythingBackToNormal() {
        simple(true)
        compose.setContent {
            PocketStudioTheme {
                SimpleMixScreen(SimpleMixUi("Mon tube", emptyList(), emptyMap(), 0f, false, null, null),
                    { FloatArray(NativeEngine.METERS) }, { FloatArray(NativeEngine.LOUDNESS) { NativeEngine.LOUDNESS_NONE } }, SimpleMixActions(), words = { OutputWords.LOUD })
            }
        }
        compose.waitForIdle()
        assertTrue(shown(), "Tout remettre à normal" in shown())
        assertTrue(ScreenHelp.SIMPLE_MIX.text, "« Tout remettre à normal »" in ScreenHelp.SIMPLE_MIX.text)
    }

    /** T17-113. Acceptance: the glossary explains « Coupure », the word on the Acid's and the automation's sliders. */
    @Test
    fun theGlossaryExplainsTheCutoff() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            assertTrue("$lang: « ${tr("Coupure")} » in ${Glossary.ALL.map { it.term }}", Glossary.ALL.any { it.term == tr("Coupure") && it.text.length > 40 / (if (lang == Lang.FR) 1 else 3) })
        }
    }

    /** T17-127. Acceptance: the help names the cut button as each screen writes it: Remix's, and the library's with the song's name. */
    @Test
    fun theRemixHelpNamesTheButtonsAsWritten() {
        for (lang in Lang.entries) {
            I18n.lang = lang
            val text = Glossary.REMIX.text
            assertTrue("$lang, on Remix: $text", tr("Découper ce que je veux") in text)
            assertTrue("$lang, in the library: $text", tr("Découper « %s »", "…") in text)
            assertTrue("$lang, where in the library: $text", tr("Tes chansons séparées") in text)
            assertFalse("$lang: $text", "%" in text)
        }
    }

    /** T17-127, CI 1235. Acceptance: that bubble is at most 320 characters long, as GlossaryTest asks, in every language. */
    @Test
    fun theRemixHelpFitsItsBubbleInEveryLanguage() {
        val tooLong = Lang.entries.mapNotNull { lang ->
            I18n.lang = lang
            Glossary.REMIX.text.takeIf { it.length > 320 }?.let { "$lang ${it.length}: $it" }
        }
        assertTrue(tooLong.joinToString("\n"), tooLong.isEmpty())
    }

    /** L-C11. Acceptance: the mode changed, the « Brique » help already on screen follows it. */
    @Test
    fun theBrickHelpOnScreenFollowsTheMode() {
        simple(false)
        compose.setContent { PocketStudioTheme { LearnLayer { HelpDot(Glossary.BRICK) } } }
        compose.onNodeWithTag("help_Brique").performClick()
        compose.waitForIdle()
        assertTrue(shown(), "Structure › Parties" in shown())
        simple(true)
        compose.waitForIdle()
        assertFalse("Mode simple: ${shown()}", "Structure" in shown())
        assertTrue("Mode simple: ${shown()}", "Dans Mon morceau" in shown())
        simple(false)
        compose.waitForIdle()
        assertTrue("Mode Pro again: ${shown()}", "Structure › Parties" in shown())
    }
}
