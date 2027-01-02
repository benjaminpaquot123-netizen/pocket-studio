package com.pocketstudio.app.synth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.ui.PocketStudioTheme
import com.pocketstudio.ui.UiScaled
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Tour 14, N29 (seat lotA/c #148, tablet): a track lit from elsewhere (the tutorial creates it) is brought into the
 * row's view with its « ♪ Son » button, not cut at the edge (« Sou→ »).
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class T14Tuto3SoundWholeTest {
    @get:Rule
    val compose = createComposeRule()

    @After
    fun french() { I18n.lang = Lang.FR }

    private fun node(tag: String): SemanticsNode? =
        compose.onAllNodesWithTag(tag, useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false).firstOrNull()

    @Test
    fun litTrackShowsItsSoundButtonWhole() {
        val tracks = (0..5).map { InstrumentTrack(it, listOf("Mélodie", "Basse", "Nappe", "Accords", "Lead", "Arpège")[it]) }
        var lang by mutableStateOf(Lang.EN)
        var selected by mutableStateOf(0)
        compose.setContent {
            key(lang) {
                I18n.lang = lang
                PocketStudioTheme {
                    com.pocketstudio.app.ui.SonsHeader(
                        com.pocketstudio.app.ui.AppTab.Synthe,
                        TracksUi(tracks, selected, changeSound = { }, effects = { }, addKind = { _, _ -> }, simple = false),
                        go = { }, audioTracks = 0, simple = false,
                    )
                }
            }
        }
        val faults = mutableListOf<String>()
        listOf(Lang.EN, Lang.FR, Lang.AR, Lang.DE).forEach { l ->
            listOf(0, 5, 2, 5).forEach { s ->
                compose.runOnIdle { lang = l; selected = s }
                compose.waitForIdle()
                compose.mainClock.advanceTimeBy(2_000)
                compose.waitForIdle()
                val sound = node("track_sound_$s") ?: run { faults += "$l/$s: no Son button"; return@forEach }
                val shown = sound.boundsInRoot
                val bar = node("track_bar")!!.boundsInRoot
                if (shown.width < sound.size.width - 1f || shown.right > bar.right + 1f || shown.left < bar.left - 1f) {
                    faults += "$l, track $s lit: « Son » shown ${shown.width} of ${sound.size.width} px ($shown in $bar)"
                }
            }
        }
        assertTrue(faults.joinToString("\n"), faults.isEmpty())
    }
}
