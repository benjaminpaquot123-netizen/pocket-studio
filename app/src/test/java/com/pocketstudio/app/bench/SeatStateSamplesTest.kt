package com.pocketstudio.app.bench

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.SeatState
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Lot BANC-COMPO-2 (B6, « La copie d'état rejoue avec tous ses sons. »): a seat's state copy (etat/projects/<id>/)
 * holds the project's own sounds (samples/, the recordings and imported pads included), not only its project.json:
 * the copy opened again plays with every sound.
 */
@RunWith(RobolectricTestRunner::class)
class SeatStateSamplesTest {
    private val app = ApplicationProvider.getApplicationContext<Application>()

    @Test
    fun theStateCopyKeepsEveryProjectSound() {
        val store = ProjectStore(File(app.filesDir, "projects"))
        store.save("p1", Project(name = "Avec sons"))
        val samples = File(store.folder("p1"), "samples").apply { mkdirs() }
        val pad = byteArrayOf(1, 2, 3, 4)
        val take = ByteArray(4096) { (it % 251).toByte() }
        File(samples, "pad.wav").writeBytes(pad)
        File(samples, "takes/prise-1.wav").apply { parentFile!!.mkdirs() }.writeBytes(take)

        val seat = File(app.cacheDir, "seat-b6").apply { deleteRecursively(); mkdirs() }
        SeatState.save(app, null, seat, emptyList())

        val copy = File(seat, "etat/projects/p1")
        assertTrue("the project file is copied", File(copy, ProjectStore.MAIN).isFile)
        assertArrayEquals("a pad's sound is copied", pad, File(copy, "samples/pad.wav").readBytes())
        assertArrayEquals("a sound in a sub-folder is copied", take, File(copy, "samples/takes/prise-1.wav").readBytes())
    }
}
