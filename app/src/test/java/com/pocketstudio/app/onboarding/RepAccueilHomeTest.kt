package com.pocketstudio.app.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.click
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot REP-ACCUEIL: the home and the welcome, on a 360 dp phone at a large font (130 %). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi", fontScale = 1.3f)
class RepAccueilHomeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private var lang by mutableStateOf(Lang.FR)

    private fun home(ui: LaunchUi = LaunchUi(name = "Ma chanson"), actions: LaunchActions = LaunchActions(voice = {}, learn = {})) {
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang) { PocketStudioTheme { LaunchScreen(ui, actions) } }
        }
        compose.waitForIdle()
    }

    private fun cut(text: String): Boolean {
        val layouts = mutableListOf<TextLayoutResult>()
        compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action?.invoke(layouts)
        val layout = layouts.single()
        return layout.didOverflowHeight || (0 until layout.lineCount).any { layout.isLineEllipsized(it) }
    }

    /** SEA-73, T12-85: the lines of the Remix, Pad Live and Défis cards read whole, in every language. */
    @Test
    fun theThreeBigCardsLinesReadWholeInEveryLanguage() {
        home()
        val lines = listOf(
            "Séparation des pistes : batterie, basse, voix et le reste.",
            "Des pads prêts à jouer, tes sons, des effets live. Ça sonne tout de suite.",
            "Écoute un rythme, refais-le sur les pads : gagne des étoiles.",
        )
        val cut = ArrayList<String>()
        for (l in Lang.entries) {
            lang = l
            compose.waitForIdle()
            lines.filter { cut(tr(it)) }.forEach { cut += "${l.code}: ${tr(it)}" }
        }
        assertTrue("cut lines:\n" + cut.joinToString("\n"), cut.isEmpty())
    }

    /** T12-85: in Turkish at 130 %, Pad Live and Défis scrolled to are whole over the chip, and a touch opens them. */
    @Test
    fun padLiveAndChallengesScrolledToAreTouched() {
        var opened = ""
        lang = Lang.TR
        home(actions = LaunchActions(padLive = { opened += "P" }, challenges = { opened += "D" }, voice = {}, learn = {}))
        val list = compose.onNodeWithTag("launch").fetchSemanticsNode().boundsInRoot
        for (tag in listOf("launch_padlive", "launch_challenges")) {
            val card = compose.onNodeWithTag(tag).performScrollTo().fetchSemanticsNode()
            assertTrue("$tag is cut: ${card.boundsInRoot} in $list", card.boundsInRoot.height >= card.size.height - 1f)
            compose.onNodeWithTag(tag).performClick()
        }
        assertEquals("PD", opened)
    }

    /** T17-37: on the welcome, wherever the list stands, a touch on the part of the Pad Live card in view opens it. */
    @Test
    fun theVisibleBottomOfThePadLiveCardOpensIt() {
        var opened = 0
        compose.setContent { PocketStudioTheme { WelcomeScreen(WelcomeActions(padLive = { opened++ })) } }
        compose.waitForIdle()
        val top = compose.onNodeWithTag("welcome").fetchSemanticsNode().boundsInRoot.top
        var tried = 0
        repeat(80) {
            val list = compose.onNodeWithTag("welcome").fetchSemanticsNode().boundsInRoot
            val node = compose.onNodeWithTag("launch_padlive").fetchSemanticsNode()
            val card = node.boundsInRoot
            if (card.height >= 12f && card.height < node.size.height - 1f && card.top > top + 1f) {
                // The last pixels in view, under the fade.
                for (up in listOf(3f, 8f)) {
                    val before = opened
                    compose.onRoot().performTouchInput { click(Offset(card.center.x, minOf(card.bottom, list.bottom) - up)) }
                    compose.waitForIdle()
                    assertEquals("no touch $up px over the bottom ($card in $list)", before + 1, opened)
                    tried++
                }
            }
            compose.onNodeWithTag("welcome").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 15f) }
            compose.waitForIdle()
        }
        assertTrue("the card was never cut by the bottom", tried > 0)
    }

    /** T17-23: back from the Remix (or any page « Retour » leaves for the home), the home is where it was left. */
    @Test
    fun theHomeComesBackAtTheHeightItWasLeft() {
        val gate = LaunchGate(open = true)
        compose.setContent { PocketStudioTheme { if (gate.open) LaunchScreen(LaunchUi(name = "Ma chanson"), LaunchActions(voice = {}, learn = {})) } }
        compose.waitForIdle()
        fun height() = compose.onNodeWithTag("launch").fetchSemanticsNode().config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)!!.value()
        compose.onNodeWithTag("launch").performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 300f) }
        compose.waitForIdle()
        val left = height()
        assertTrue("the home did not scroll", left > 100f)
        compose.runOnIdle { gate.choose(comeBack = true) }
        compose.waitForIdle()
        compose.runOnIdle { assertTrue(gate.returned()) }
        compose.waitForIdle()
        assertEquals(left, height(), 1f)
        // « Accueil » from a song, or a card that does not come back: from the top, as before.
        compose.runOnIdle { gate.choose() }
        compose.waitForIdle()
        compose.runOnIdle { gate.ask() }
        compose.waitForIdle()
        assertEquals(0f, height(), 1f)
    }

    /** T17-153: « Techno 2 » then « Techno · 3:05 »: the style is not written twice. */
    @Test
    fun continueDoesNotSayTheStyleTwice() {
        var ui by mutableStateOf(LaunchUi(name = "Techno 2", style = "Techno", length = "3:05"))
        compose.setContent { PocketStudioTheme { LaunchScreen(ui, LaunchActions()) } }
        fun details() = compose.onNodeWithTag("launch_details", useUnmergedTree = true).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString("") { it.text }
        assertEquals("3:05", details())
        ui = LaunchUi(name = "Ma nuit", style = "Techno", length = "3:05")
        compose.waitForIdle()
        assertEquals("Techno · 3:05", details())
        // Only a whole word counts.
        ui = LaunchUi(name = "Technologie", style = "Techno", length = "3:05")
        compose.waitForIdle()
        assertEquals("Techno · 3:05", details())
    }

    private fun welcomeTexts(): List<String> =
        compose.onAllNodes(hasAnyAncestor(hasTestTag("welcome")) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
            .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { it.text } }

    /** DIALOG-106: no « dans ta poche » nor « chanson du téléphone » on the first screen. */
    @Test
    fun theWelcomeSpeaksPlainly() {
        compose.setContent { PocketStudioTheme { WelcomeScreen(WelcomeActions()) } }
        val texts = welcomeTexts()
        assertTrue(texts.isNotEmpty())
        assertFalse(texts.toString(), texts.any { "poche" in it || "chanson du téléphone" in it })
        compose.onNodeWithText("Crée ta musique sur ton téléphone ou ta tablette.").assertExists()
        compose.onNodeWithText("Choisis une chanson de l'appareil : l'appli la sépare en batterie, basse, voix et le reste.", useUnmergedTree = true).assertExists()
    }

    /** SEA-84: the welcome has no « ⋮ » nor « Plus »: its last line says that the help is in the app. */
    @Test
    fun theHelpLineSaysWhereTheHelpIs() {
        var simple by mutableStateOf(true)
        compose.setContent {
            I18n.lang = lang
            androidx.compose.runtime.key(lang, simple) { PocketStudioTheme { WelcomeScreen(WelcomeActions(), simple = simple) } }
        }
        for (s in listOf(true, false)) {
            simple = s
            lang = Lang.FR
            compose.waitForIdle()
            val line = welcomeTexts().single { "› Aide" in it }
            assertTrue(line, line.startsWith("Dans l'appli"))
        }
    }
}
