package com.pocketstudio.app.export

import android.net.Uri
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.concurrent.atomic.AtomicInteger

/**
 * Lot F09, SEA-65 (seat tour-5 C d #83): « Mes fichiers » opened just after an export read the phone's list once, before
 * Android had indexed the new file: « vide » and it stayed so. The list is read again while the window is open.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class F09MyFilesTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aFileIndexedJustAfterOpeningShowsUp() {
        val reads = AtomicInteger()
        val file = MyExport("Beat-1.m4a", Uri.parse("content://media/1"), 900_000, 1_794_046_502, null)
        compose.setContent { PocketStudioTheme { MyExportsDialog(read = { if (reads.incrementAndGet() == 1) emptyList() else listOf(file) }) {} } }
        compose.waitUntil(5_000) { compose.onAllNodesWithTag("my_exports_empty").fetchSemanticsNodes().isNotEmpty() }
        compose.waitUntil(10_000) { compose.onAllNodesWithTag("my_export").fetchSemanticsNodes().isNotEmpty() }
    }
}
