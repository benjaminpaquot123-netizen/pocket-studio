package com.pocketstudio.app.export.video

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.export.WavExporter
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

/** C18T-07, fichiers-39: the video's « Partager » once its file is gone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class C18t07VideoPartageTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** The provider keeps the shared folders of the test played before, in another data folder: read again. */
    @Before
    fun foldersReadAgain() {
        (androidx.core.content.FileProvider::class.java.getDeclaredField("sCache").apply { isAccessible = true }.get(null) as MutableMap<*, *>).clear()
    }

    private fun shown(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    /** The sheet of a video already made and shared once, its file [file]. */
    private fun sheetOf(file: File) {
        val video = ViewModelProvider(compose.activity)[VideoExportViewModel::class.java]
        @Suppress("UNCHECKED_CAST")
        val state = VideoExportViewModel::class.java.getDeclaredField("_state").apply { isAccessible = true }.get(video) as MutableStateFlow<VideoExportUi>
        state.value = VideoExportUi(file = file, autoShared = true)
        compose.setContent { PocketStudioTheme { VideoExportRoute(ViewModelProvider(compose.activity)[RhythmViewModel::class.java]) {} } }
        compose.waitForIdle()
        while (shadowOf(app).nextStartedActivity != null) Unit
        compose.onNodeWithTag("video_share").performScrollTo().performClick()
        compose.waitForIdle()
    }

    private fun video(): File = WavExporter.newFile(app, "Video").let { File(it.parentFile, it.nameWithoutExtension + ".mp4") }

    @Test
    fun aVideoGoneIsSaidAndOfferedAgain() {
        sheetOf(video().apply { delete() })
        assertEquals("a share menu opened on a video that is gone", null, shadowOf(app).nextStartedActivity)
        assertTrue("the missing file is not said", shown("file_gone"))
        assertTrue("the video is not offered again", shown("file_gone_again"))
    }

    /** The test's own control: a video still there opens the menu, and nothing is said. */
    @Test
    fun controlAVideoStillThereOpensTheMenu() {
        sheetOf(video().apply { writeBytes(ByteArray(4_096)) })
        assertTrue("no share menu", shadowOf(app).nextStartedActivity != null)
        assertTrue("said gone while it is there", !shown("file_gone"))
    }
}
