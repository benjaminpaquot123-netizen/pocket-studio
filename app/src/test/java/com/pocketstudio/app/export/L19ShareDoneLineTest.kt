package com.pocketstudio.app.export

import com.pocketstudio.app.rhythm.ExportUi
import com.pocketstudio.model.Project
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Lot L19, LOT-COMPO-SORTIE-3: the sheet's end line names the sound made, never the .txt report beside it,
 * and says nothing once the song has changed since that export (the files are no longer what is heard).
 */
class L19ShareDoneLineTest {
    private val project = Project()
    private val made = ExportUi(
        files = listOf(File("Ma chanson.wav"), File("Ma chanson-rapport.txt")),
        madeFrom = ExportUi.madeHash(project),
    )

    @Test
    fun theLineNamesTheSoundNotTheReport() {
        val line = shareDoneLine(made, project)
        assertNotNull(line)
        assertTrue(line!!, line.contains("Ma chanson.wav"))
        assertFalse("no report named: $line", line.contains(".txt"))
    }

    @Test
    fun aSongChangedSinceSaysNothing() {
        val changed = project.copy(tempoBpm = project.tempoBpm + 7)
        assertTrue(made.staleFor(changed))
        assertNull("the files are not this song any more", shareDoneLine(made, changed))
    }
}
