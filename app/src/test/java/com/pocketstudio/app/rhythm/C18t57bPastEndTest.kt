package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** V1-037: « La chanson dépasse la fin du morceau » goes once the song is cut or the piece lengthened. */
@RunWith(RobolectricTestRunner::class)
class C18t57bPastEndTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun idle() = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))

    /** Two parts of a bar (4 s in all) and a song of 10 s, said to go past the end. */
    private fun said(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        idle()
        vm.session.edit { p ->
            p.copy(drums = p.drums.toggle(0, 0)).switchScene(1).let { it.copy(drums = it.drums.toggle(0, 4)) }.switchScene(0)
                .copy(song = listOf(SongPart(0), SongPart(1)), tempoBpm = 120.0, remix = Remix(setId = "absent", name = "Boys", songBpm = 120.0, seconds = 10.0, placed = true))
        }
        vm.sayRemixPastEnd()
        idle()
        assertNotNull("the song goes past the end", vm.notice.value)
        return vm
    }

    @Test
    fun theSongCutTheMessageGoes() {
        val vm = said()
        vm.cutRemixAtSongEnd()
        assertEquals("nothing goes past the end any more", 0, vm.remixPastEnd())
        assertNull("the song is cut, « La chanson dépasse » stays", vm.notice.value)
    }

    @Test
    fun thePieceLengthenedTheMessageGoes() {
        val vm = said()
        vm.lengthenSongForRemix()
        assertEquals(0, vm.remixPastEnd())
        assertNull("the piece is long enough, « La chanson dépasse » stays", vm.notice.value)
    }

    /** The song started further on (its last 2 s): it ends in time too. */
    @Test
    fun theSongStartedFurtherOnTheMessageGoes() {
        val vm = said()
        vm.setRemixStartBar(4)
        assertEquals(0, vm.remixPastEnd())
        assertNull("the song ends in time, « La chanson dépasse » stays", vm.notice.value)
    }

    /** The song (its last 2 s) brought back from the piece's end to its start. */
    @Test
    fun theSongPlacedEarlierTheMessageGoes() {
        val vm = said()
        vm.setRemixAt(24)
        vm.setRemixStartBar(4)
        assertNotNull("2 s from the third second still go past the end", vm.notice.value)
        vm.setRemixAt(0)
        assertEquals(0, vm.remixPastEnd())
        assertNull("the song ends in time, « La chanson dépasse » stays", vm.notice.value)
    }

    /** The piece made longer in the Structure, then taken back: only what the song does now counts. */
    @Test
    fun aPartAddedInTheStructureTheMessageGoes() {
        val vm = said()
        vm.session.edit { it.copy(song = it.song + List(6) { SongPart(0) }) }
        idle()
        assertEquals(0, vm.remixPastEnd())
        assertNull("the piece is long enough, « La chanson dépasse » stays", vm.notice.value)
    }

    /** A part added that is too short: the song still goes past the end, the message stays. */
    @Test
    fun aPieceStillTooShortKeepsTheMessage() {
        val vm = said()
        vm.session.edit { it.copy(song = it.song + SongPart(0)) }
        idle()
        assertNotNull("the song still goes past the end", vm.notice.value)
    }

    /** « Annuler » that brings the song back in time. */
    @Test
    fun theSongBroughtBackByUndoTheMessageGoes() {
        val vm = said()
        vm.dismissNotice()
        vm.setRemixStartBar(4)
        vm.session.edit { it.copy(remix = it.remix.copy(startBar = 0)) }
        vm.sayRemixPastEnd()
        idle()
        assertNotNull(vm.notice.value)
        vm.undo()
        idle()
        assertEquals(0, vm.remixPastEnd())
        assertNull("the song ends in time again, « La chanson dépasse » stays", vm.notice.value)
    }

    /** Another message on screen is not taken away. */
    @Test
    fun anotherMessageStays() {
        val vm = said()
        vm._notice.value = "Autre"
        vm.cutRemixAtSongEnd()
        assertEquals("Autre", vm.notice.value)
    }
}
