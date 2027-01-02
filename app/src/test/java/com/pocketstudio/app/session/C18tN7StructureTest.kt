package com.pocketstudio.app.session

import android.os.Looper
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.node.RootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import com.pocketstudio.app.settings.SettingsStore
import com.pocketstudio.app.ui.playPosition
import com.pocketstudio.app.ui.timelineRows
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songSections
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowDialog

/** Lot C18T-N7: what was left of « Structure », of the timeline's flags and of a part's number. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w360dp-h780dp")
class C18tN7StructureTest {
    @get:Rule val compose = createAndroidComposeRule<androidx.activity.ComponentActivity>()

    private val names = mutableStateOf(emptyList<String>())
    private val parts = mutableStateOf(emptyList<SongPart>())
    private val moves = mutableListOf<Pair<Int, Int>>()

    @After
    fun backToTheUsualMode() = SettingsStore.update(compose.activity) { it.copy(simpleMode = false) }

    private fun moved(from: Int, to: Int) {
        moves += from to to
        parts.value = parts.value.toMutableList().apply { add(to, removeAt(from)) }
    }

    private fun structure(song: List<SongPart>, vararg labels: String) {
        names.value = labels.toList()
        parts.value = song
        compose.setContent {
            PocketStudioTheme {
                SessionScreen(
                    SessionScreenUi(
                        scenes = List(Scene.MAX) { i -> names.value.getOrNull(i)?.let { Scene(name = Scene.NAMES[i], label = it, drums = DrumPattern()) } },
                        current = 0, pending = null, song = parts.value, songIndex = -1, playing = false, tempoBpm = 120.0,
                    ),
                    SessionActions(movePart = ::moved, rename = { i, label -> names.value = names.value.toMutableList().apply { set(i, label) } }),
                    arrangeOnly = true,
                )
            }
        }
        compose.waitForIdle()
    }

    private fun project(song: List<SongPart>, vararg labels: String): Project =
        Project(scenes = labels.mapIndexed { i, l -> Scene(name = Scene.NAMES[i], label = l, drums = DrumPattern(steps = 16)) }, song = song).sanitized()

    private fun timeline(song: List<SongPart>, vararg labels: String) {
        parts.value = song
        val base = project(song, *labels)
        compose.setContent {
            PocketStudioTheme {
                val p = base.copy(song = parts.value)
                TimelineScreen(TimelineUi(p, timelineRows(p)), TimelineActions(movePart = ::moved, renameScene = { _, _ -> }), barDp = BAR, embedded = true)
            }
        }
        compose.waitForIdle()
    }

    private fun touch(tag: String) {
        compose.onNodeWithTag(tag).performScrollTo().performClick()
        compose.waitForIdle()
    }

    /** « Renommer » of the sheet open on part [i]: a dialog holding a field never rests, its clock goes by hand. */
    private fun rename(i: Int) {
        compose.onNodeWithTag("part_rename_$i").performScrollTo()
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        compose.onNodeWithTag("part_rename_$i").performClick()
        pump()
    }

    private fun pump() = repeat(20) { shadowOf(Looper.getMainLooper()).idle(); compose.mainClock.advanceTimeByFrame() }

    private fun nodes(): List<SemanticsNode> = ShadowDialog.getShownDialogs().filter { it.isShowing }.mapNotNull { root(it.window!!.decorView) }
        .flatMap { all(it.semanticsOwner.unmergedRootSemanticsNode) }

    private fun press(tag: String) {
        val node = nodes().first { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
        all(node).firstNotNullOf { it.config.getOrNull(SemanticsActions.OnClick) }.action!!.invoke()
        pump()
    }

    private fun said(tag: String): String = nodes().filter { it.config.getOrNull(SemanticsProperties.TestTag) == tag }
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString("") { it.text }

    private fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)

    private fun root(v: View): RootForTest? = v as? RootForTest ?: (v as? ViewGroup)?.let { g -> (0 until g.childCount).firstNotNullOfOrNull { root(g.getChildAt(it)) } }

    // ---- V1-004: « Je renomme une partie repliée « Drop 2 » alors qu'un de ses morceaux finit par « + » : la partie reste repliée et entière. »

    private fun renamedWhole(name: String, vararg labels: String, pieces: Int = labels.size): List<String> {
        val after = labels.toMutableList()
        wholePartNames(labels.toList(), 0, name).forEach { (i, n) -> after[i] = n }
        assertEquals("$after", after.size, after.toSet().size)
        assertEquals("$after", listOf(0 until pieces), songSections(List(pieces) { SongPart(it) }, after))
        assertTrue("$after", after.all { it.length <= Scene.MAX_LABEL })
        return after
    }

    @Test
    fun aFoldedPartNamedWithANumberStaysOnePart() {
        val after = renamedWhole("Drop 2", "Intro", "Intro 2", "Intro +", "Intro 2 +")
        assertEquals("Drop 2", after[0])
        assertTrue("the energy pieces keep their +: $after", after[2].endsWith(" +") && after[3].endsWith(" +"))
        renamedWhole("Couplet 12", "Intro", "Intro +")
        renamedWhole("Un nom assez long 2", "Intro", "Intro 2", "Intro +")
    }

    // ---- V1-004: « Je renomme depuis un drapeau ou un morceau déplié : l'appli dit clairement que seul ce morceau change. »

    @Test
    fun namingAnUnfoldedPieceSaysOnlyItChanges() {
        structure(listOf(SongPart(0), SongPart(1)), "Intro", "Intro 2")
        touch("song_section_open_0")
        touch("part_menu_1")
        rename(1)
        assertTrue(said("scene_name_piece"), "Intro" in said("scene_name_piece"))
    }

    @Test
    fun namingAFlagSaysOnlyThisPieceChanges() {
        timeline(listOf(SongPart(0, 4), SongPart(1, 4)), "Intro", "Intro 2")
        openFlag()
        rename(0)
        assertTrue(said("scene_name_piece"), "Intro" in said("scene_name_piece"))
    }

    @Test
    fun namingAPartOfOnePieceSaysNothingMore() {
        timeline(listOf(SongPart(0, 4), SongPart(1, 4)), "Intro", "Refrain")
        openFlag()
        rename(0)
        assertTrue(nodes().any { it.config.getOrNull(SemanticsProperties.TestTag) == "scene_name_ok" })
        assertEquals("", said("scene_name_piece"))
    }

    private fun openFlag() {
        compose.onNodeWithTag("timeline_ruler").performTouchInput { click(Offset(12f, 8f)) }
        compose.mainClock.advanceTimeBy(1000)
        compose.waitForIdle()
    }

    // ---- V1-054: « Je glisse un drapeau : la partie voisine n'est jamais coupée en deux. »

    /** The flag at bar [from] held, then let go at bar [to]. */
    private fun dragFlag(from: Float, to: Float) {
        compose.onNodeWithTag("timeline_ruler").performTouchInput {
            val bar = BAR.toPx()
            down(Offset(from * bar, 8f))
            advanceEventTime(800)
            moveTo(Offset((from + to) / 2 * bar, 8f))
            advanceEventTime(50)
            moveTo(Offset(to * bar, 8f))
            advanceEventTime(50)
            up()
        }
        compose.waitForIdle()
    }

    private val four = arrayOf("Intro", "Groove", "Groove 2", "Refrain")

    @Test
    fun aFlagDraggedLeftGoesBeforeTheWholeNeighbour() {
        timeline(List(4) { SongPart(it, 1) }, *four)
        dragFlag(3.5f, 2.5f)
        assertEquals(listOf(3 to 1), moves)
    }

    @Test
    fun aFlagDraggedRightGoesAfterTheWholeNeighbour() {
        timeline(List(4) { SongPart(it, 1) }, *four)
        dragFlag(0.5f, 1.5f)
        assertEquals(listOf(0 to 2), moves)
    }

    @Test
    fun aFlagDraggedInsideItsOwnPartGoesWhereItIsDropped() {
        timeline(List(4) { SongPart(it, 1) }, *four)
        dragFlag(1.5f, 2.5f)
        assertEquals(listOf(1 to 2), moves)
    }

    // ---- V1-054: « après « Monter » à côté d'une partie du même nom, « Renommer » prend toute la carte ».

    @Test
    fun aPartMovedNextToItsOwnNameIsRenamedWithTheWholeCard() {
        structure(listOf(SongPart(0), SongPart(1), SongPart(2)), "Intro", "Refrain", "Intro 2")
        touch("part_menu_2")
        touch("part_up_2")
        assertEquals(listOf(0, 2, 1), parts.value.map { it.scene })
        rename(1)
        press("section_Couplet")
        press("scene_name_ok")
        assertEquals(listOf("Couplet", "Refrain", "Couplet 2"), names.value)
    }

    /** A part of one piece renamed leaves the same name placed elsewhere alone. */
    @Test
    fun aPartOnItsOwnIsRenamedAlone() {
        structure(listOf(SongPart(0), SongPart(1), SongPart(2)), "Intro", "Refrain", "Intro 2")
        touch("part_menu_0")
        rename(0)
        press("section_Couplet")
        press("scene_name_ok")
        assertEquals(listOf("Couplet", "Refrain", "Intro 2"), names.value)
    }

    // ---- V1-209: « Deux feuilles de parties ne disent jamais le même numéro. »

    @Test
    fun twoSheetsNeverSayTheSameNumber() {
        // The unnamed brick B is « Partie 2 » on its row; « Refrain », second of the song, was « Partie 2 » too.
        val p = project(listOf(SongPart(1), SongPart(0), SongPart(2)), "Refrain", "", "Pont")
        val numbers = p.song.indices.map { partSheetUi(p, it)!!.number }.filterNotNull()
        assertEquals("$numbers", numbers.size, numbers.toSet().size)
        assertTrue("$numbers", 2 in numbers)
    }

    // ---- V1-161: « l'aide explique « + gris » aussi au maximum de mesures ».

    @Test
    fun theHelpSaysWhyPlusIsGreyAtTheMostBars() {
        structure(listOf(SongPart(0, bars = SongPart.MAX_BARS)), "Intro")
        assertEquals(1, compose.onAllNodesWithTag("song_bars_max").fetchSemanticsNodes().size)
    }

    @Test
    fun theHelpDoesNotSpeakOfTheMostBarsBefore() {
        structure(listOf(SongPart(0, bars = SongPart.MAX_BARS - 1)), "Intro")
        assertEquals(0, compose.onAllNodesWithTag("song_bars_max").fetchSemanticsNodes().size)
    }

    // ---- V1-228: « La barre du haut dit la même position et la même durée que Structure et la ligne du temps. »

    @Test
    fun theTopBarComesBackToTheStartWithTheSong() {
        val p = project(listOf(SongPart(0, 2), SongPart(1, 2)), "Intro", "Refrain")
        for (bar in 0..9) {
            val pos = playPosition(p, true, 0, bar, 0, false)!!
            assertEquals("bar $bar", stepInSong(bar, p.songBars) + 1, pos.bar)
            assertEquals(p.songBars, pos.bars)
        }
    }

    // ---- V1-246: « En mode Simple, chaque texte envoie vers un onglet qui existe avec ce nom à l'écran. »

    private fun emptyTimeline(simple: Boolean): String {
        SettingsStore.update(compose.activity) { it.copy(simpleMode = simple) }
        timeline(emptyList(), "Intro")
        return compose.onNode(hasText("Le morceau est vide", substring = true)).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }
    }

    @Test
    fun theEmptyTimelineNamesTheSimpleTab() {
        val text = emptyTimeline(simple = true)
        assertTrue(text, "« Mon morceau »" in text)
        assertFalse(text, "Structure" in text)
    }

    @Test
    fun theEmptyTimelineNamesTheFullTab() {
        val text = emptyTimeline(simple = false)
        assertTrue(text, "Structure" in text)
    }

    private companion object {
        val BAR = androidx.compose.ui.unit.Dp(60f)
    }
}
