package com.pocketstudio.app.remix

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.StemMix
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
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
import java.io.File

/** P-23: the Remix page and the card of the song's four tracks. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class P23RemixPageTest {
    @get:Rule val compose = createComposeRule()

    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val info = SongInfo(bpm = 113.0, firstBeat = 0.2, root = 9, minor = true)
    private val set = StemSet(File("boys"), "Boys", 200.0, 0L, info)
    private val inSong = Remix(setId = "boys", name = "Boys", songBpm = 113.0, seconds = 200.0)

    @After fun back() {
        I18n.lang = Lang.FR
        SeparationJob.set(SeparationState.Idle)
    }

    private fun page(ui: () -> RemixUi, actions: RemixActions = RemixActions()) {
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides if (I18n.lang.rtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                PocketStudioTheme { RemixScreen(ui(), actions) }
            }
        }
        compose.waitForIdle()
    }

    private fun page(remix: Remix, actions: RemixActions = RemixActions()) = page({ RemixUi(true, SeparationState.Idle, listOf(set), remix = remix) }, actions)

    private fun there(tag: String) = compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun texts(n: SemanticsNode): List<String> = n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } + n.children.flatMap(::texts)

    private fun words(tag: String): String = texts(compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode()).joinToString(" ")

    private fun everyWord(): String = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { it.config[SemanticsProperties.Text] }.joinToString("\n") { it.text }

    /** C18-remix-191: « … aucune mesure fausse n'est montrée. » */
    @Test
    fun aBarThatIsNotHeardIsNotShown() {
        page(inSong.copy(songBpm = 0.0, startBar = 4))
        assertFalse("« Partir de la mesure 5 » is shown, though the song starts at its beginning", there("remix_start_bar") || there("remix_bar_next"))
        assertEquals("Le tempo de cette chanson est inconnu : impossible de choisir la mesure de départ, elle part de son début.", words("remix_start_unknown"))
        assertFalse("the help still promises it", "touche une forme d'onde" in everyWord())
    }

    /** C18-remix-191, the other side: with a tempo, the bar is chosen as before. */
    @Test
    fun aKnownTempoKeepsTheChoiceOfTheBar() {
        page(inSong.copy(startBar = 4))
        assertEquals("Partir de la mesure 5 de la chanson", words("remix_start_bar"))
        assertFalse(there("remix_start_unknown"))
    }

    /** V2-218: « Je regarde les quatre pistes de la chanson dans Mix : chaque curseur écrit sa valeur. » */
    @Test
    fun eachOfTheFourSlidersWritesItsValue() {
        val volumes = listOf(0.8f, 0.5f, 1f, 0f)
        compose.setContent { PocketStudioTheme { SongTracksCard(inSong.copy(stems = volumes.map { StemMix(volume = it) }), { _, _ -> }, {}, {}) } }
        compose.waitForIdle()
        volumes.forEachIndexed { i, v ->
            assertTrue("track $i writes nothing", there("song_stem_value_$i"))
            assertEquals(com.pocketstudio.model.i18n.percent((v * 100).toInt()), words("song_stem_value_$i"))
        }
    }

    private fun layoutOf(holder: SemanticsNode, containing: String): TextLayoutResult {
        fun all(n: SemanticsNode): List<SemanticsNode> = listOf(n) + n.children.flatMap(::all)
        val node = all(holder).first { n -> n.config.getOrNull(SemanticsProperties.Text)?.any { containing in it.text } == true }
        val out = ArrayList<TextLayoutResult>()
        node.config[SemanticsActions.GetTextLayoutResult].action!!(out)
        return out.single()
    }

    /** The figure and its sign on one line and side by side, whatever room the line has. */
    private fun onePercentWhole(tag: String) {
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes().forEach { n ->
            val l = layoutOf(n, "%")
            val text = l.layoutInput.text.text
            val sign = text.indexOf('%'); val figure = text.substring(0, sign).indexOfLast { it.isDigit() }
            // Cut with the end of the line (« … », a room no phone has): neither is shown.
            if (l.isLineEllipsized(l.getLineForOffset(figure))) return@forEach
            assertEquals("« $text »: the figure and its sign on two lines", l.getLineForOffset(figure), l.getLineForOffset(sign))
            val a = l.getBoundingBox(figure); val b = l.getBoundingBox(sign)
            val gap = maxOf(b.left - a.right, a.left - b.right)
            assertTrue("« $text »: $gap px between the figure and its sign", gap < a.width)
            assertTrue("« $text »: the sign is before its figure", a.left < b.left)
        }
    }

    /** V2-235: « En arabe, « 1 % » reste entier … » (the line seen from every page). */
    @Test
    fun onePercentStaysWholeOnTheLineOfTheStudio() {
        I18n.lang = Lang.AR
        SeparationJob.set(SeparationState.Separating("أغنية الصيف", 0.01f))
        compose.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                PocketStudioTheme { Column(Modifier.fillMaxWidth()) { (200..400 step 10).forEach { w -> Box(Modifier.width(w.dp)) { SeparationProgressLink.Show() } } } }
            }
        }
        compose.waitForIdle()
        onePercentWhole("separation_running")
    }

    /** V2-235: the same on the Remix page. */
    @Test
    fun onePercentStaysWholeOnTheRemixPage() {
        I18n.lang = Lang.AR
        var name by mutableStateOf("أغنية")
        page({ RemixUi(true, SeparationState.Separating(name, 0.01f), emptyList()) })
        repeat(24) {
            onePercentWhole("remix_progress")
            name += "ا"
            compose.waitForIdle()
        }
    }

    /** V2-235: « … et la barre part de la droite. » */
    @Test
    fun theBarStartsFromTheRightInArabic() {
        I18n.lang = Lang.AR
        page({ RemixUi(true, SeparationState.DownloadingModel(0.25f), emptyList()) })
        val bar = compose.onNode(SemanticsMatcher("a bar") { (it.config.getOrNull(SemanticsProperties.ProgressBarRangeInfo) ?: ProgressBarRangeInfo.Indeterminate) != ProgressBarRangeInfo.Indeterminate })
        val map = bar.captureToImage().toPixelMap()
        val y = map.height / 2
        val left = map[map.width / 10, y]; val right = map[map.width * 9 / 10, y]
        assertTrue("left $left, right $right", right.green > 0.6f && left.green < 0.4f)
    }

    /** V2-243: « Je touche les mots « Caler au tempo » : le réglage change. » */
    @Test
    fun theWordsOfTheSwitchChangeIt() {
        val asked = mutableListOf<Boolean>()
        page(inSong, RemixActions(setFollowTempo = { asked += it }))
        compose.onNodeWithTag("remix_follow_tempo_label", useUnmergedTree = true).performScrollTo().performClick()
        compose.waitForIdle()
        assertEquals(listOf(true), asked)
    }

    /** V2-267: « Pendant la séparation, « Annuler » ne bouge pas et arrête au premier toucher. » */
    @Test
    fun cancelDoesNotMoveWhileTheSongIsSeparated() {
        var state by mutableStateOf<SeparationState>(SeparationState.Decoding("Une chanson au nom assez long"))
        var stopped = 0
        page({ RemixUi(true, state, emptyList()) }, RemixActions(cancel = { stopped++ }))
        fun top() = compose.onNodeWithTag("remix_cancel").fetchSemanticsNode().positionInRoot.y
        val first = top()
        listOf(
            SeparationState.Separating("Une chanson au nom assez long", 0.02f),
            SeparationState.Separating("Une chanson au nom assez long", 0.5f, android.os.SystemClock.elapsedRealtime() - 60_000),
            SeparationState.Analysing("Une chanson au nom assez long"),
        ).forEach {
            state = it
            compose.waitForIdle()
            assertEquals("« Annuler » moved with $it", first, top(), 0.5f)
        }
        compose.onNodeWithTag("remix_cancel").performClick()
        compose.waitForIdle()
        assertEquals(1, stopped)
    }

    /** V2-312: « Dans une autre langue, le bouton « → Live » porte le même mot que l'aide. » */
    @Test
    fun theLiveButtonSaysTheWordOfTheHelp() {
        Lang.entries.forEach { I18n.table(it) }
        var lang by mutableStateOf(Lang.FR)
        compose.setContent { I18n.lang = lang; androidx.compose.runtime.key(lang) { PocketStudioTheme { RemixScreen(RemixUi(true, SeparationState.Idle, listOf(set), remix = inSong), RemixActions()) } } }
        Lang.entries.forEach { l ->
            lang = l
            compose.waitForIdle()
            val button = words("stem_live_0")
            val help = everyWord().lines().filter { it != button }.joinToString("\n")
            assertTrue("$l: « $button » is not in the help", button in help)
        }
    }

    /** V2-415: « Je mets une chanson « Dans un nouveau morceau » : l'écran dit que ses pistes sont coupées et comment les entendre. » */
    @Test
    fun theNewProjectSaysItsSongIsSilentAndHowToHearIt() {
        page(RemixFromHome.projectFor(set, RemixWay.Source, null).remix)
        assertEquals("La chanson est en silence ici : elle sert de réserve de sons. Touche un haut-parleur pour l'entendre.", words("remix_all_muted"))
    }

    /** V2-416: « « Faire un morceau… » : l'écran dit que « Reste » est coupé, comme à l'écoute. » */
    @Test
    fun theProjectBuiltSaysWhichPartWasOffWhileListening() {
        page(RemixFromHome.projectFor(set, RemixWay.Build, listOf(true, true, false, true)).remix)
        assertEquals("Coupé dans la chanson : Reste. Touche le haut-parleur pour l'entendre.", words("remix_some_muted"))
    }

    /** C18-parcours-04: « J'ai retiré une chanson de mon morceau : … l'appli me dit quelle copie la garde encore. » */
    @Test
    fun theWindowNamesTheCopyThatKeepsTheSong() {
        val catalog = projectCatalog(app)
        val dir = StemStore.dirFor(app, "p23-kept").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val kept = StemStore.commit(dir, "Ma chanson", 180.0, info)
        val base = Project(name = "Nuit")
        val id = catalog.create(base.copy(remix = base.remix.copy(setId = "p23-kept")))
        catalog.store.keepOpening(id)
        catalog.store.save(id, base)
        page({ RemixUi(true, SeparationState.Idle, listOf(kept.copy(usedBy = StemStore.usersOf(app, "p23-kept").orEmpty()))) })
        compose.onNodeWithTag("delete_p23-kept").performScrollTo().performClick()
        compose.waitForIdle()
        val said = words("delete_stems_dialog")
        assertTrue("« $said »", "Nuit" in said && "Copie d'avant la dernière séance" in said)
    }

    /** C18-parcours-04: no copy holds it: it goes. */
    @Test
    fun aSongNoCopyHoldsCanBeThrownAway() {
        val dir = StemStore.dirFor(app, "p23-free").apply { mkdirs() }
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        val free = StemStore.commit(dir, "Ma chanson", 180.0, info)
        var gone: StemSet? = null
        page({ RemixUi(true, SeparationState.Idle, listOf(free)) }, RemixActions(delete = { gone = it }))
        compose.onNodeWithTag("delete_p23-free").performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag("delete_stems_confirm").performClick()
        compose.waitForIdle()
        assertEquals("p23-free", gone?.id)
        assertTrue(StemStore.delete(app, free) && !dir.exists())
    }
}
