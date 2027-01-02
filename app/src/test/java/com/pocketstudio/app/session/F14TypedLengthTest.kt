package com.pocketstudio.app.session

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * F14, DIALOG-37 (tour 3 E a, screen 81): « Quand je change la longueur d'une partie, le champ fait la même chose pour
 * chaque partie et rien n'apparaît sans explication. » A 8 gave « × 8 » only, B 64 a block of its own and a part
 * « C · B + » came. Replay: the bars typed on two parts of a 1-bar scene, the rows said the same way, nothing new.
 */
@RunWith(RobolectricTestRunner::class)
class F14TypedLengthTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun theBarsTypedDoTheSameOnEveryPartAndAddNothing() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.toggleHit(0, 0) }
        vm.addSongPart(0)
        vm.newSongPart(copy = true)
        var p = vm.project.value
        assertEquals(2, p.song.size)
        val scenesBefore = p.allScenes.map { it.label }
        val songBefore = p.song.map { it.scene }
        for ((i, bars) in listOf(0 to 8, 1 to 64)) {
            val before = p
            p = PartIntent.Bars(bars).applyTo(before, i)
            val ui = partSheetUi(p, i)!!
            assertEquals("the sheet of part $i says what was typed", bars, ui.bars)
            val row = partLengthWords(p.song[i], ui.bars)
            assertTrue("part $i's row starts with its bars: $row", row.startsWith("$bars\u00A0mes."))
            assertEquals("the done line names a length", PartIntent.Bars(bars).doneText(ui.title), PartIntent.Bars(bars).saidIn(before, i, ui))
        }
        assertEquals("no part comes", songBefore, p.song.map { it.scene })
        assertEquals("no scene comes", scenesBefore, p.allScenes.map { it.label })
    }
}
