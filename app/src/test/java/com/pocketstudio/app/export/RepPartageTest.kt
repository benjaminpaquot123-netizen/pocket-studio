package com.pocketstudio.app.export

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.pocketstudio.app.mixer.TargetPick
import com.pocketstudio.app.mixer.loudnessDetailsText
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.TargetChoice
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.Neon
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.TimeZone

/** Lot REP-PARTAGE: sharing, « Mes fichiers » and the levels' figures, on a 360 dp phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class RepPartageTest {
    @get:Rule
    val compose = createComposeRule()

    private lateinit var zone: TimeZone

    @Before
    fun french() {
        I18n.lang = Lang.FR
        zone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun back() {
        I18n.lang = Lang.FR
        TimeZone.setDefault(zone)
    }

    private val song = ShareSheetUi("Mon tube", 180, parts = 1, checks = emptyList(), lufs = -14.4, truePeakDb = -1.2)
    private val loop = ShareSheetUi("Mon morceau", seconds = 16, parts = 0, checks = listOf(ShareCheck.NoSong(8)), projectName = "Mon projet 1", loop = LoopPick(8, LoopPick.BARS))

    private fun show(ui: ShareSheetUi, page: Boolean = false) {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize().background(Neon.Background)) {
                    ShareSheetContent(ui, ShareSheetActions(sendProject = {}), if (page) Modifier else Modifier.background(Neon.Surface), page = page)
                }
            }
        }
        compose.waitForIdle()
    }

    private fun texts(): String = compose.onAllNodes(isRoot(), useUnmergedTree = true).fetchSemanticsNodes().flatMap { root ->
        val all = ArrayList<String>()
        fun walk(n: androidx.compose.ui.semantics.SemanticsNode) {
            n.config.getOrNull(SemanticsProperties.Text)?.forEach { all += it.text }
            n.children.forEach(::walk)
        }
        walk(root)
        all
    }.joinToString("\n")

    /** What the bidi marks around a signed number hide from a plain search. */
    private fun String.plain() = filterNot { Character.getType(it) == Character.FORMAT.toInt() }

    // DIALOG-136: the « ? » of « Mes fichiers » says where the files are, how to send one again and how to delete it.
    @Test
    fun theFilesHelpSaysWhereHowToSendAgainAndHowToDelete() {
        compose.setContent { PocketStudioTheme { MyExportsButton("files") } }
        compose.onNodeWithTag("help_Mes fichiers").performClick()
        compose.waitForIdle()
        val shown = texts()
        assertTrue(shown, "Musique › BenStudio" in shown)
        assertTrue("how to send a file again: $shown", "Renvoyer" in shown && "« Partager »" in shown)
        assertTrue("how to delete one: $shown", "Supprimer" in shown && "Fichiers" in shown)
    }

    private fun details(ui: ShareSheetUi): String {
        show(ui)
        compose.onNodeWithTag("share_details").performScrollTo().performClick()
        compose.waitForIdle()
        return compose.onNodeWithTag("share_loudness_details").fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text }.plain()
    }

    // T12-79: the peak not measured yet is said in words, never by a bare dash.
    @Test
    fun beforeListeningTheSheetSaysHowToMeasureThePeak() {
        val d = details(song.copy(lufs = null, truePeakDb = null, exportLufs = -8.0, target = TargetPick(TargetChoice.CLUB)))
        assertTrue(d, "8" in d && "LUFS" in d)
        assertFalse("a bare dash: $d", "—" in d)
        assertTrue("how to get it: $d", "crête" in d && "« Écouter »" in d)
    }

    @Test
    fun aReadingWithoutItsPeakSaysSo() {
        val d = details(song.copy(truePeakDb = null))
        assertTrue(d, "Mesuré pendant l'écoute" in d && "14,4 LUFS" in d)
        assertFalse("a bare dash: $d", "—" in d)
        assertTrue(d, "crête" in d)
    }

    @Test
    fun aMeasuredPeakIsStillInFigures() {
        val d = details(song)
        assertTrue(d, "crête" in d && "1,2 dBTP" in d)
    }

    @Test
    fun theMixDetailsExplainAPeakNotMeasuredYet() {
        val none = FloatArray(16) { NativeEngine.LOUDNESS_NONE }
        val before = loudnessDetailsText(none)
        assertFalse("a bare dash: $before", "—" in before)
        assertTrue(before, "crête" in before && "▶" in before)
        val read = loudnessDetailsText(none.copyOf().also { it[NativeEngine.LOUDNESS_SHORT_TERM] = -9f })
        assertFalse("a bare dash: $read", "—" in read)
        assertTrue(read, "9,0 LUFS" in read && "crête" in read)
    }

    @Test
    fun theReportExplainsAPeakItDoesNotHave() {
        val line = ExportBilan(-9.0, null, "M4A", 10.0, TargetChoice.CLUB, -8.0).levelLine()
        assertFalse("a bare dash: $line", "—" in line)
        assertTrue(line, "9,0 LUFS" in line && "crête" in line)
    }

    // T12-42: newest first across the three folders, each with its own time.
    class Media : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor {
            val c = MatrixCursor(p ?: arrayOf())
            val at = 1_764_000_000L // 24 Nov 2025, 16:00 UTC
            val at1 = when {
                "/audio/" in uri.toString() -> listOf(Triple(1L, "vieux.m4a", at), Triple(2L, "recent.wav", at + 7_200))
                "/video/" in uri.toString() -> listOf(Triple(3L, "milieu.mp4", at + 3_600))
                else -> listOf(Triple(4L, "dernier.pocketstudio.zip", at + 10_800))
            }
            at1.forEach { (id, name, t) -> c.addRow(arrayOf<Any?>(id, name, 2_097_152L, t, null)) }
            return c
        }
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    @Test
    fun theNewestFileComesFirstEachWithItsOwnTime() {
        Robolectric.setupContentProvider(Media::class.java, MediaStore.AUTHORITY)
        val list = MyExports.list(RuntimeEnvironment.getApplication())
        assertEquals(listOf("dernier.pocketstudio.zip", "recent.wav", "milieu.mp4", "vieux.m4a"), list.map { it.name })
        val times = list.map { Regex("\\d{2}:\\d{2}").find(MyExports.detail(it))?.value }
        assertEquals(listOf("19:00", "18:00", "17:00", "16:00"), times)
    }

    // REV-L1213: the song's name sits above M4A/WAV, nothing to fill in under them.
    private fun bounds(tag: String) = compose.onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    @Test
    fun inJapaneseTheNameIsAboveTheFormats() {
        I18n.lang = Lang.JA
        show(song)
        assertTrue("name ${bounds("share_name")}, M4A ${bounds("share_format_M4a")}", bounds("share_name").bottom <= bounds("share_format_M4a").top)
    }

    /** The words the review found bare: each is explained where it is read (the bar and Plaits have their « ? » already). */
    @Test
    fun theJapaneseWordsAreExplained() {
        I18n.lang = Lang.JA
        val bar = com.pocketstudio.app.help.Glossary.BAR
        assertTrue(bar.term + bar.text, bar.term == "小節" && "4拍" in bar.text)
        val quantize = com.pocketstudio.app.help.Glossary.QUANTIZE
        assertTrue("the chip « ${tr("En rythme 50 %")} » is not named by its « ? »: ${quantize.text}", "リズム補正" in quantize.text)
        val plaits = com.pocketstudio.app.help.Glossary.PLAITS
        assertTrue(plaits.term + plaits.text, "Plaits" in plaits.term && "シンセ" in plaits.text)
        val favorites = tr("Seuls les sons du synthé et de Plaits se gardent en favori.")
        assertTrue("Plaits bare: $favorites", "シンセ「Plaits」" in favorites)
        // « Ghost bass »: the label itself says what the chip does, the bass shown faintly.
        assertTrue(tr("Basse en fantôme"), "薄く" in tr("Basse en fantôme"))
    }

    // REV-L1225: no empty band under the sheet's last line, nor between what scrolls and the pinned buttons.
    @Test
    fun noEmptyBandUnderTheSheetsButtons() {
        show(loop)
        val dp = compose.density.density
        val sheet = bounds("share_sheet"); val files = bounds("share_my_exports")
        val under = (sheet.bottom - files.bottom) / dp
        println("REV-L1225 sheet=$sheet files=$files go=${bounds("share_go")} under=$under dp")
        assertTrue("$under dp empty under « Mes fichiers »", under <= 24f)
        val between = (files.top - bounds("share_go").bottom) / dp
        assertTrue("$between dp between « Partager » and « Mes fichiers »", between <= 24f)
    }

    /** CMA-76: looked at whole (screenshots/rep_partage, not committed): nothing stands in the top left corner. */
    @OptIn(com.github.takahirom.roborazzi.ExperimentalRoborazziApi::class)
    private fun shoot(name: String) = com.github.takahirom.roborazzi.captureScreenRoboImage("build/rep_partage/$name.png")

    @Test fun capturePage() { show(loop, page = true); shoot("page") }
    @Test fun captureSheet() { show(loop); shoot("sheet") }
    @Test fun captureSong() { show(song.copy(target = TargetPick(TargetChoice.CLUB))); shoot("song") }
    @Test fun captureSongPage() { show(song, page = true); shoot("song_page") }
}
