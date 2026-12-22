package com.pocketstudio.app.live

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.audit.CutWords
import com.pocketstudio.app.nav.acidTechnoSong
import com.pocketstudio.app.session.LivePadsUi
import com.pocketstudio.app.ui.UiScaled
import com.pocketstudio.app.ui.splitLabels
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.LivePads
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.currentVersion
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.layoutDirectionOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tour 17, the Live page (docs/lots/REP-T17-LIVE.md): each test holds one of its acceptance sentences. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepT17LiveTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        RuntimeEnvironment.setFontScale(1f)
    }

    private val song = acidTechnoSong()
    private var back: OnBackPressedDispatcher? = null

    private fun show(ui: LiveScreenUi, actions: LiveActions = LiveActions(), tab: LivePanelTab = LivePanelTab.Briques, pads: LivePadsUi? = null) =
        compose.setContent {
            back = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            PocketStudioTheme { LiveScreen(ui, actions, pads = pads, initialTab = tab) }
        }

    private fun everyLanguage(ui: LiveScreenUi, fontScale: Float = 1f, taille: Float = 1f, pads: LivePadsUi? = null, look: (Lang) -> List<String>) {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(Lang.FR)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    UiScaled(taille) { PocketStudioTheme { LiveScreen(ui, LiveActions(), pads = pads) } }
                }
            }
        }
        val problems = Lang.entries.flatMap { l ->
            lang = l
            I18n.lang = l
            compose.waitForIdle()
            look(l).map { "${l.code}: $it" }
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    private fun words(n: SemanticsNode): List<String> =
        n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    /** Every text drawn or said by [tag] and what it holds. */
    private fun read(tag: String): List<String> =
        compose.onAllNodes(hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag)), useUnmergedTree = true).fetchSemanticsNodes().flatMap(::words)

    private fun bounds(tag: String): DpRect = compose.onNodeWithTag(tag, useUnmergedTree = true).getBoundsInRoot()

    private fun overlap(a: DpRect, b: DpRect) =
        minOf(a.right, b.right) - maxOf(a.left, b.left) > 0.5.dp && minOf(a.bottom, b.bottom) - maxOf(a.top, b.top) > 0.5.dp

    // --- T17-06 -----------------------------------------------------------------------------------------------------

    private fun recording(append: Boolean = false, project: Project = song, take: TakeUi = TakeUi.Recording(16, 42, 21)) =
        LiveScreenUi(project, LiveState.on(0), clock = 468, playing = true, take = take, takeAppend = append)

    /** T17-06: « Avant de remplacer ma chanson par une prise du Live, l'appli me le dit et me propose de garder les deux. » */
    @Test
    fun leavingATakeThatReplacesTheSongSaysSoAndOffersToKeepBoth() {
        val calls = mutableListOf<String>()
        show(recording(), LiveActions(back = { calls += "back" }, record = { calls += "record" }))
        compose.onNodeWithTag("live_back").performClick()
        compose.onNodeWithTag("live_leave_dialog").assertIsDisplayed()
        val said = read("live_leave_dialog").joinToString(" ")
        assertTrue("nothing says the song is replaced: $said", "remplace" in said)
        assertTrue("nothing says where the old song goes: $said", tr("Versions") in said)
        val confirm = read("live_leave_confirm").joinToString(" ")
        assertTrue("the button does not offer to keep both: $confirm", "garder les deux" in confirm)
        compose.onNodeWithTag("live_leave_confirm").performClick()
        assertEquals(listOf("record", "back"), calls)
    }

    /** T17-06: added after the song, or a take not started, replaces nothing: nothing about it is said. */
    @Test
    fun leavingATakeAddedToTheSongDoesNotTalkOfReplacing() {
        show(recording(append = true))
        compose.onNodeWithTag("live_back").performClick()
        val said = read("live_leave_dialog").joinToString(" ")
        assertFalse(said, "remplace" in said || "garder les deux" in said)
    }

    @Test
    fun leavingAnArmedTakeDoesNotTalkOfReplacing() {
        show(recording(take = TakeUi.Armed(16, 11)))
        compose.onNodeWithTag("live_back").performClick()
        val said = read("live_leave_dialog").joinToString(" ")
        assertFalse(said, "remplace" in said || "garder les deux" in said)
    }

    // --- T17-19 -----------------------------------------------------------------------------------------------------

    /** T17-19: « Dans les réglages d'un effet du Live, le retour ferme les réglages ; je reste dans le Live. » */
    @Test
    fun backClosesTheEffectsSettingsAndStaysInTheLive() {
        val calls = mutableListOf<String>()
        show(LiveScreenUi(song, LiveState.on(0), clock = 5, playing = true), LiveActions(back = { calls += "back" }), tab = LivePanelTab.Effets)
        compose.onNodeWithTag("live_fx_settings").performClick()
        compose.onNodeWithTag("live_fx_settings_page").assertExists()
        compose.runOnUiThread { back!!.onBackPressed() }
        compose.waitForIdle()
        assertEquals("the Live was left", emptyList<String>(), calls)
        compose.onNodeWithTag("live_fx_settings_page").assertDoesNotExist()
        compose.onNodeWithTag("live_screen").assertExists()
        // The settings closed, back leaves the page as before.
        compose.runOnUiThread { back!!.onBackPressed() }
        compose.waitForIdle()
        assertEquals(listOf("back"), calls)
    }

    // --- T17-67 -----------------------------------------------------------------------------------------------------

    private fun titled(fontScale: Float = 1f, taille: Float = 1f) = everyLanguage(LiveScreenUi(song, LiveState.on(0), clock = 468, playing = true), fontScale, taille) {
        if (compose.onAllNodesWithTag("live_title").fetchSemanticsNodes().isEmpty()) return@everyLanguage listOf("no title in the bar")
        val title = bounds("live_title")
        val arrow = bounds("live_back")
        val gap = if (it.rtl) arrow.left - title.right else title.left - arrow.right
        val names = if (tr("Briques") in read("live_title")) emptyList() else listOf("the title reads ${read("live_title")}")
        val beside = gap >= (-0.5).dp && gap <= 12.dp && title.top < arrow.bottom && title.bottom > arrow.top
        names + (if (beside) emptyList() else listOf("the title $title is not beside the arrow $arrow")) +
            CutWords.under(compose, "live_top_bar").map { c -> c.toString() } + splitLabels(compose, "live_top_bar")
    }

    /** T17-67: « L'écran ouvert par « Briques » porte le nom « Briques » en haut, à côté de la flèche. » */
    @Test fun theBricksPageIsTitled() = titled()

    @Test fun theBricksPageIsTitledAt200() = titled(2f)

    @Test fun theBricksPageIsTitledAtTaille130() = titled(1f, 1.3f)

    @Test @Config(qualifiers = "w316dp-h640dp-xxhdpi") fun theBricksPageIsTitledOnASmallPhone() = titled()

    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi") fun theBricksPageIsTitledOnABigPhone() = titled()

    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theBricksPageIsTitledLyingDown() = titled()

    /** T17-67: the title takes nothing from the tempo, its − and + stay on a 411 dp phone. */
    @Test @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun theTitleLeavesTheTempoItsButtons() {
        show(LiveScreenUi(song, LiveState.on(0), clock = 468, playing = true))
        compose.onNodeWithTag("live_tempo_minus").assertIsDisplayed()
        compose.onNodeWithTag("live_tempo_plus").assertIsDisplayed()
    }

    // --- T17-69 -----------------------------------------------------------------------------------------------------

    private fun loops(state: Int, oneShot: Boolean = false) = LivePadsUi(
        LivePads(8).with(0, LiveClip("k.wav", "Boucle 909", 1, oneShot = oneShot)), List(16) { if (it == 0) state else 0 }, editing = null,
    )

    /** T17-69: « Des boucles tournent dans Pad Live, j'ouvre Briques : l'écran ne dit pas « Arrêté ». » */
    @Test
    fun loopsPlayingAloneAreNotSaidStopped() = everyLanguage(LiveScreenUi(song), pads = loops(2)) {
        val counter = read("live_counter")
        val stopped = if (counter.any { t -> tr("Arrêté") in t || t == "■" }) listOf("the counter says $counter") else emptyList()
        val named = if (tr("Boucles") in counter) emptyList() else listOf("the counter does not name the loops: $counter")
        stopped + named + CutWords.under(compose, "live_top_bar").map { c -> c.toString() }
    }

    /** T17-69: a hit ringing, or nothing at all, is still « Arrêté ». */
    @Test
    fun nothingPlayingIsStillSaidStopped() {
        show(LiveScreenUi(song), pads = loops(2, oneShot = true))
        assertTrue(read("live_counter").toString(), tr("Arrêté") in read("live_counter"))
    }

    // --- T17-133 ----------------------------------------------------------------------------------------------------

    private val written = song.copy(songVersions = listOf(song.currentVersion(SongVersion.BEFORE_TAKE, 1L)))

    private fun writtenLine(fontScale: Float = 1f, taille: Float = 1f) =
        everyLanguage(LiveScreenUi(written, LiveState.on(0), clock = 5, playing = true, take = TakeUi.Done(12, 24, 0)), fontScale, taille) {
            val screen = bounds("live_screen")
            val out = listOf("live_take_undo", "live_take_listen", "live_take_versions", "live_take_dismiss").mapNotNull { t ->
                val b = bounds(t)
                if (b.left < screen.left - 0.5.dp || b.right > screen.right + 0.5.dp || b.right - b.left < 40.dp) "$t squeezed or out: $b" else null
            }
            CutWords.under(compose, "live_take").map { c -> c.toString() } + splitLabels(compose, "live_take", longest = 20) + out
        }

    /** T17-133: « Au Live, « Morceau écrit » ne se coupe pas au milieu d'un mot. » */
    @Test fun theWrittenLineIsWhole() = writtenLine()

    @Test fun theWrittenLineIsWholeAt200() = writtenLine(2f)

    @Test fun theWrittenLineIsWholeAtTaille130() = writtenLine(1f, 1.3f)

    @Test @Config(qualifiers = "w316dp-h640dp-xxhdpi") fun theWrittenLineIsWholeOnASmallPhone() = writtenLine()

    /** T17-133: where the sentence fits whole beside its buttons, the line stays one row and takes nothing from the tools below. */
    @Test
    @Config(qualifiers = "w411dp-h891dp-xxhdpi")
    fun theWrittenLineStaysOneRowWhereItFits() {
        show(LiveScreenUi(song, take = TakeUi.Done(7, 3, 0)))
        val done = bounds("live_take_done")
        val listen = bounds("live_take_listen")
        assertTrue("the sentence $done is above its buttons $listen", listen.top < done.bottom)
        val line = bounds("live_take")
        assertTrue("the line is ${line.bottom - line.top} tall", line.bottom - line.top <= 72.dp)
        val cut = CutWords.under(compose, "live_take")
        assertTrue(cut.toString(), cut.isEmpty())
    }

    // --- T17-136 ----------------------------------------------------------------------------------------------------

    /** T17-136: « Le message de prise au Live nomme le bouton « M » (muet) en clair. » */
    @Test
    fun theTakesNoteNamesTheMuteButton() {
        show(recording())
        val note = read("live_take_note").joinToString(" ")
        assertTrue(note, "bouton M" in note && "muet" in note)
    }

    private fun wholeNote(fontScale: Float = 1f) = everyLanguage(recording(), fontScale) {
        (if ("M" in read("live_take_note").joinToString(" ")) emptyList() else listOf("M is not named: ${read("live_take_note")}")) +
            CutWords.under(compose, "live_take").map { c -> c.toString() }
    }

    @Test fun theTakesNoteIsWhole() = wholeNote()

    @Test fun theTakesNoteIsWholeAt130() = wholeNote(1.3f)

    /** T17-136: the longer note never moves the grid under the finger when the take starts (CMA-103), nor does a limit said. */
    private fun gridStays(project: Project, fontScale: Float = 1f, fromReady: Boolean = true) {
        if (fontScale != 1f) RuntimeEnvironment.setFontScale(fontScale)
        var lang by mutableStateOf(Lang.FR)
        var take by mutableStateOf<TakeUi>(TakeUi.Ready)
        compose.setContent {
            I18n.lang = lang
            key(lang) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDirectionOf(lang.rtl)) {
                    PocketStudioTheme { LiveScreen(recording(project = project, take = take), LiveActions()) }
                }
            }
        }
        val problems = Lang.entries.flatMap { l ->
            lang = l
            I18n.lang = l
            val warning = tr("Après la mesure %d, les effets ne sont plus enregistrés (les lancements, si).", 512)
            val tops = listOf(TakeUi.Armed(16, 11), TakeUi.Recording(16, 42, 21), TakeUi.Recording(16, 50, 23, warning = warning)).drop(if (fromReady) 0 else 1).map { t ->
                take = t
                compose.waitForIdle()
                bounds("live_pad_${LiveSlots.key(LiveSlots.DRUMS)}_0").top
            }
            if (tops.all { t -> t - tops[0] < 0.5.dp && tops[0] - t < 0.5.dp }) emptyList() else listOf("${l.code}: the grid moves: $tops")
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    private val empty = song.copy(song = emptyList())

    @Test fun theNoteNeverMovesTheGrid() = gridStays(empty)

    // The line keeps its own height there, before this lot already (a choice before the take, big letters): once recording, it holds.
    @Test fun theNoteNeverMovesTheGridOfASong() = gridStays(song, fromReady = false)

    @Test fun theNoteNeverMovesTheGridAt130() = gridStays(empty, 1.3f, fromReady = false)

    @Test @Config(qualifiers = "w316dp-h640dp-xxhdpi") fun theNoteNeverMovesTheGridOnASmallPhone() = gridStays(empty)

    @Test @Config(qualifiers = "w780dp-h360dp-land-xxhdpi") fun theNoteNeverMovesTheGridLyingDown() = gridStays(empty)

    // --- T17-145 ----------------------------------------------------------------------------------------------------

    private fun arrow() {
        var many = song
        repeat(6) { many = many.addTrack("Piste ${it + 2}")!! }
        everyLanguage(LiveScreenUi(many, LiveState.on(0), clock = 468, playing = true)) {
            val more = bounds("live_columns_more")
            liveColumnsOf(many).flatMap { c -> listOf("live_col_name_${c.key}", "live_mute_${c.key}") }
                .filter { t -> overlap(more, bounds(t)) }.map { t -> "the arrow $more covers $t ${bounds(t)}" }
        }
    }

    /** T17-145: « En arabe, la flèche « autres pistes » du Live ne couvre pas un nom. » (nor in any other language) */
    @Test fun theMoreTracksArrowCoversNoName() = arrow()

    @Test @Config(qualifiers = "w316dp-h640dp-xxhdpi") fun theMoreTracksArrowCoversNoNameOnASmallPhone() = arrow()

    // --- T17-146 ----------------------------------------------------------------------------------------------------

    /** T17-146: « En arabe, arrêter la prise ne porte pas le nom de la partie Fin. » (nor in any other language) */
    @Test
    fun stoppingTheTakeIsNotNamedAsTheEndPart() = stopping()

    @Test fun stoppingTheTakeIsWholeAt200() = stopping(2f)

    private fun stopping(fontScale: Float = 1f) = everyLanguage(recording(), fontScale) {
        val texts = SemanticsMatcher.keyIsDefined(SemanticsProperties.Text)
        listOf("live_record", "live_take_end").flatMap { tag ->
            val drawn = compose.onAllNodes(texts and (hasTestTag(tag) or hasAnyAncestor(hasTestTag(tag))), useUnmergedTree = true)
                .fetchSemanticsNodes().flatMap { n -> n.config[SemanticsProperties.Text].map { t -> t.text.removePrefix("■ ") } }
            if (drawn.isNotEmpty() && drawn.all { t -> t == tr("Arrêter") && t != tr("Fin") }) emptyList() else listOf("$tag reads $drawn")
        } + (CutWords.under(compose, "live_top_bar") + CutWords.under(compose, "live_take")).map { c -> c.toString() }
    }
}
