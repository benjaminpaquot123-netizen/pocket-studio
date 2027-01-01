package com.pocketstudio.app.mixer

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.app.export.ExportOptions
import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.stemSkips
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.Mixer
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Lot P-55, the Mix.
 * S-16-3: « Dans un remix, je touche « Volume général » dans « Ce qui joue » : j'arrive sur le volume, pas sur les effets. »
 * S-mix-2: « « Tu recevras… » nomme aussi les fichiers de réverbe et d'écho, et « Qui joue où » ne cite pas une piste qu'on n'entend pas. »
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp")
class P55MixTest {
    @get:Rule
    val compose = createComposeRule()

    private val beat = Project(drums = DrumPattern(steps = 16).toggle(0, 0)).sanitized()

    private fun withChannel(p: Project, ch: Int, change: (com.pocketstudio.model.Channel) -> com.pocketstudio.model.Channel) =
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> if (i == ch) change(c) else c }))

    @Test
    fun generalVolumeInWhatPlaysShowsTheVolumeOfARemix() {
        val master = Mixer.sanitizeInserts(listOf(Insert.of(EffectType.CHORUS)))
        val p = beat.copy(mixer = beat.mixer.copy(masterDb = -3f))
        val row = whatPlaysGroups(p, null, emptyList()).flatMap { it.rows }.first { it.tag == "act_trim" }
        var focus by mutableStateOf<Where?>(null)
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.fillMaxSize()) {
                    MixerScreen(
                        p.mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(), master = master, masterDb = -3f,
                        songTracks = { Box(Modifier.fillMaxWidth().height(1200.dp)) }, focus = focus,
                    )
                }
            }
        }
        compose.waitForIdle()
        focus = row.where
        compose.waitForIdle()
        compose.onNodeWithTag("master_gain").assertIsDisplayed()
    }

    private fun shown(): String = compose.onAllNodes(SemanticsMatcher("text") { true }, useUnmergedTree = true).fetchSemanticsNodes()
        .flatMap { it.config.getOrNull(SemanticsProperties.Text).orEmpty() }.joinToString("\n") { it.text }

    private fun mix(p: Project, dry: Boolean) = compose.setContent {
        PocketStudioTheme {
            MixerScreen(
                p.mixer.channels, { FloatArray(NativeEngine.METERS) }, MixerActions(),
                export = ExportUi(what = ExportWhat.Stems, pro = ExportOptions(stemsDry = dry)),
                stemSkips = stemSkips(p, false, mapOf(0 to "Ma batterie")), hasSong = false,
            )
        }
    }

    private val sending = withChannel(beat, 0) { it.copy(sends = listOf(0.5f, 0.5f)) }
}
