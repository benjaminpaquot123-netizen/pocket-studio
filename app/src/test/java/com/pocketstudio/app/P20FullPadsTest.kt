package com.pocketstudio.app

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.text.TextLayoutResult
import com.pocketstudio.app.session.LivePadsActions
import com.pocketstudio.app.session.LivePadsCard
import com.pocketstudio.app.session.LivePadsFullScreen
import com.pocketstudio.app.session.LivePadsUi
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.longClick
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * P-20, the live pads on the whole screen and their card.
 * V1-140: « En plein écran, je garde le doigt sur un pad : ses réglages s'ouvrent sans jouer le son. »;
 * V2-335: « Je lis pourquoi je ne peux pas réduire : la dernière rangée n'est pas vide. »;
 * V2-274: « Je lis « Tout couper » en entier en japonais »; V2-270: « Je lis la durée entière de la boucle sur chaque pad. »
 */
@RunWith(RobolectricTestRunner::class)
@org.robolectric.annotation.GraphicsMode(org.robolectric.annotation.GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P20FullPadsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    @org.junit.After
    fun end() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val calls = ArrayList<String>()
    private var pads by mutableStateOf(LivePads(8))
    private var states by mutableStateOf(List(LivePads.ALL) { 0 })
    private var cut: ((Int) -> Unit)? = null
    private var playing by mutableStateOf(true)

    private fun full(card: Boolean = false) {
        compose.setContent {
            androidx.compose.runtime.key(shownLang) {
                PocketStudioTheme {
                    val ui = LivePadsUi(pads, states, editing = null)
                    val actions = LivePadsActions(tap = { calls += "tap $it" }, stopAll = { calls += "stop all" }, edit = { calls += "edit $it" }, setSize = { calls += "size $it" }, cut = cut)
                    if (card) LivePadsCard(ui, actions)
                    else LivePadsFullScreen(ui, actions, close = {}, tempoBpm = 120.0, beatsPerBar = 4, playing = playing, clockOf = { 45 }, effects = { m -> Box(m) })
                }
            }
        }
        compose.waitForIdle()
    }

    private fun nodes(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes()
    private fun texts(n: SemanticsNode): List<SemanticsNode> =
        (if (n.config.getOrNull(SemanticsProperties.Text) != null) listOf(n) else emptyList()) + n.children.flatMap { texts(it) }
    /** [I18n.lang] is no Compose state: [shownLang] draws everything again in the new language. */
    private var shownLang by mutableStateOf(Lang.FR)

    private fun speak(l: Lang) = compose.runOnUiThread { I18n.lang = l; shownLang = l }

    private fun said(n: SemanticsNode) = n.config[SemanticsProperties.Text].joinToString("") { it.text }

    private fun cut(n: SemanticsNode): Boolean {
        val results = ArrayList<TextLayoutResult>()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
        val r = results.first()
        if (n.boundsInRoot.width < n.size.width - 1 || n.boundsInRoot.height < n.size.height - 1) return true
        if (r.lineCount > 1) return !com.pocketstudio.ui.WholeWordsAutoSize.fits(r, r.layoutInput.text.text)
        return r.multiParagraph.maxIntrinsicWidth > r.size.width + 0.5f || r.didOverflowHeight || r.isLineEllipsized(0)
    }

    // --- V2-335 -------------------------------------------------------------------------------------------------------

    private val why = "La dernière rangée n'est pas vide : vide ses pads pour en montrer moins."

    @Test
    fun theLastRowInUseSaysWhyThereCannotBeFewerPads() {
        pads = LivePads(8).with(7, LiveClip("h.wav", "Impact", 1, oneShot = true))
        full()
        compose.onNodeWithTag("live_pads_less").performClick()
        compose.waitForIdle()
        assertEquals("the reason", listOf(why), nodes("live_pads_why").flatMap { texts(it) }.map { said(it) })
        assertEquals("nothing changed", emptyList<String>(), calls)
        assertEquals("cut", emptyList<String>(), nodes("live_pads_why").flatMap { texts(it) }.filter { cut(it) }.map { said(it) })
    }

    @Test
    fun theReasonIsWholeInEveryLanguageAndLargeLetters() {
        RuntimeEnvironment.setFontScale(1.3f)
        pads = LivePads(8).with(7, LiveClip("h.wav", "Impact", 1, oneShot = true))
        full()
        val wrong = ArrayList<String>()
        for (l in Lang.entries) {
            speak(l)
            compose.waitForIdle()
            compose.onNodeWithTag("live_pads_less").performClick()
            compose.waitForIdle()
            val t = nodes("live_pads_why").flatMap { texts(it) }
            if (t.isEmpty()) wrong += "${l.code}: nothing"
            t.filter { cut(it) }.forEach { wrong += "${l.code}: cut ${said(it)}" }
            if (l != Lang.FR && t.any { said(it) == why }) wrong += "${l.code}: French"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test
    fun theCardSaysItToo() {
        pads = LivePads(8).with(7, LiveClip("h.wav", "Impact", 1, oneShot = true))
        full(card = true)
        assertEquals("the reason", listOf(why), nodes("live_pads_why").flatMap { texts(it) }.map { said(it) })
    }

    /** The card's sizes are all there at once: one greyed further down has its reason too, the last row empty or not. */
    @Test
    fun theCardSaysWhyASmallerSizeIsGreyed() {
        RuntimeEnvironment.setFontScale(1.3f)
        pads = LivePads(16).with(9, LiveClip("h.wav", "Impact", 1, oneShot = true))
        full(card = true)
        val wrong = ArrayList<String>()
        for (l in Lang.entries) {
            speak(l)
            compose.waitForIdle()
            val t = nodes("live_pads_why").flatMap { texts(it) }
            if (l == Lang.FR) assertEquals(listOf("Pas moins de 12 pads : le pad A10 a un son."), t.map { said(it) })
            if (t.size != 1) wrong += "${l.code}: ${t.size} reasons"
            t.filter { cut(it) }.forEach { wrong += "${l.code}: cut ${said(it)}" }
            if (l != Lang.FR && t.any { "moins" in said(it) }) wrong += "${l.code}: French"
            if (t.any { "A10" !in said(it) || "12" !in said(it) }) wrong += "${l.code}: ${t.map { x -> said(x) }}"
        }
        assertEquals(emptyList<String>(), wrong)
    }

    /** Witness: a last row that is empty goes, and the smallest size has nothing to explain. */
    @Test
    fun anEmptyLastRowGoesWithoutAWord() {
        pads = LivePads(8).with(0, LiveClip("a.wav", "Batterie", 8))
        full()
        compose.onNodeWithTag("live_pads_less").performClick()
        assertEquals(listOf("size 6"), calls)
        assertEquals(0, nodes("live_pads_why").size)
    }

    // --- V1-140 -------------------------------------------------------------------------------------------------------

    /** The music running, a hit waits for the grid: held before it sounds, it is taken back when its settings open. */
    @Test
    fun aHitStillWaitingIsTakenBackWhenItsSettingsOpen() {
        pads = LivePads(8).with(2, LiveClip("c.wav", "Impact", 4, oneShot = true))
        full()
        compose.onNodeWithTag("live_full_pad_2").performTouchInput { down(center) }
        states = states.toMutableList().also { it[2] = 1 }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("live_full_pad_2").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("its settings", 1, nodes("live_pad_chooser").size)
        assertEquals("struck, then taken back before it sounds", listOf("tap 2", "tap 2"), calls)
    }

    /** A page that can silence one pad ([LivePadsActions.cut]): the hit is cut, sounding or not, never struck again. */
    @Test
    fun aHitHeldForItsSettingsIsSilencedWhenThePageCan() {
        cut = { calls += "cut $it" }
        pads = LivePads(8).with(2, LiveClip("c.wav", "Impact", 4, oneShot = true))
        full()
        compose.onNodeWithTag("live_full_pad_2").performTouchInput { down(center) }
        states = states.toMutableList().also { it[2] = 2 }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("live_full_pad_2").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("its settings", 1, nodes("live_pad_chooser").size)
        assertEquals(listOf("tap 2", "cut 2"), calls)
    }

    /** Witness: already sounding, a second touch would strike it again. */
    @Test
    fun aHitAlreadySoundingIsNotStruckAgain() {
        pads = LivePads(8).with(2, LiveClip("c.wav", "Impact", 4, oneShot = true))
        full()
        compose.onNodeWithTag("live_full_pad_2").performTouchInput { down(center) }
        states = states.toMutableList().also { it[2] = 2 }
        compose.mainClock.advanceTimeBy(1_000)
        compose.onNodeWithTag("live_full_pad_2").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(listOf("tap 2"), calls)
    }

    @Test
    fun aLoopHeldPlaysNothing() {
        pads = LivePads(8).with(0, LiveClip("a.wav", "Batterie", 8))
        full()
        compose.onNodeWithTag("live_full_pad_0").performTouchInput { longClick() }
        assertEquals(emptyList<String>(), calls)
    }

    // --- V2-274 -------------------------------------------------------------------------------------------------------

    private fun stopIsWhole() {
        val wrong = ArrayList<String>()
        full()
        for (l in Lang.entries) {
            speak(l)
            compose.waitForIdle()
            val t = nodes("live_pads_full_stop").flatMap { texts(it) }
            if (t.isEmpty()) wrong += "${l.code}: no word"
            t.filter { cut(it) }.forEach { wrong += "${l.code}: ${said(it)}" }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun cutEverythingIsWhole() = stopIsWhole()
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun cutEverythingIsWholeInLargeLetters() { RuntimeEnvironment.setFontScale(1.3f); stopIsWhole() }

    // --- V2-270 -------------------------------------------------------------------------------------------------------

    private fun lengthsAreWhole() {
        pads = (0 until 16).fold(LivePads(16)) { p, i -> p.with(i, LiveClip("$i.wav", "Batterie numéro $i", listOf(1, 3, 4, 6, 8, 16, 32, 64)[i % 8], oneShot = false)) }
        full()
        val wrong = ArrayList<String>()
        for (l in listOf(Lang.FR, Lang.DE, Lang.JA, Lang.NL)) {
            speak(l)
            compose.waitForIdle()
            for (i in 0 until 16) {
                val t = nodes("live_full_pad_$i").flatMap { texts(it) }.filter { n -> said(n).any { it.isDigit() } && "numéro" !in said(n) }
                if (t.isEmpty()) wrong += "${l.code} pad $i: no length"
                t.filter { cut(it) }.forEach { wrong += "${l.code} pad $i: ${said(it)}" }
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun everyLengthIsWhole() = lengthsAreWhole()
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun everyLengthIsWholeInLargeLetters() { RuntimeEnvironment.setFontScale(1.3f); lengthsAreWhole() }

    /** With the length whole, the name keeps a line of its own, whole in height: it was sliced in two over « 2 mesures ». */
    private fun namesAreNotSliced() {
        pads = (0 until 16).fold(LivePads(16)) { p, i -> p.with(i, LiveClip("$i.wav", "Batterie numéro $i", 8, oneShot = false)) }
        full()
        val wrong = (0 until 16).flatMap { nodes("live_full_pad_$it") }.flatMap { texts(it) }.filter { "numéro" in said(it) }.mapNotNull { n ->
            val results = ArrayList<TextLayoutResult>()
            n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            val line = results.first().getLineBottom(0)
            "${said(n)}: a line of $line px in ${n.boundsInRoot.height}".takeIf { n.boundsInRoot.height < line - 1 }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun noNameIsSliced() = namesAreNotSliced()
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun noNameIsSlicedInLargeLetters() { RuntimeEnvironment.setFontScale(1.3f); namesAreNotSliced() }

    /** The sheet of a pad with a sound: « Régler », « Garder » and « Vider » keep their words (two were an icon alone). */
    private fun chooserWordsAreWhole() {
        pads = LivePads(8).with(2, LiveClip("i.wav", "Impact", 4, oneShot = true))
        full()
        val wrong = ArrayList<String>()
        for (l in Lang.entries) {
            speak(l)
            compose.waitForIdle()
            compose.onNodeWithTag("live_full_pad_2").performTouchInput { longClick() }
            compose.waitForIdle()
            for (tag in listOf("live_chooser_settings", "live_chooser_keep", "live_chooser_clear")) {
                val t = nodes(tag).flatMap { texts(it) }
                if (t.isEmpty()) wrong += "${l.code} $tag: no word"
                t.filter { cut(it) || said(it).isBlank() }.forEach { wrong += "${l.code} $tag: ${said(it)}" }
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun theChoosersButtonsKeepTheirWords() = chooserWordsAreWhole()
    @Test @Config(qualifiers = "w360dp-h640dp-xxhdpi") fun theChoosersButtonsKeepTheirWordsInLargeLetters() { RuntimeEnvironment.setFontScale(1.3f); chooserWordsAreWhole() }
}
