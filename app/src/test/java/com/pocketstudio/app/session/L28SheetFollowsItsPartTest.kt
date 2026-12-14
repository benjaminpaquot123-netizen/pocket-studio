package com.pocketstudio.app.session

import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.renameScene
import org.junit.Assert.assertEquals
import org.junit.Test

/** Lot L28, fresh review: after « Montée avant » the sheet stays on the part it was opened on, not the build-up. */
class L28SheetFollowsItsPartTest {
    private fun song(): Project {
        val p = Project().sanitized().renameScene(0, "A").copySceneTo(1).renameScene(1, "B")
        return p.copy(song = listOf(SongPart(0, 1, bars = 16), SongPart(1, 4)))
    }

    @Test
    fun theSheetFollowsItsPartPastTheBuildUp() {
        val p = song()
        assertEquals("the build-up goes before: the part is one place on", 2, PartIntent.BuildUp(8).sheetIndexAfter(p, 1))
        assertEquals("anything else leaves it where it is", 1, PartIntent.FadeIn.sheetIndexAfter(p, 1))
        assertEquals("no project: no move", 1, PartIntent.BuildUp(8).sheetIndexAfter(null, 1))
    }
}
