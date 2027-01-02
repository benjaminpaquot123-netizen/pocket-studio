package com.pocketstudio.app.padlive

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.DpRect
import com.pocketstudio.app.audit.LayoutScan
import com.pocketstudio.app.live.RecordButton
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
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

/**
 * Lot C18T-50, what Pad Live's screen keeps in view: « Tout couper » and « Enregistrer » with « Plus » open (V1-094), the
 * pads' size and place when a word shows (V1-075), REC in « Gros pads » (V1-062), the pads' names and modes in whole
 * words (V1-124), « 4 mesures » (V1-190).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = SHORT)
class C18t50PadLiveScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private var take by mutableStateOf(false)
    private var message by mutableStateOf<String?>(null)
    private var recording by mutableStateOf<TakeUi>(TakeUi.Ready)

    /** The language on screen: read by the content, so that changing it draws the screen again ([I18n.lang] alone does not). */
    private var spoken by mutableStateOf(Lang.FR)

    @After
    fun back() { I18n.lang = Lang.FR }

    private fun show(names: List<String> = List(16) { "Son ${it + 1}" }, party: Boolean = false, challenge: ChallengeUi = ChallengeUi.Off, record: () -> Unit = {}) {
        val pads = PadLive.placed(LivePads(), 0, names.mapIndexed { i, n -> LiveClip("s.wav", n, 4, oneShot = i >= 8) })
        compose.setContent {
            key(spoken) { PocketStudioTheme {
                PadLiveScreen(
                    PadLiveUi(
                        pads, List(LivePads.ALL) { 0 }, page = 0, pack = "techno", playing = false, tempoBpm = 124.0, beatsPerBar = 4,
                        takeDone = take, perfSeconds = 42, message = message, challenge = challenge,
                    ),
                    PadLiveActions(), clockOf = { -1 }, record = { RecordButton(recording, record) }, still = true, partyAtStart = party,
                )
            } }
        }
        compose.waitForIdle()
    }

    /** [tag] is drawn whole: nothing of it goes past what is shown (a scroll, the screen's edge). */
    private fun whole(tag: String) {
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        assertTrue("$tag: ${n.boundsInRoot} of ${n.size}", n.boundsInRoot.width >= n.size.width - 1f && n.boundsInRoot.height >= n.size.height - 1f && n.size.height > 0)
        val root = compose.onRoot().fetchSemanticsNode().boundsInRoot
        assertTrue("$tag: ${n.boundsInRoot} in $root", n.boundsInRoot.bottom <= root.bottom && n.boundsInRoot.top >= root.top)
    }

    // ---- V1-094

    private fun moreKeepsTheRedRow() {
        show()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        whole("padlive_stop_all")
        whole("padlive_played")
    }

    @Test
    fun withMoreOpenStopAllAndRecordStayInView_upright() = moreKeepsTheRedRow()

    @Test
    @Config(qualifiers = LYING)
    fun withMoreOpenStopAllAndRecordStayInView_lyingDown() = moreKeepsTheRedRow()

    @Test
    @Config(qualifiers = LYING_SHORT)
    fun withMoreOpenStopAllAndRecordStayInView_lyingDownShort() = moreKeepsTheRedRow()

    @Test
    @Config(qualifiers = LYING)
    fun withMoreOpenStopAllAndRecordStayInView_largeText() {
        RuntimeEnvironment.setFontScale(1.3f)
        moreKeepsTheRedRow()
    }

    // ---- V1-075

    private fun padsStay() {
        fun bounds(): List<DpRect> {
            compose.waitForIdle()
            return listOf(0, 3, 12, 15).map { compose.onNodeWithTag("padlive_pad_$it").getBoundsInRoot() }
        }
        val alone = bounds()
        message = "Prise posée sur A12"
        assertEquals("a word moved or resized the pads", alone, bounds())
        message = null
        take = true
        assertEquals("the take's line moved or resized the pads", alone, bounds())
        take = false
        assertEquals(alone, bounds())
    }

    @Test
    fun aWordLeavesThePadsAlone_shortPhone() { show(); padsStay() }

    @Test
    fun aWordLeavesThePadsAlone_shortPhoneMoreOpen() {
        show()
        compose.onNodeWithTag("padlive_more").performClick()
        padsStay()
    }

    @Test
    fun aWordLeavesThePadsAlone_shortPhoneLargeText() { RuntimeEnvironment.setFontScale(1.3f); show(); padsStay() }

    @Test
    fun aWordLeavesThePadsAlone_shortPhoneChallenge() { show(challenge = ChallengeUi.NoShots); padsStay() }

    @Test
    @Config(qualifiers = TALL)
    fun aWordLeavesThePadsAlone_tallPhoneMoreOpen() {
        show()
        compose.onNodeWithTag("padlive_more").performClick()
        padsStay()
    }

    /** The word itself, over what it covers, is on the screen, and no pad is under it. */
    @Test
    fun theWordShownCoversNoPad() {
        message = "Prise posée sur A12"
        show()
        whole("padlive_message")
        val said = compose.onNodeWithTag("padlive_message", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        for (i in 0 until 16) {
            val pad = compose.onNodeWithTag("padlive_pad_$i").fetchSemanticsNode().boundsInRoot
            assertTrue("pad $i $pad under $said", !pad.overlaps(said))
        }
    }

    /** Fresh review: gone from over the effects after its 12 s, the kept take's line does not come back with « Gros pads ». */
    @Test
    fun theTakesLineDoesNotComeBackAfterTheBigPads() {
        take = true
        show()
        compose.onNodeWithTag("padlive_perf").assertExists()
        compose.mainClock.advanceTimeBy(13_000)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_perf").assertDoesNotExist()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        // T18-01, V2-126 (« J'ouvre les effets de Pad Live : je lis encore le nom de chaque pad. »): the pads keep
        // their names, so on this short phone « Gros pads » is reached by scrolling the effects.
        compose.onNodeWithTag("padlive_party_open").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_leave").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_perf").assertDoesNotExist()
    }

    /** Witness: a new take kept in « Gros pads » is said on the way back. */
    @Test
    fun aNewTakeOfTheBigPadsIsSaidOnTheWayBack() {
        take = true
        show()
        compose.mainClock.advanceTimeBy(13_000)
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        // T18-01, V2-126 (« J'ouvre les effets de Pad Live : je lis encore le nom de chaque pad. »): the pads keep
        // their names, so on this short phone « Gros pads » is reached by scrolling the effects.
        compose.onNodeWithTag("padlive_party_open").performScrollTo().performClick()
        compose.waitForIdle()
        take = false
        compose.waitForIdle()
        take = true
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_party_leave").performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("padlive_perf").assertExists()
    }

    // ---- V1-062

    private fun bigPadsRecord() {
        var asked = 0
        show(party = true) { asked++ }
        whole("live_record")
        compose.onNodeWithTag("live_record").performClick()
        assertEquals("● of the big pads starts the take", 1, asked)
        recording = TakeUi.Recording(4)
        compose.waitForIdle()
        whole("live_record")
        listOf("padlive_party_stop_all", "padlive_party_leave").forEach(::whole)
        // REC squeezes no neighbour: the effects' words stay whole beside it.
        val cut = listOf("echo", "brake", "stutter").flatMap { listOf("padlive_fx_party_${it}_title", "padlive_fx_party_${it}_line") }.mapNotNull(::broken)
        assertEquals(emptyList<String>(), cut)
    }

    @Test
    fun theBigPadsHaveTheRecordButton() = bigPadsRecord()

    @Test
    fun theBigPadsHaveTheRecordButton_largeText() { RuntimeEnvironment.setFontScale(1.3f); bigPadsRecord() }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xxhdpi")
    fun theBigPadsHaveTheRecordButton_smallestPhone() = bigPadsRecord()

    @Test
    @Config(qualifiers = LYING)
    fun theBigPadsHaveTheRecordButton_lyingDown() = bigPadsRecord()

    /** The effects' words, whole beside REC in every language of the app, not in French only. */
    private fun bigPadsEffectsInEveryLanguage() {
        show(party = true)
        val bad = Lang.entries.flatMap { l ->
            I18n.lang = l
            spoken = l
            compose.waitForIdle()
            assertEquals("the screen speaks ${l.code}", tr("en sortie"), text("padlive_fx_party_echo_line").layoutInput.text.text)
            listOf("echo", "brake", "stutter").flatMap { listOf("padlive_fx_party_${it}_title", "padlive_fx_party_${it}_line") }
                .mapNotNull(::broken).map { "${l.code} $it" }
        }
        assertEquals(emptyList<String>(), bad)
    }

    @Test
    @Config(qualifiers = "w320dp-h568dp-xxhdpi")
    fun theBigPadsEffectsReadWholeInEveryLanguage_320() = bigPadsEffectsInEveryLanguage()

    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theBigPadsEffectsReadWholeInEveryLanguage_360() = bigPadsEffectsInEveryLanguage()

    @Test
    @Config(qualifiers = "w393dp-h852dp-xxhdpi")
    fun theBigPadsEffectsReadWholeInEveryLanguage_393() = bigPadsEffectsInEveryLanguage()

    @Test
    @Config(qualifiers = "w412dp-h915dp-xxhdpi")
    fun theBigPadsEffectsReadWholeInEveryLanguage_412() = bigPadsEffectsInEveryLanguage()

    @Test
    @Config(qualifiers = "w430dp-h932dp-xxhdpi")
    fun theBigPadsEffectsReadWholeInEveryLanguage_430() = bigPadsEffectsInEveryLanguage()

    @Test
    @Config(qualifiers = LYING)
    fun theBigPadsEffectsReadWholeInEveryLanguage_lyingDown() = bigPadsEffectsInEveryLanguage()

    // ---- V1-124, V1-190

    private fun text(tag: String): TextLayoutResult {
        val out = ArrayList<TextLayoutResult>()
        val n = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        n.config.getOrNull(SemanticsActions.GetTextLayoutResult)!!.action!!.invoke(out)
        return out.first()
    }

    /** Null when the words are whole: nothing lost past the last line, no word broken over two lines. */
    private fun broken(tag: String): String? = broken(text(tag))

    /** The same for the one text inside [tag]. */
    private fun brokenIn(tag: String): String? {
        val out = ArrayList<TextLayoutResult>()
        val inside = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().children
        inside.firstNotNullOf { it.config.getOrNull(SemanticsActions.GetTextLayoutResult) }.action!!.invoke(out)
        return broken(out.first())
    }

    private fun broken(t: TextLayoutResult): String? {
        val s = t.layoutInput.text.text
        if (t.hasVisualOverflow || (0 until t.lineCount).any(t::isLineEllipsized)) return "« $s » cut"
        val split = (0 until t.lineCount - 1).map { t.getLineEnd(it) }.firstOrNull { it in 1 until s.length && s[it - 1].isLetter() && s[it].isLetter() }
        return split?.let { "« $s » split at $it" }
    }

    private fun padsReadWhole(code: String, vararg names: String) {
        I18n.lang = Lang.entries.first { it.code == code }
        show(List(16) { names[it % names.size] })
        val bad = (0 until 16).flatMap { listOf("padlive_name_$it", "padlive_word_$it") }.mapNotNull(::broken).distinct()
        assertEquals(code, emptyList<String>(), bad)
    }

    private fun french() = padsReadWhole("fr", "Boucle de kick", "Boucle batterie", "Boucle contrebasse", "Boucle Acid 303", "Montée")
    private fun italian() = padsReadWhole("it", "Loop di cassa", "Loop di batteria", "Loop di contrabbasso", "Loop di basso", "Salita")

    private fun bigPadsReadWhole(code: String, vararg names: String) {
        I18n.lang = Lang.entries.first { it.code == code }
        show(List(16) { names[it % names.size] }, party = true)
        val bad = (0 until 16).mapNotNull { brokenIn("padlive_party_pad_$it") }.distinct()
        assertEquals(code, emptyList<String>(), bad)
    }

    /** « Gros pads » on the smallest phone: no word broken over two lines there either (« Charlesto/n »). */
    @Test
    @Config(qualifiers = "w320dp-h568dp-xxhdpi")
    fun aBigPadsNameIsWhole_smallestPhone() = bigPadsReadWhole("fr", "Charleston", "Boucle batterie", "Boucle contrebasse", "Boucle Acid 303", "Montée")

    @Test
    @Config(qualifiers = "w320dp-h568dp-xxhdpi")
    fun aBigPadsNameIsWhole_smallestPhoneItalian() = bigPadsReadWhole("it", "Loop di cassa", "Loop di batteria", "Loop di contrabbasso", "Loop di basso", "Salita")

    @Test
    fun aPadsNameAndModeAreWhole_french() = french()

    @Test
    fun aPadsNameAndModeAreWhole_italian() = italian()

    @Test
    @Config(qualifiers = TALL)
    fun aPadsNameAndModeAreWhole_italianTall() = italian()

    @Test
    fun aPadsNameAndModeAreWhole_frenchLargeText() { RuntimeEnvironment.setFontScale(1.3f); french() }

    @Test
    fun aPadsNameAndModeAreWhole_italianLargeText() { RuntimeEnvironment.setFontScale(1.3f); italian() }

    /** V1-190: the only « 4 mesures » of Pad Live is the line of « Montée », under a title of one or two lines. */
    private fun riserLine() {
        show(List(16) { "Boucle batterie" })
        compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
        assertEquals(null, broken("padlive_fx_riser_line"))
        val density = RuntimeEnvironment.getApplication().resources.displayMetrics.density
        assertEquals(emptyList<String>(), LayoutScan.scan(compose, density, setOf(LayoutScan.Kind.CUT)).filter { "mesures" in it.what }.map { "${it.what} ${it.detail}" })
    }

    @Test
    fun theFourBarsOfTheRiserAreWhole() = riserLine()

    @Test
    fun theFourBarsOfTheRiserAreWhole_largeText() { RuntimeEnvironment.setFontScale(1.3f); riserLine() }
}

private const val SHORT = "w360dp-h640dp-xxhdpi"
private const val TALL = "w360dp-h780dp-xxhdpi"
private const val LYING = "w800dp-h360dp-land-xxhdpi"
private const val LYING_SHORT = "w640dp-h360dp-land-xxhdpi"
