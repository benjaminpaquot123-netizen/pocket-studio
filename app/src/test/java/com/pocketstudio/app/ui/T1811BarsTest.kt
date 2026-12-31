package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.size
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.export.ExportRun
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.nav.songWithTracks
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowToast

/** Lot T18-11, the app's bars and pages on a phone of 360 × 780 dp, through the whole app: one test per phrase. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp")
class T1811BarsTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @Before
    fun quiet() = ShadowToast.reset()

    @After
    fun end() {
        ExportRun.end(null)
        h.finish()
    }

    private fun tap(tag: String) {
        shell.tap(tag)
        shell.idle(400)
    }

    private fun bounds(tag: String) = requireNotNull(shell.bounds(tag)) { "$tag is not on the screen" }

    /** Three parts, « Intro » and « Refrain » in the song, « Pont » not placed in it yet. */
    private fun threeParts(p: Project): Project = p.copy(
        scenes = listOf(Scene(label = "Intro"), Scene(label = "Refrain"), Scene(label = "Pont")),
        song = listOf(SongPart(0, 2), SongPart(1, 2)),
    ).sanitized()

    /** V2-137: « Au Live, je touche ▶ : la partie qui joue est celle que l'écran annonçait. » */
    @Test
    fun theLiveSaysThePartItsPlayWillPlay() {
        h.start { songWithTracks(); session.edit { threeParts(it) }; selectScene(2) }
        tap("tab_Live")
        assertEquals("« Pont » is the part shown", 2, h.vm.project.value.scene)
        val said = shell.textOf("top_position")
        assertTrue("▶ here plays « Pont », the strip says « $said »", "Pont" in said && "Intro" !in said)
        // A part of the song: ▶ here loops it from its own first bar, not from the song's third.
        h.vm.selectScene(1)
        shell.idle(400)
        val placed = shell.textOf("top_position")
        assertTrue("▶ here loops « Refrain » alone, the strip says « $placed »", "Refrain" in placed && "3/4" !in placed)
    }

    /** V2-111: « Des boucles de pads jouent, je vais dans Structure : la bande les nomme avec un bouton pour les arrêter. » */
    @Test
    fun structureNamesTheLoopsOfThePadsAndStopsThem() {
        h.start {
            songWithTracks()
            session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("a.wav", "Kick", 4)).withAt(1, LiveClip("b.wav", "Nappe", 4)).withAt(2, LiveClip("c.wav", "Clap", 4, oneShot = true))) }
        }
        var stopped = 0
        h.vm.liveStoppedForTest = { stopped++ }
        tap("tab_Structure")
        assertTrue("nothing said while no loop plays", !shell.has("top_pads"))
        h.vm._liveStates.value = List(h.vm.liveStates.value.size) { if (it < 3) 2 else 0 }
        shell.idle(400)
        val said = shell.textOf("top_pads")
        assertTrue("the strip names the loops: « $said »", "Kick" in said && "Nappe" in said)
        assertTrue("a sound played once is no loop: « $said »", "Clap" !in said)
        tap("top_pads_stop")
        assertEquals("the button stops the pads", 1, stopped)
    }

    /** V2-111, the song playing too, on a narrow phone, a solo on: the loops keep their names beside their ■, the part its own. */
    @Test
    fun theLoopsOfThePadsAreNamedWhileTheSongPlays() {
        h.start {
            songWithTracks()
            session.edit { p -> threeParts(p).let { it.copy(live = it.live.withAt(0, LiveClip("a.wav", "Kick", 4)).withAt(1, LiveClip("b.wav", "Nappe", 4))) } }
        }
        tap("tab_Structure")
        h.vm._transport.value = h.vm.transport.value.copy(playing = true)
        h.vm._liveStates.value = List(h.vm.liveStates.value.size) { if (it < 2) 2 else 0 }
        shell.idle(400)
        assertTrue("the pads can be stopped", shell.has("top_pads_stop"))
        assertTrue("the loops are named: « ${shell.textOf("top_pads_names")} »", "Kick" in shell.textOf("top_pads_names"))
        assertTrue("the part playing keeps its name: « ${shell.textOf("top_position")} »", "Intro" in shell.textOf("top_position"))
        assertReadable("top_pads", shell.textOf("top_pads_names").trim())
        h.vm.toggleSolo(0)
        shell.idle(600)
        assertTrue("a solo on: « ${shell.textOf("top_pads_names")} »", "Kick" in shell.textOf("top_pads_names"))
        assertTrue("and the part: « ${shell.textOf("top_position")} »", "Intro" in shell.textOf("top_position"))
        // « ⟳ » on too, the most the strip can hold.
        h.vm.setLoopPart(true)
        shell.idle(600)
        assertReadable("top_pads", shell.textOf("top_pads_names").trim())
        assertReadable("top_position", "Intro")
    }

    /** V2-111, the words of the loops at a phone's largest letters: whole in a tall script too, beside the song playing or not. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi", fontScale = 2f)
    fun theLoopsOfThePadsReadWholeInArabicWithBigLetters() {
        h.start(lang = com.pocketstudio.model.i18n.Lang.AR) {
            songWithTracks()
            session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("a.wav", "إيقاع", 4)).withAt(1, LiveClip("b.wav", "لحن", 4))) }
        }
        tap("tab_Structure")
        h.vm._liveStates.value = List(h.vm.liveStates.value.size) { if (it < 2) 2 else 0 }
        shell.idle(400)
        assertTrue("the loops are said", shell.has("top_pads"))
        val density = compose.activity.resources.displayMetrics.density
        val strip = bounds("play_strip")
        val cut = com.pocketstudio.app.audit.LayoutScan.scan(compose, density, setOf(com.pocketstudio.app.audit.LayoutScan.Kind.CUT))
            .map { it.toString() }.filter { "تكرار" in it || "إيقاع" in it }
        assertTrue("cut in the strip ($strip): $cut", cut.isEmpty())
        assertReadable("top_pads", "تكرار")
    }

    /** V2-137, the words of the part said at the largest letters, in a tall script: whole is not enough, they must be read too. */
    @Test
    @Config(qualifiers = "w800dp-h1280dp-hdpi", fontScale = 2f)
    fun thePartOfTheLiveIsReadInArabicWithBigLetters() {
        h.start(lang = com.pocketstudio.model.i18n.Lang.AR) { songWithTracks(); session.edit { threeParts(it) }; selectScene(2) }
        assertReadable("top_position", com.pocketstudio.model.i18n.tr("départ"))
        tap("tab_Live")
        assertReadable("top_position", "تكرار")
    }

    /** [word], under [tag], drawn with letters of [LETTER_READ] dp wide at least: an auto size may shrink a word to a dot to make it « fit ». */
    private fun assertReadable(tag: String, word: String) {
        val node = compose.onAllNodes(androidx.compose.ui.test.hasText(word) and androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag(tag)), useUnmergedTree = true)
            .fetchSemanticsNodes().single()
        val drawn = mutableListOf<androidx.compose.ui.text.TextLayoutResult>()
        node.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!.invoke(drawn)
        // The width drawn, not the style asked: an auto size leaves the style as it was.
        val each = drawn.single().multiParagraph.maxIntrinsicWidth / compose.activity.resources.displayMetrics.density / word.length
        assertTrue("« $word » in $tag is drawn with letters $each dp wide", each >= LETTER_READ)
    }

    /** V2-009: « Je mets un solo : les boutons des pistes restent en place. » */
    @Test
    fun aSoloLeavesTheTracksWhereTheyAre() {
        h.start(simple = true) { songWithTracks() }
        tap("tab_simple_Morceau")
        val before = bounds("simple_tracks").top
        h.vm.toggleSolo(0)
        shell.idle(600)
        assertTrue("the solo is on", soloedTracks(h.vm.project.value).isNotEmpty())
        assertEquals("the tracks did not move", before, bounds("simple_tracks").top, 0.5f)
        val chip = shell.nodes().firstOrNull { Tour6Shell.tagOf(it) == "solo_chip" }
        assertNotNull("the solo is said in the strip", chip)
        tap("solo_chip")
        assertTrue("one touch turns it off", soloedTracks(h.vm.project.value).isEmpty())
    }

    /** V2-004: « « Plus » est au même endroit dans tous les onglets. » */
    @Test
    fun plusKeepsItsPlaceInEveryTab() {
        h.start(simple = true) { songWithTracks() }
        val tabs = shell.nodes().mapNotNull(Tour6Shell::tagOf).filter { it.startsWith("tab_simple_") }.distinct()
        assertTrue("the tabs: $tabs", tabs.size >= 3)
        val at = tabs.associateWith { tap(it); bounds("thumb_more") }
        val lefts = at.values.map { it.left }
        assertTrue("« Plus » moves from a tab to another: ${at.mapValues { it.value.left }}", lefts.max() - lefts.min() < 1f)
        val rights = at.values.map { it.right }
        assertTrue("its end too: ${at.mapValues { it.value.right }}", rights.max() - rights.min() < 1f)
    }

    /**
     * V2-024: « Je choisis les pads pour enregistrer : ils sont visibles en entier, sans défiler, avant la fin du
     * décompte. » The Rythme page was left scrolled down to its foot.
     */
    @Test
    fun thePadsChosenToRecordStandWholeOnTheScreen() {
        h.start(simple = true) { songWithTracks() }
        tap("tab_simple_Rythme")
        scrollToTheFoot()
        assertTrue("the page is scrolled, the pads out of sight", !padsWhole())
        tap("tab_simple_Morceau")
        tap("top_record")
        tap("record_choice_pads")
        assertTrue("the take starts", shell.reached(5_000) { h.vm.recording.value })
        shell.idle(600)
        assertTrue("the pads stand whole: ${pads().map { Tour6Shell.whole(it) }}, bar at ${bounds("thumb_bar").top}", padsWhole())
        // The page fades over 28 dp under « Partie : A » once scrolled: the top row stood in it, whole but dimmed.
        val clear = pads().minOf { Tour6Shell.whole(it).top } - bounds("part_header").bottom
        // The pads' page is the scrolled one that holds them; back at its very top nothing fades.
        val scrolled = generateSequence(pads().first()) { it.parent }
            .firstNotNullOf { it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.VerticalScrollAxisRange) { null } }.value()
        assertTrue("the top row stands clear of the fade: $clear, the page scrolled by $scrolled", scrolled == 0f || clear >= 27.5f)
    }

    private fun pads(): List<SemanticsNode> = shell.nodes().filter { Tour6Shell.tagOf(it)?.matches(Regex("pad_\\d+")) == true }

    private fun padsWhole(): Boolean {
        val top = bounds("top_bar").bottom
        val foot = bounds("thumb_bar").top
        val all = pads()
        return all.size >= 8 && all.all { n -> Tour6Shell.whole(n).let { it.top >= top - 0.5f && it.bottom <= foot + 0.5f } && n.boundsInRoot.height >= Tour6Shell.whole(n).height - 1f }
    }

    private fun scrollToTheFoot() {
        repeat(12) {
            compose.runOnUiThread {
                shell.nodes().mapNotNull { it.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsActions.ScrollBy) { null } }
                    .forEach { it.action?.invoke(0f, 900f) }
            }
            shell.idle(300)
        }
    }

    /** V2-028: « Je change d'onglet pendant la création des fichiers : un signe en haut montre qu'elle avance. » */
    @Test
    fun theFilesBeingMadeAreSaidAtTheTopOfEveryTab() {
        h.start(simple = true) { songWithTracks() }
        tap("tab_simple_Envoyer")
        ExportRun.begin(h.app, "Mon morceau") {}
        ExportRun.progress(0.4f, null)
        tap("tab_simple_Morceau")
        assertTrue("a sign at the top", shell.has("top_export"))
        assertTrue("under the thumb's reach of the top bar", bounds("top_export").bottom <= bounds("simple_tracks").top)
        val early = shell.textOf("top_export")
        assertTrue("it says how far: « $early »", "40" in early)
        ExportRun.progress(0.7f, null)
        shell.idle(400)
        assertTrue("it moves on: « ${shell.textOf("top_export")} »", "70" in shell.textOf("top_export"))
        ExportRun.end(null)
        shell.idle(400)
        assertTrue("gone once the files are made", !shell.has("top_export"))
    }

    /** V2-028, the Live page has its own bar: the sign stands over it too. */
    @Test
    fun theFilesBeingMadeAreSaidOverTheLive() {
        h.start { songWithTracks() }
        ExportRun.begin(h.app, "Mon morceau") {}
        ExportRun.progress(0.4f, null)
        for (tab in listOf("tab_Live", "tab_Structure", "tab_Live")) {
            tap(tab)
            assertEquals("one sign on $tab", 1, shell.nodes().count { Tour6Shell.tagOf(it) == "top_export" })
            assertTrue("it says how far on $tab: « ${shell.textOf("top_export")} »", "40" in shell.textOf("top_export"))
        }
        ExportRun.end(null)
        shell.idle(400)
        assertTrue("gone once the files are made", !shell.has("top_export"))
    }

    /** V2-013: « Pendant un tuto, j'ouvre « Plus » : je vois « Aide », ou un signe qu'il y a une suite. » The tuto's card takes half the page. */
    @Test
    fun plusSaysThereIsMoreBelow() = plusShort(260)

    /** The same under a tuto's card that leaves more room. */
    @Test
    fun plusSaysThereIsMoreBelowUnderASmallCard() = plusShort(380)

    private fun plusShort(height: Int) {
        val icon = AppTab.Outils.icon
        val entries = (1..11).map { PlusEntry("e$it", icon, "Entrée $it", "Une ligne") {} } + PlusEntry("help", icon, "Aide", "Les réponses") {}
        compose.setContent {
            com.pocketstudio.ui.PocketStudioTheme {
                androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.size(360.dp, height.dp)) {
                    PlusSpace(entries, page = null, open = {}, back = {}, widePage = ToolPage.entries.first(), leave = {}, tiles = true) {}
                }
            }
        }
        shell.idle(400)
        val help = shell.nodes().first { Tour6Shell.tagOf(it) == "plus_help" }
        val whole = help.boundsInRoot.height >= Tour6Shell.whole(help).height - 1f
        assertTrue("« Aide » is out of sight (${Tour6Shell.whole(help)}) and nothing says there is more", whole || shell.has("scroll_hint"))
    }

    private companion object {
        /** The mean width of a letter of an 8 dp Arabic word, the least this app draws. */
        const val LETTER_READ = 3f
    }
}
