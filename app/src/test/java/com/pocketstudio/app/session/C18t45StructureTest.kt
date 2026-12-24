package com.pocketstudio.app.session

import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsNode
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowDialog
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songSections
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-45: « Structure », its rows, a part's sheet and what the help says. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp")
class C18t45StructureTest {
    @get:Rule val compose = createComposeRule()

    private fun show(
        song: List<SongPart>, vararg labels: String, fontScale: Float = 1f, playing: Boolean = false, songIndex: Int = -1,
        songStep: () -> Int = { -1 }, actions: SessionActions = SessionActions(),
    ) = compose.setContent {
        PocketStudioTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { if (it < labels.size) Scene(name = Scene.NAMES[it], label = labels[it], drums = DrumPattern()) else null },
                        current = 0, pending = null, song = song, songIndex = songIndex, playing = playing, tempoBpm = 120.0, songStep = songStep,
                    ),
                    actions, arrangeOnly = true,
                )
            }
        }
    }

    private fun text(tag: String): String =
        compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Text).orEmpty().joinToString("") { it.text }

    private fun layout(node: SemanticsNodeInteraction): TextLayoutResult {
        val out = mutableListOf<TextLayoutResult>()
        node.fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(out)
        return out.single()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    // ---- V1-054: « Je touche « Monter » une fois : la partie passe devant sa voisine entière, sans la couper. »

    private val cut = arrayOf("Intro", "Groove", "Groove 2", "Refrain")

    @Test
    fun upPassesBeforeTheWholeNeighbour() {
        val moves = mutableListOf<Pair<Int, Int>>()
        show(List(4) { SongPart(it) }, *cut, actions = SessionActions(movePart = { a, b -> moves += a to b }))
        touch("part_menu_3")
        touch("part_up_3")
        assertEquals(listOf(3 to 1), moves)
    }

    @Test
    fun downPassesAfterTheWholeNeighbour() {
        val moves = mutableListOf<Pair<Int, Int>>()
        show(List(4) { SongPart(it) }, *cut, actions = SessionActions(movePart = { a, b -> moves += a to b }))
        touch("part_menu_0")
        touch("part_down_0")
        assertEquals(listOf(0 to 2), moves)
    }

    /** The sheet of a folded row moves the whole part, its pieces still in order, and stays on it. */
    @Test
    fun aFoldedPartMovesWhole() {
        val labels = listOf("Intro", "Groove", "Groove 2", "Refrain", "Refrain 2", "Refrain 3")
        val song = List(6) { SongPart(it) }
        fun after(i: Int, up: Boolean): Pair<List<Int>, Int> {
            val m = songMoves(song, labels, i, whole = true, up = up)!!
            val s = song.toMutableList()
            m.moves.forEach { (from, to) -> s.add(to, s.removeAt(from)) }
            return s.map { it.scene } to m.at
        }
        assertEquals(listOf(1, 2, 0, 3, 4, 5) to 0, after(1, up = true))
        assertEquals(listOf(0, 3, 4, 5, 1, 2) to 4, after(1, up = false))
        assertEquals(listOf(0, 3, 4, 5, 1, 2) to 1, after(3, up = true))
        assertEquals(null, songMoves(song, labels, 3, whole = true, up = false))
    }

    // ---- V1-004: « Je touche le menu de la carte « A · Intro » : la fiche porte ce nom et renomme cette partie. »

    @Test
    fun theSheetOfAFoldedPartBearsItsNameAndRenamesIt() {
        // The song starts with the cut's second piece: the row still reads « A · Intro ».
        show(listOf(SongPart(1), SongPart(0)), "Intro", "Intro 2")
        touch("part_menu_0")
        val title = text("part_sheet_title")
        assertTrue(title, title.endsWith("A · Intro"))
        compose.onNodeWithTag("part_rename_0").performScrollTo()
        compose.waitForIdle()
        // The naming dialog's field never lets the screen rest here: from now on the clock goes by hand, and the
        // dialog's words are read in its own window.
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("part_rename_0").performClick()
        repeat(20) { shadowOf(Looper.getMainLooper()).idle(); compose.mainClock.advanceTimeByFrame() }
        val said = ShadowDialog.getShownDialogs().filter { it.isShowing }.mapNotNull { root(it.window!!.decorView) }
            .flatMap { words(it.semanticsOwner.unmergedRootSemanticsNode) }.filter { it.startsWith("Nommer la partie") }
        assertEquals(listOf("Nommer la partie A"), said)
    }

    /** « Renommer » from the folded row of a part in pieces, then « Couplet » and « Valider »: the parts' names after it. */
    private fun renamedToVerse(song: List<SongPart>, vararg labels: String): List<String> {
        val names = labels.toMutableList()
        show(song, *labels, actions = SessionActions(rename = { i, label -> names[i] = label }))
        touch("part_menu_0")
        compose.onNodeWithTag("part_rename_0").performScrollTo()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("part_rename_0").performClick()
        pump()
        press("section_Couplet")
        press("scene_name_ok")
        return names
    }

    private fun pump() = repeat(20) { shadowOf(Looper.getMainLooper()).idle(); compose.mainClock.advanceTimeByFrame() }

    private fun press(tag: String) {
        val node = ShadowDialog.getShownDialogs().filter { it.isShowing }.mapNotNull { root(it.window!!.decorView) }
            .flatMap { all(it.semanticsOwner.unmergedRootSemanticsNode) }.first { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
        (listOf(node) + all(node)).firstNotNullOf { it.config.getOrNull(SemanticsActions.OnClick) }.action!!.invoke()
        pump()
    }

    private fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)

    @Test
    fun aRenamedFoldedPartStaysOnePart() {
        val song = listOf(SongPart(0), SongPart(1), SongPart(2))
        val names = renamedToVerse(song, "Intro", "Intro 2", "Intro +", "Refrain")
        assertEquals(listOf("Couplet", "Couplet 2", "Couplet +", "Refrain"), names)
        assertEquals(listOf(0..2), songSections(song, names))
    }

    @Test
    fun aFoldedPartWithoutItsFirstPieceIsRenamedToo() {
        val song = listOf(SongPart(1), SongPart(2))
        val names = renamedToVerse(song, "Intro", "Intro 2", "Intro 3")
        assertEquals(listOf("Couplet", "Couplet 2", "Couplet 3"), names)
        assertEquals(listOf(0..1), songSections(song, names))
    }

    @Test
    fun aFoldedPartGivenATakenNameStaysOnePart() {
        val song = listOf(SongPart(1), SongPart(2))
        val names = renamedToVerse(song, "Couplet", "Intro", "Intro 2")
        assertEquals("Couplet", names[0])
        assertEquals(names.toString(), 3, names.toSet().size)
        assertEquals(names.toString(), listOf(0..1), songSections(song, names))
    }

    private fun root(v: View): RootForTest? = v as? RootForTest ?: (v as? ViewGroup)?.let { g -> (0 until g.childCount).firstNotNullOfOrNull { root(g.getChildAt(it)) } }

    private fun words(n: SemanticsNode): List<String> = n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.flatMap(::words)

    // ---- V1-209: « Je touche la partie 18 dans la liste : son panneau affiche aussi « Partie 18 ». »

    @Test
    fun theSheetOfAnUnnamedPartSaysItsRowsNumber() {
        show(listOf(SongPart(0), SongPart(17)), *Array(18) { if (it == 17) "" else "Couplet" })
        touch("part_open_1")
        val title = text("part_sheet_title")
        assertTrue(title, title.startsWith("Partie 18"))
    }

    // ---- V1-172: « Sur chaque ligne de partie, B comprise, « × 1 » est aligné entre − et +. »

    @Test
    fun everyCountStandsOnOneLineDown() {
        show(listOf(SongPart(0), SongPart(1, bars = 16), SongPart(2, repeats = 8), SongPart(3)), "Intro", "Couplet", "Refrain", "")
        val at = listOf("part_repeats_0", "part_bars_1", "part_repeats_2", "part_repeats_3").map { tag ->
            compose.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot().let { (it.left.value + it.right.value) / 2 }
        }
        assertTrue("$at", at.all { kotlin.math.abs(it - at[0]) < 1f })
    }

    @Test
    fun theCountIsLevelWithItsButtons() {
        show(listOf(SongPart(0), SongPart(1)), "Intro", "Une montée qui n'en finit plus")
        listOf(0, 1).forEach { i ->
            val count = compose.onNodeWithTag("part_repeats_$i", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val menu = compose.onNodeWithTag("part_menu_$i", useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertTrue("$i: $count $menu", kotlin.math.abs(((count.top + count.bottom) / 2 - (menu.top + menu.bottom) / 2).value) <= 1.5f)
        }
    }

    // ---- V1-194: « Dans Structure, « 16 mes. » se lit en entier. »

    private fun barsWhole(scale: Float) {
        show(listOf(SongPart(0, bars = 16), SongPart(1)), "Intro", "Couplet", fontScale = scale)
        val l = layout(compose.onNodeWithTag("part_bars_0", useUnmergedTree = true))
        assertTrue(l.layoutInput.text.text, l.layoutInput.text.text.endsWith("mes."))
        assertTrue("${l.multiParagraph.intrinsics.maxIntrinsicWidth} > ${l.size.width}", l.multiParagraph.intrinsics.maxIntrinsicWidth <= l.size.width + 1f)
        val box = compose.onNodeWithTag("part_menu_0").getUnclippedBoundsInRoot()
        assertTrue("$box", box.right <= 360.dp)
    }

    @Test fun theBarsAreReadWhole() = barsWhole(1f)

    @Test fun theBarsAreReadWholeAt130() = barsWhole(1.3f)

    @Test fun theBarsAreReadWholeAt200() = barsWhole(2f)

    // ---- V1-251: « Je touche une partie comme l'écran le dit : le réglage de sa longueur apparaît. »

    @Test
    fun touchingAPartAsTheScreenSaysShowsItsLength() {
        show(List(4) { SongPart(it) }, *cut)
        val help = text("song_help")
        assertTrue(help, "bouts" in help)
        touch("song_section_open_1")
        touch("part_open_1")
        compose.onNodeWithTag("part_sheet_length").assertExists()
    }

    @Test
    fun withoutAPartInPiecesTheHelpStaysShort() {
        show(listOf(SongPart(0), SongPart(1)), "Intro", "Refrain")
        assertFalse("bouts" in text("song_help"))
    }

    // ---- V1-161: « L'aide des répétitions dit en mots simples pourquoi les boutons − et + sont gris. »

    @Test
    fun theRepeatsHelpSaysWhyInPlainWords() {
        show(listOf(SongPart(0), SongPart(1, bars = 1)), "Intro", "Refrain")
        val help = text("song_repeats_help")
        assertTrue(help, "gris" in help && "une seule fois" in help)
        assertFalse(help, "Gris : durée fixée" in help)
    }

    // ---- V1-228: « Une partie tourne en boucle : le temps affiché ne dépasse jamais la durée. »

    @Test
    fun theClockNeverPassesTheLength() {
        // One bar at 120: two seconds; the loop's step goes on to forty.
        val step = mutableIntStateOf(0)
        show(listOf(SongPart(0, bars = 1)), "Intro", playing = true, songIndex = 0, songStep = { step.intValue })
        listOf(0, 15, 16, 20, 320).forEach { s ->
            step.intValue = s
            compose.waitForIdle()
            val (now, total) = clock("song_clock")
            assertTrue("$now > $total at $s", now < total)
        }
    }

    private fun clock(tag: String): Pair<Int, Int> {
        val node = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()
        fun all(n: androidx.compose.ui.semantics.SemanticsNode): List<String> =
            n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.flatMap(::all)
        val m = Regex("(\\d+):(\\d\\d) / (\\d+):(\\d\\d)").find(all(node).joinToString(" "))!!.groupValues.drop(1).map { it.toInt() }
        return (m[0] * 60 + m[1]) to (m[2] * 60 + m[3])
    }

    // ---- V1-046: « Téléphone couché, le champ du nom a sa hauteur normale. »

    @Test
    @Config(sdk = [35], qualifiers = "w780dp-h360dp-land")
    fun theNameFieldKeepsItsHeightLyingDown() {
        compose.setContent { PocketStudioTheme { Box(Modifier.width(300.dp).height(130.dp)) { RenameSceneFields("Refrain") {} } } }
        val b = compose.onAllNodesWithTag("scene_name_field")[0].getUnclippedBoundsInRoot()
        assertTrue("${b.bottom - b.top}", b.bottom - b.top >= 48.dp)
    }
}
