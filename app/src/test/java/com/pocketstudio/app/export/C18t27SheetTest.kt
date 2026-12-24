package com.pocketstudio.app.export

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipe
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.app.record.SongVersionsActions
import com.pocketstudio.app.record.SongVersionsContent
import com.pocketstudio.app.record.VersionRow
import com.pocketstudio.app.record.versionSizeWords
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.TargetChoice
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
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-27: « Prêt à partager ? », the page and the sheet (V1-065, 091, 177, 183, 201, 216, 218, 223). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t27SheetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    /** The page between the bars, or above the open guide: [room] high. */
    private fun show(shot: String, room: Dp? = null, content: @Composable () -> Unit) {
        compose.setContent {
            PocketStudioTheme { Box(Modifier.fillMaxWidth().then(if (room != null) Modifier.height(room) else Modifier)) { content() } }
        }
        shoot(shot)
    }

    private fun shoot(shot: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/c18t27/$shot.png")
    }

    private fun node(tag: String): SemanticsNode = compose.onNode(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNode()
    private fun there(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    /** Whole on the screen, nothing of it cut by a scroll or by the page's edge. */
    private fun whole(tag: String): Boolean = there(tag) && node(tag).let {
        it.boundsInRoot.height >= it.size.height - 1f && it.boundsInRoot.width >= it.size.width - 1f && it.size.height > 0
    }

    // ---- V1-201 « En allemand à 130 %, « Durchgänge » tient sur une ligne. »
    // ---- V1-223 « « Parties différentes » s'écrit en mots entiers. »

    /** What is wrong with the texts holding [part]: ended by « … », out of its box, or a word cut over two lines. */
    private fun wrong(part: String): List<String> {
        val found = compose.onAllNodes(SemanticsMatcher("text") { SemanticsActions.GetTextLayoutResult in it.config }, useUnmergedTree = true)
            .fetchSemanticsNodes().mapNotNull { n ->
                val out = ArrayList<TextLayoutResult>()
                n.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(out)
                out.firstOrNull()?.let { Triple(n, it, n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { t -> t.text }.orEmpty()) }
            }.filter { part in it.third }
        assertTrue("« $part » is on the screen", found.isNotEmpty())
        return found.flatMap { (n, l, text) ->
            buildList {
                if (l.didOverflowHeight || (0 until l.lineCount).any { l.isLineEllipsized(it) }) add("« $text » cut")
                if (n.boundsInRoot.width < n.size.width - 1f) add("« $text » out of its box")
                for (i in 0 until l.lineCount - 1) {
                    val end = l.getLineEnd(i)
                    if (end in 1 until text.length && text[end - 1].isLetter() && text[end].isLetter())
                        add("« $text »: a word split, « ${text.substring(l.getLineStart(i), end)} | ${text.substring(end)} »")
                }
            }
        }
    }

    private fun sharePage(lang: Lang) {
        I18n.lang = lang
        show("page-$lang") {
            ShareSheetContent(
                ShareSheetUi(name = "House", seconds = 158, parts = 9, rows = 19, checks = emptyList(), projectName = "House", lufs = -12.0),
                ShareSheetActions(sendProject = {}), page = true, simple = true,
            )
        }
    }

    private fun versions(lang: Lang) {
        I18n.lang = lang
        val song = List(19) { SongPart(scene = it % 4, repeats = 1) }
        show("versions-$lang") {
            SongVersionsContent(Project(drums = DrumPattern().toggle(0, 0), song = song), listOf(VersionRow("14:32", versionSizeWords(song, 76))), SongVersionsActions())
        }
    }

    @Test
    @Config(fontScale = 1.3f)
    fun durchgaengeStaysOnOneLineAt130() { sharePage(Lang.DE); assertEquals(emptyList<String>(), wrong("Durchgänge")) }

    @Test
    @Config(fontScale = 1.3f)
    fun durchgaengeIsWholeInTheVersionsToo() { versions(Lang.DE); assertEquals(emptyList<String>(), wrong("Durchgänge")) }

    @Test
    @Config(fontScale = 2f)
    fun differentPartsIsInWholeWordsAt200() { sharePage(Lang.FR); assertEquals(emptyList<String>(), wrong("différentes")) }

    @Test
    @Config(fontScale = 2f)
    fun differentPartsIsWholeInTheVersionsToo() { versions(Lang.FR); assertEquals(emptyList<String>(), wrong("différentes")) }

    @Test
    fun controlAtTheUsualSizeTheCountStaysBesideTheClock() {
        sharePage(Lang.FR)
        assertEquals(emptyList<String>(), wrong("différentes"))
        val clock = node("share_duration").boundsInRoot
        val listen = node("share_listen").boundsInRoot
        assertTrue("« Écouter » beside the clock", listen.left > clock.right)
        assertEquals("the clock starts the line, as the name above it does", node("share_loudness").boundsInRoot.left, clock.left, 1f)
    }

    // ---- V1-065 « Guide ouvert, la page Partager défile jusqu'à son dernier bouton, où que je glisse. »
    // ---- V1-091 « Je glisse n'importe où sur la page Partager : elle descend. »

    private fun mutedPage(lang: Lang, room: Dp) {
        I18n.lang = lang
        show("glisse-$lang-$room", room) {
            ShareSheetContent(
                ShareSheetUi(name = "House", seconds = 158, parts = 9, rows = 19, checks = listOf(ShareCheck.Muted(listOf("Kick"), listOf(0))), projectName = "House", lufs = -12.0),
                ShareSheetActions(sendProject = {}), page = true, simple = true,
            )
        }
    }

    private fun slide(x: Float, from: Float, to: Float) {
        compose.onRoot().performTouchInput { swipe(Offset(x, from), Offset(x, to), 400) }
        compose.waitForIdle()
    }

    /** The heights of the page (in pixels) from which sliding up by 120 dp moves nothing. */
    private fun deadHeights(room: Dp, x: Float): List<Int> {
        val px = room.value * 1.5f
        val at = { node("share_duration").positionInRoot.y }
        val top = at()
        return (190..(px.toInt() - 10) step 40).filter { y ->
            slide(x, y.toFloat(), y - 180f)
            val still = at() == top
            var tries = 0
            while (at() != top && tries++ < 12) slide(x, 40f, px - 20f)
            assertEquals("back at the top before the next slide", top, at(), 0f)
            still
        }
    }

    @Test
    @Config(fontScale = 1.3f)
    fun slidingFromAnyHeightMovesThePage() {
        mutedPage(Lang.ZH_CN, 600.dp)
        assertEquals("heights where a slide does nothing", emptyList<Int>(), deadHeights(600.dp, 350f))
    }

    @Test
    @Config(fontScale = 1.3f)
    fun aboveTheOpenGuideEverySlideLeadsToTheLastButton() {
        val room = 400.dp
        mutedPage(Lang.DE, room)
        for (x in listOf(20f, 270f, 520f)) for (from in listOf(590f, 500f, 400f)) {
            // « Enregistrer autrement » passes whole on the way, « Partager » and « Mes fichiers », the last ones, are whole at the end.
            var otherSeen = whole("share_other")
            repeat(14) { slide(x, from, from - 360f); otherSeen = otherSeen || whole("share_other") }
            assertTrue("from $x, $from: « Partager » whole", whole("share_go"))
            assertTrue("from $x, $from: « Mes fichiers » whole", whole("share_my_exports"))
            assertTrue("from $x, $from: « Enregistrer autrement » whole on the way", otherSeen)
            repeat(14) { slide(x, 40f, 580f) }
        }
    }

    // ---- V1-216, lying down: « Je touche « Streaming » : les formats et « Partager » restent visibles. »

    /** The full mode's sheet as its route feeds it: nothing heard yet, a target chosen brings the file's level. */
    private fun proSheet(rooms: List<Int>) {
        var target by mutableStateOf(TargetPick(TargetChoice.OFF))
        var room by mutableStateOf(rooms.first())
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.widthIn(max = 640.dp).height(room.dp)) {
                    val aimed = target.choice != TargetChoice.OFF
                    ShareSheetContent(
                        ShareSheetUi(name = "House", seconds = 158, parts = 9, rows = 19, checks = emptyList(), projectName = "House",
                            target = target, exportLufs = if (aimed) -14.0 else null),
                        ShareSheetActions(sendProject = {}, chooseTarget = { target = TargetPick(it) }), simple = false,
                    )
                }
            }
        }
        val tags = listOf("share_go", "share_format_M4a", "share_format_Wav")
        val lost = rooms.mapNotNull { h ->
            target = TargetPick(TargetChoice.OFF)
            room = h
            shoot("cible-$h-avant")
            compose.onNodeWithTag("share_target_STREAMING").performScrollTo()
            val seen = tags.filter(::whole)
            compose.onNodeWithTag("share_target_STREAMING").performClick()
            shoot("cible-$h-apres")
            assertEquals(TargetChoice.STREAMING, target.choice)
            seen.filterNot(::whole).takeIf { it.isNotEmpty() }?.let { "$h dp: $it" }
        }
        assertEquals("gone from the screen after the touch", emptyList<String>(), lost)
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-hdpi")
    fun lyingDownStreamingKeepsShareInSight() = proSheet((312..330).toList())

    @Test
    fun controlUprightStreamingKeepsShareInSight() = proSheet(listOf(740))

    // ---- V1-218 « Je partage : le message de fin s'affiche dans la partie visible de l'écran. »

    @Test
    fun theEndMessageComesInSight() {
        var done by mutableStateOf<String?>(null)
        show("fin", 480.dp) {
            ShareSheetContent(
                ShareSheetUi(name = "House", seconds = 158, parts = 9, checks = listOf(ShareCheck.NoSong(16)), projectName = "House", lufs = -12.0, done = done),
                ShareSheetActions(sendProject = {}), page = true, simple = true,
            )
        }
        compose.onNodeWithTag("share_other").performScrollTo()
        done = exportDoneText(listOf("House.m4a"), inMusic = true)
        shoot("fin-apres")
        assertTrue("the end message is whole on the screen", whole("share_done"))
    }

    // ---- V1-177 « L'interrupteur du nom dit ce qu'il fait : allumé, le morceau est renommé ; éteint, il garde son nom. »
    // ---- V1-183 « Interrupteur éteint : la phrase dit que seul le fichier prend le nouveau nom, et que la chanson garde le sien. »

    private fun said(tag: String) = node(tag).config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty()

    @Test
    fun theNameSwitchSaysWhatItDoesOnAndOff() {
        var on by mutableStateOf(true)
        show("nom") {
            ShareSheetContent(
                ShareSheetUi("Mon tube", 180, parts = 1, checks = emptyList(), projectName = "Mon projet 3", renameProject = on),
                ShareSheetActions(renameProject = { on = it }),
            )
        }
        val label = tr("Renommer aussi le morceau")
        assertTrue("on, it is named", there("share_rename_label") && said("share_rename_label") == label)
        assertTrue(said("share_renames"), "Mon projet 3" in said("share_renames") && "Mon tube" in said("share_renames"))
        compose.onNodeWithTag("share_rename_project").performScrollTo().performClick()
        shoot("nom-eteint")
        assertEquals("off, it still names what it does", label, said("share_rename_label"))
        val off = said("share_keeps_name")
        assertTrue(off, "fichier" in off && "Mon tube" in off && "Mon projet 3" in off)
    }
}
