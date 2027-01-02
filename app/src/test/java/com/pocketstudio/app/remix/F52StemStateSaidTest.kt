package com.pocketstudio.app.remix

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.pocketstudio.separation.Demucs
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * Lot F52, DIALOG-54 (tour 4, Remix from home in Spanish): « Batería, Bajo, Resto, Voz » were read as four bare
 * names; with TalkBack nobody heard which parts played and which were muted. Each part says « Active » or « Coupée ».
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w392dp-h852dp")
class F52StemStateSaidTest {
    @get:Rule
    val compose = createComposeRule()

    private val song = StemSet(File("/tmp/stems/f52"), "Ma chanson", 40.0, 1L, SongInfo(bpm = 120.0, root = 9, minor = true))

    @Test
    fun eachPartSaysWhetherItPlaysOrIsMuted() {
        val on = listOf(true, false, true, false)
        compose.setContent {
            PocketStudioTheme {
                RemixScreen(RemixUi(true, SeparationState.Idle, listOf(song), preview = StemPreview(song.id, on, playing = true), home = true), RemixActions())
            }
        }
        Demucs.STEMS.forEachIndexed { i, stem ->
            val node = compose.onNodeWithTag("stem_${song.id}_$stem").fetchSemanticsNode()
            assertEquals("$stem: its state is said", if (on[i]) "Active" else "Coupée", node.config.getOrNull(SemanticsProperties.StateDescription))
            assertEquals("$stem: a switch, for TalkBack", Role.Switch, node.config.getOrNull(SemanticsProperties.Role))
        }
    }
}
