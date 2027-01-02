package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.pocketstudio.app.instruments.RealInstrumentsUi
import com.pocketstudio.app.library.IndexState
import com.pocketstudio.app.library.PacksUi
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.model.Freeze
import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot 81's remainder: a frozen track refuses the real instrument, so its pack is not downloaded for nothing. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18t57aFrozenInstrumentTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val entry = MultiInstruments.KNOWN.first { it.pack == MultiInstruments.PIANO_SALAMANDER }
    private lateinit var library: SoundLibraryViewModel
    private var closed = 0

    @After fun end() {
        if (::library.isInitialized) library.cancelDownload(entry.pack)
        h.finish()
    }

    /** The instrument picked on a track, [frozen] or not; the packs being downloaded right after. */
    private fun pick(frozen: Boolean): Set<String> {
        library = SoundLibraryViewModel(h.app)
        var ui: RealInstrumentsUi? = null
        val vm = com.pocketstudio.app.rhythm.RhythmViewModel(h.app)
        vm.addTrack()
        val id = vm.project.value.tracks.last().id
        vm.session.edit { p ->
            val q = p.copy(song = listOf(SongPart(0))).withTrack(p.track(id).copy(notes = NoteClip(notes = listOf(Note(0, 24, 60)))))
            if (frozen) Freeze.frozen(q, id, "a.wav", 4.0, "❄ Lead")!! else q
        }
        compose.setContent { ui = realInstrumentsUi(vm, library, id) { closed++ } }
        compose.waitForIdle()
        @Suppress("UNCHECKED_CAST")
        val packs = SoundLibraryViewModel::class.java.getDeclaredField("_packs").apply { isAccessible = true }.get(library) as MutableStateFlow<PacksUi>
        // The address leads nowhere: nothing is fetched from the network. (Said and picked in one go: the catalogue asked
        // for on opening cannot come in between.)
        val catalogue = PacksUi(IndexState.Ready(PackIndex(listOf(PackEntry(entry.pack, "Piano", "rien.zip", "a".repeat(64), 1_500_000, 12, release = "c18t57a-rien")))))
        var now = emptySet<String>()
        compose.runOnUiThread { packs.value = catalogue; ui!!.pick(entry); now = packs.value.downloading.keys }
        val t = vm.project.value.track(id)
        if (frozen) assertNotEquals("the frozen track refuses", InstrumentTrack.ENGINE_MULTI, t.engine)
        else assertEquals("the track takes it", entry.pack, t.multi.pack)
        return now
    }

    @Test
    fun aFrozenTrackThatRefusesDownloadsNothing() {
        assertEquals("nothing is downloaded", emptySet<String>(), pick(frozen = true))
        assertEquals("the sheet leaves the refusal in view", 1, closed)
    }

    @Test
    fun controlATrackThatTakesItDownloadsItsPack() = assertTrue(entry.pack in pick(frozen = false))
}
