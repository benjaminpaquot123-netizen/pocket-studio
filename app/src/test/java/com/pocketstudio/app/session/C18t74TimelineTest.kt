package com.pocketstudio.app.session

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.StemClip
import com.pocketstudio.model.remixStemSpans
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** C18-rythme-200: « a bar earlier » is only offered to a piece with a whole bar before it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class C18t74TimelineTest {
    @get:Rule
    val compose = createComposeRule()

    /** The menu of the song's bass, whose only piece starts at second [at] (a bar lasts 2 s), held on the third bar. */
    private fun menu(at: Double) {
        val base = Remix(setId = "s", name = "Chanson", songBpm = 120.0, seconds = 64.0, placed = true)
        val p = Project(tempoBpm = 120.0, song = listOf(SongPart(0, 8)), remix = base.withStem(1) { it.copy(clips = listOf(StemClip(at, 0.0, 30.0))) }).sanitized()
        val row = TimelineRow(Remix.stemKey(1), "Basse", Color.Blue, spans = p.remixStemSpans(1, 64.0))
        compose.setContent {
            PocketStudioTheme { TimelineScreen(TimelineUi(p, listOf(row)), TimelineActions(), barDp = 40.dp, embedded = true, expand = {}) }
        }
        compose.onNodeWithTag("timeline_grid").performTouchInput { longClick(Offset(300f, 20f)) }
        compose.waitForIdle()
    }

    @Test
    fun aPieceWithoutABarBeforeItCannotGoEarlier() {
        menu(at = 1.0)
        compose.onNodeWithTag("tl_stem_earlier").assertIsNotEnabled()
        compose.onNodeWithTag("tl_stem_later").assertIsEnabled()
    }

    @Test
    fun control_aPieceWithABarBeforeItCan() {
        menu(at = 2.0)
        compose.onNodeWithTag("tl_stem_earlier").assertIsEnabled()
    }
}
