package com.pocketstudio.app.remix

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.projects.projectCatalog
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.Remix
import com.pocketstudio.separation.Demucs
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * REV-75 (L23): « StemStore ne relit pas tous les projets et n'a pas de repère périmé. »
 * REV-52 (L23, its StemStore part): « Le Remix permet plus d'un repère. »
 */
@RunWith(RobolectricTestRunner::class)
class StemStorePinsTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val pinFile get() = File(app.filesDir, "stems-pinned.txt")

    @After
    fun clean() {
        listOf("stems", "projects", "projects-trash").forEach { File(app.filesDir, it).deleteRecursively() }
        pinFile.delete()
    }

    private fun separated(key: String): StemSet {
        val dir = StemStore.dirFor(app, key).apply { mkdirs() }
        Demucs.STEMS.forEach { File(dir, "$it.wav").writeText("pcm") }
        Thread.sleep(3)
        return StemStore.commit(dir, "Chanson $key", 60.0, SongInfo())
    }

    @Test
    fun aPinLeftBehindLongAgoNoLongerBlocksTheDeletion() {
        val set = separated("old")
        pinFile.writeText(set.id)  // left by a project opened two days ago, then never cleared
        pinFile.setLastModified(System.currentTimeMillis() - 48 * 3_600_000L)
        assertTrue("a pin two days old still refuses the deletion, in silence", StemStore.delete(app, set))
        assertFalse(set.dir.exists())
    }

    @Test
    fun aFreshPinStillKeepsTheSet() {
        val set = separated("fresh")
        StemStore.pin(app, set.id)
        assertFalse("the open project's song was deleted", StemStore.delete(app, set))
    }

    @Test
    fun twoProjectsOpenedOneAfterTheOtherKeepBothSongs() {
        val first = separated("a")
        val second = separated("b")
        StemStore.pin(app, first.id)  // a project, maybe not saved yet
        StemStore.pin(app, second.id)  // then another one
        assertFalse("the first project's song lost its pin when the second came", StemStore.delete(app, first))
        assertFalse(StemStore.delete(app, second))
    }

    @Test
    fun theProjectsAreReadAgainOnlyWhenOneChanged() {
        val set = separated("s")
        val id = projectCatalog(app).create(Project(name = "Mon remix", remix = Remix(setId = set.id)))
        assertEquals(listOf("Mon remix"), StemStore.list(app).single().usedBy)
        // Same size and date: nothing was saved. A full read would show the new name, the kept answer does not.
        val main = File(File(app.filesDir, "projects/$id"), ProjectStore.MAIN)
        val date = main.lastModified()
        main.writeText(main.readText().replace("Mon remix", "Ton remix"))
        main.setLastModified(date)
        assertEquals("every project was read in full again though none changed", listOf("Mon remix"), StemStore.list(app).single().usedBy)
        // A real save (a new date) is seen.
        main.setLastModified(date + 2_000)
        assertEquals(listOf("Ton remix"), StemStore.list(app).single().usedBy)
    }
}
