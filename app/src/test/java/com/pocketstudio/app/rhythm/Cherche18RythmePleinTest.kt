package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.model.SongPart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** CHERCHE-18, zone « rythme »: a 17th setting recorded, and a piece of a remix song moved before the first beat. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmePleinTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun open(p: Project): RhythmViewModel {
        val id = "plein-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        val until = System.currentTimeMillis() + 10_000
        while (vm.project.value.name != id) {
            assertTrue("the project never opened", System.currentTimeMillis() < until)
            shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5)
        }
        return vm
    }

    private fun recordOneMore(curves: Int): RhythmViewModel {
        val targets = (0 until 8).flatMap { ch -> listOf(AutoTarget(AutoTarget.SEND, ch, 0), AutoTarget(AutoTarget.SEND, ch, 1)) }
        val vm = open(Project(automation = targets.take(curves).map { AutomationLane(it, values = List(16) { 0.2f }) }))
        assertEquals(curves, vm.project.value.automation.size)
        vm.recordGesture(AutoTarget.macro(0, 0), 0.7f, 3, -1)
        return vm
    }

    @Test
    fun control_theSixteenthSettingIsRecorded() = assertEquals(16, recordOneMore(15).project.value.automation.size)

    @Test
    fun aSeventeenthSettingNotRecordedIsSaid() = assertNotNull("not recorded, and nothing said", recordOneMore(16).notice.value)

    private fun moved(times: Int): Pair<List<Double>, Double> {
        val vm = open(
            Project(tempoBpm = 120.0, song = listOf(SongPart(0, 40)), remix = Remix(setId = "s", name = "Chanson", songBpm = 120.0, firstBeat = 0.3, seconds = 64.0, placed = true)),
        )
        vm.cutStemAt(3, 16)
        val ats = mutableListOf(vm.project.value.remix.stems[3].clips.orEmpty().maxOf { it.at })
        for (i in 0 until times) {
            vm.moveStemPieceAt(3, if (i == 0) 16 else 0, -1)
            // The piece moved is the last one: the one heard where it lands.
            ats += vm.project.value.remix.stems[3].clips.orEmpty().last().at
        }
        return ats to 2.0
    }

    @Test
    fun control_aPieceMovesAWholeBarEarlier() = moved(1).let { (at, bar) -> assertEquals("$at", bar, at[0] - at[1], 0.001) }

    @Test
    fun aPieceNeverMovesByAFractionOfABar() = moved(2).let { (at, bar) ->
        val by = at[1] - at[2]
        assertTrue("moved by $by s, a bar lasts $bar s: $at", by < 0.001 || kotlin.math.abs(by - bar) < 0.001)
    }
}
