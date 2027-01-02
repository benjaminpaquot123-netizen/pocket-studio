package com.pocketstudio.app.export

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.ExportFade
import com.pocketstudio.app.rhythm.ExportWhat
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.OfflineExport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/**
 * Lot C04 (SEA-54): « Quand j'exporte une boucle d'une mesure, elle est prête en quelques secondes. »
 * A 1-bar loop (2 s at 120 BPM) was rendered with the song's 10 s tail: six times the audio asked
 * for. A loop's tail now rings for one loop length at most; the song keeps its 10 s.
 */
@RunWith(RobolectricTestRunner::class)
class C04LoopExportQuickTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { it.toggleHit(0, 0) }
    }

    private fun RhythmViewModel.idle() = shadowOf(Looper.getMainLooper()).idle()

    @Test
    fun aOneBarLoopRendersAtMostTwiceItsLength() {
        val vm = vm()
        vm.setExportWhat(ExportWhat.Loop)
        vm.setExportFade(ExportFade.None)
        vm.setExportBars(1)
        vm.idle()
        val p = vm.project.value
        val bar = OfflineExport.framesFor(1, p.tempoBpm, p.beatsPerBar)
        val span = vm.nextExportSpan()
        assertEquals(bar, span.frames)
        assertTrue("tail ${span.tailFrames} > one bar $bar", span.tailFrames <= bar)
        assertTrue(span.frames + span.tailFrames <= 2 * bar)
    }

    @Test
    fun theSongKeepsItsLongTail() {
        val vm = vm()
        vm.addSongPart(0)
        vm.setExportWhat(ExportWhat.Song)
        vm.setExportFade(ExportFade.None)
        vm.idle()
        assertEquals(ExportSpan.MAX_TAIL_FRAMES, vm.nextExportSpan().tailFrames)
    }
}
