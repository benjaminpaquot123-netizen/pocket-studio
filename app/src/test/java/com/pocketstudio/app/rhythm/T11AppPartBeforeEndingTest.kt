package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.PartIntents
import com.pocketstudio.model.songBars
import com.pocketstudio.model.songStepOf
import com.pocketstudio.model.sceneLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * Tour 11, G4 (seat Ad, gesture 44, screens 76/78): « Une partie ajoutée se place avant la Fin et s'entend (le master
 * ne tombe pas à 0). » F, G, H went after « Ende », under the final fade.
 */
@RunWith(RobolectricTestRunner::class)
class T11AppPartBeforeEndingTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun songWithEnding(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.toggleHit(0, 0)
        vm.newSongPart(copy = true)
        vm.newSongPart(copy = true)
        vm.partIntent(1, PartIntent.Ending)
        val p = vm.project.value
        assertEquals(PartIntents.ENDING_LABEL, p.sceneLabel(p.song.last().scene))
        return vm
    }

    private fun assertPlaysBeforeTheEnding(vm: RhythmViewModel, parts: Int) {
        val p = vm.project.value
        assertEquals(parts, p.song.size)
        assertEquals("the ending stays last: ${p.song.map { p.sceneLabel(it.scene) }}", PartIntents.ENDING_LABEL, p.sceneLabel(p.song.last().scene))
        val added = p.song.lastIndex - 1
        val master = p.automation.single { it.target == AutoTarget.masterVolume() }
        val step = p.songStepOf(added)
        val level = master.songValueAtStep(step, p.songBars + 1, p.stepsPerBar) ?: 1f
        assertTrue("the added part plays at the mix's level, not under the fade ($level)", level > 0.9f)
    }

    @Test
    fun aNewPartGoesBeforeTheEnding() {
        val vm = songWithEnding()
        val n = vm.project.value.song.size
        vm.newSongPart(copy = true)
        assertPlaysBeforeTheEnding(vm, n + 1)
    }

    @Test
    fun aPartAddedFromTheListGoesBeforeTheEndingToo() {
        val vm = songWithEnding()
        val n = vm.project.value.song.size
        vm.addSongPart(vm.project.value.song[0].scene)
        assertPlaysBeforeTheEnding(vm, n + 1)
    }
}
