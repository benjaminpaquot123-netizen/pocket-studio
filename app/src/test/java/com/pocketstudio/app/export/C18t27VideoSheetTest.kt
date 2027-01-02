package com.pocketstudio.app.export

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import com.pocketstudio.app.export.video.VideoSheetActions
import com.pocketstudio.app.export.video.VideoSheetContent
import com.pocketstudio.app.export.video.VideoSheetUi
import com.pocketstudio.app.export.video.videoPartLabels
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-27: « Vidéo pour les réseaux » and the videos of « Mes fichiers » (V1-193, V1-217, V1-222). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class C18t27VideoSheetTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun shoot(shot: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/c18t27/$shot.png")
    }

    // ---- V1-217 « Je choisis « 15 s autour du refrain » : la partie choisie reste allumée et visible dans la rangée. »

    @Test
    fun theChosenPartIsInSightInItsRow() {
        val parts = listOf("Intro", "Couplet", "Refrain", "Couplet", "Pont", "Refrain", "Fin").mapIndexed { i, n -> "${i + 1}. $n" }
        var ui by mutableStateOf(VideoSheetUi(part = "Refrain", seconds = 30.0, parts = parts, chosen = 5))
        compose.setContent { PocketStudioTheme { VideoSheetContent(ui, VideoSheetActions()) } }
        shoot("video-parties")
        chipInSight("6. Refrain")
        ui = ui.copy(length = 15, seconds = 15.0)
        compose.waitForIdle()
        chipInSight("6. Refrain")
        ui = ui.copy(part = "Intro", chosen = 0)
        compose.waitForIdle()
        chipInSight("1. Intro")
    }

    private fun chipInSight(label: String) {
        val chip = compose.onNode(hasText(label)).fetchSemanticsNode()
        assertEquals(true, chip.config.getOrNull(SemanticsProperties.Selected))
        assertTrue("« $label »: ${chip.boundsInRoot.width} px of ${chip.size.width}", chip.boundsInRoot.width >= chip.size.width - 1f)
    }

    // ---- V1-222 « Je choisis la partie à partager : chaque refrain affiche son moment, par exemple « 1:04 ». »

    @Test
    fun eachPartSaysWhenItStarts() {
        val scenes = listOf("Intro", "Couplet", "Refrain").mapIndexed { i, l -> Scene(name = Scene.NAMES[i], drums = DrumPattern().toggle(0, 0), label = l) }
        val p = Project(tempoBpm = 120.0, drums = scenes[0].drums, scenes = scenes,
            song = listOf(SongPart(0, 4), SongPart(1, 8), SongPart(2, 8), SongPart(1, 8), SongPart(2, 8)))
        // One bar lasts 2 s: 0:00, 0:08, 0:24, 0:40, 0:56.
        assertEquals(listOf("1. Intro · 0:00", "2. Couplet · 0:08", "3. Refrain · 0:24", "4. Couplet · 0:40", "5. Refrain · 0:56"), videoPartLabels(p))
    }

    // ---- V1-193 « J'ouvre Mes fichiers : chaque vidéo affiche sa partie et sa durée. »

    class Movies : ContentProvider() {
        override fun onCreate() = true
        override fun query(uri: Uri, p: Array<out String>?, s: String?, a: Array<out String>?, o: String?): Cursor {
            val c = MatrixCursor(p ?: arrayOf())
            if (uri.toString().contains("/video/")) rows.forEachIndexed { i, (name, ms) ->
                c.addRow((p ?: arrayOf()).map<String, Any?> {
                    when (it) {
                        MediaStore.MediaColumns._ID -> i + 1L
                        MediaStore.MediaColumns.DISPLAY_NAME -> name
                        MediaStore.MediaColumns.SIZE -> 2_000_000L
                        MediaStore.MediaColumns.DATE_ADDED -> 1_764_000_000L + i
                        MediaStore.MediaColumns.MIME_TYPE -> "video/mp4"
                        MediaStore.MediaColumns.DURATION -> ms
                        else -> null
                    }
                }.toTypedArray())
            }
            return c
        }
        override fun getType(uri: Uri): String? = null
        override fun insert(uri: Uri, values: ContentValues?): Uri? = null
        override fun delete(uri: Uri, s: String?, a: Array<out String>?) = 0
        override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<out String>?) = 0
    }

    companion object {
        var rows: List<Pair<String, Long?>> = emptyList()
    }

    private fun lines(): List<String> {
        val app = RuntimeEnvironment.getApplication()
        val list = MyExports.list(app)
        compose.setContent { PocketStudioTheme { MyExportsList(list) {} } }
        shoot("mes-videos")
        return compose.onAllNodes(hasTestTag("my_export_detail"), useUnmergedTree = true).fetchSemanticsNodes()
            .map { n -> n.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { it.text }.orEmpty() }
    }

    @Test
    fun aVideoSaysItsPartAndItsLength() {
        Robolectric.setupContentProvider(Movies::class.java, MediaStore.AUTHORITY)
        val app = RuntimeEnvironment.getApplication()
        // The two newest are of one part and one length: versions. The oldest is of another part: not « version d'avant ».
        rows = listOf("House-video-20261108-103000.mp4" to 15_000L, "House-video-20261108-104000.mp4" to null, "House-video-20261108-105000.mp4" to 30_000L)
        MyExports.noteVideo(app, rows[0].first, "3. Refrain", 15.0)
        MyExports.noteVideo(app, rows[1].first, "5. Refrain", 30.0)
        MyExports.noteVideo(app, rows[2].first, "5. Refrain", 30.0)
        val (last, before, other) = lines()
        assertTrue(last, "5. Refrain" in last && "0:30" in last && "dernière version" in last)
        assertTrue(before, "5. Refrain" in before && "0:30" in before && "version d'avant" in before)
        assertTrue(other, "3. Refrain" in other && "0:15" in other && "version" !in other)
    }

    @Test
    fun aVideoMadeBeforeSaysItsLengthAtLeast() {
        Robolectric.setupContentProvider(Movies::class.java, MediaStore.AUTHORITY)
        rows = listOf("Techno-20261108-103000.mp4" to 64_000L)
        val said = lines().single()
        assertTrue(said, "1:04" in said)
    }
}
