package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.allScenes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** Lot F41-B, TUTOB-54 (guard): « Quand je fais une copie de Drop, la nouvelle partie est bien une copie de Drop. » */
@RunWith(RobolectricTestRunner::class)
class F41BCopyOfDropTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun aCopyOfTheDropIsTheDrops() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        // A Groove (one hit), then the Drop (more hits): the richer one is not the one shown at the copy.
        vm.toggleHit(0, 0)
        vm.newSongPart(copy = false)
        val drop = vm.project.value.scene
        for (s in listOf(0, 4, 8, 12)) vm.toggleHit(0, s)
        vm.selectScene(0)
        for (s in listOf(2, 6, 10, 14, 15)) vm.toggleHit(1, s)
        vm.selectScene(drop)
        vm.newSongPart(copy = true)
        val p = vm.project.value
        val copy = p.song.last().scene
        assertNotEquals(drop, copy)
        assertEquals("the copy is not the Drop's", p.allScenes[drop].drums.lanes.map { it.hits.keys }, p.allScenes[copy].drums.lanes.map { it.hits.keys })
    }
}
