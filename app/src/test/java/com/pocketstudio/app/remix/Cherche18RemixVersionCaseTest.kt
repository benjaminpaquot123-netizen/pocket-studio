package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.live.TakeUi
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** CHERCHE-18, zone remix (red test, nothing repaired): « Versions du morceau » › « Remettre », and the passages in the Remix cells. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RemixVersionCaseTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** Bricks « Couplet » and « Refrain » (its Remix cell holds « Passage du refrain »), played by the song, then a Live take. */
    private fun afterALiveTake(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.renameScene(0, "Couplet")
        vm.duplicateScene()
        vm.toggleHit(2, 4)
        vm.renameScene(1, "Refrain")
        vm.selectScene(0)
        listOf(0, 1).forEach(vm::addSongPart)
        vm.session.edit { it.copy(remix = it.remix.withCell(1, RemixCell(1, "b.wav", "Passage du refrain"))) }
        vm.togglePlay()
        vm.takeClockForTest = 5
        vm.togglePerformance()
        vm.takeClockForTest = 16
        vm.tickPerformance()
        vm.launchPad(SongPart.DRUMS, 1)
        vm.liveLaunchedForTest(LiveSlots.DRUMS, 1, 32)
        vm.takeClockForTest = 40
        vm.togglePerformance()
        assertTrue(vm.take.value is TakeUi.Done)
        return vm
    }

    private fun RhythmViewModel.passageIn(label: String): String? {
        val p = project.value
        return p.remix.cell(p.allScenes.indexOfFirst { it.label == label })?.name
    }

    @Test
    fun aVersionPutBackLeavesThePassageOnItsBrick() {
        val vm = afterALiveTake()
        assertEquals("Passage du refrain", vm.passageIn("Refrain"))
        vm.moveScene(1, 0)
        assertEquals("the passage follows its brick", "Passage du refrain", vm.passageIn("Refrain"))
        vm.restoreSongVersion(0)
        assertEquals("the bricks are in their old order", listOf("Couplet", "Refrain"), vm.project.value.allScenes.take(2).map { it.label })
        assertEquals("the passage is now on « Couplet » (${vm.passageIn("Couplet")})", "Passage du refrain", vm.passageIn("Refrain"))
    }

    /** Control: nothing moved since, the passage stays where it was. */
    @Test
    fun aVersionPutBackWithNothingMovedKeepsThePassage() {
        val vm = afterALiveTake()
        vm.restoreSongVersion(0)
        assertEquals("Passage du refrain", vm.passageIn("Refrain"))
    }
}
