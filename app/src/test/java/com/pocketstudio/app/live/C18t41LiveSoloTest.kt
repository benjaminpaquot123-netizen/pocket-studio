package com.pocketstudio.app.live

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-41, C18-live-25: a column Mix silences by a « Solo » put elsewhere is shown muted, and its « Son » gives it back. */
@RunWith(RobolectricTestRunner::class)
class C18t41LiveSoloTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before
    fun fresh() {
        File(app.filesDir, "projects").deleteRecursively()
    }

    @Test
    fun aColumnSilencedByASoloInMixIsShownMuted() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.toggleSolo(1) // the 303's strip
        assertTrue("columns shown cut: ${vm.liveCutElsewhere()}", SongPart.DRUMS in vm.liveCutElsewhere())
        assertTrue("the track in solo is heard", SongPart.ACID !in vm.liveCutElsewhere())
    }

    /** Its speaker touched: heard again, the track in solo too, in one undo step. */
    @Test
    fun theSpeakerOfAColumnSilencedByASoloGivesItBack() {
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.toggleSolo(1)
        vm.toggleLiveMute(SongPart.DRUMS)
        assertEquals("nothing cut any more", emptySet<String>(), vm.liveCutElsewhere() intersect setOf(SongPart.DRUMS, SongPart.ACID))
        assertTrue("said: ${vm.notice.value}", vm.notice.value.orEmpty().contains("coupé dans Mix"))
        vm.undo()
        assertTrue(SongPart.DRUMS in vm.liveCutElsewhere())
    }
}
