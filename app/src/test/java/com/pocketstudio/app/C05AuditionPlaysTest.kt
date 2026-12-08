package com.pocketstudio.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** DIALOG-05: holding an ambience with the song stopped plays it while held, then stops again. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C05AuditionPlaysTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun holdingAnAmbienceWhileStoppedPlaysUntilLetGo() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        assertFalse(vm.transport.value.playing)
        vm.auditionFx(2, "cathedral")
        assertTrue("held: the song plays so the ambience is heard", vm.transport.value.playing)
        vm.auditionFx(2, null)
        assertFalse("let go: back to stopped", vm.transport.value.playing)
    }

    @Test
    fun holdingAnAmbienceWhilePlayingKeepsPlaying() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.togglePlay()
        assertTrue(vm.transport.value.playing)
        vm.auditionFx(2, "cathedral")
        vm.auditionFx(2, null)
        assertTrue("already playing: letting go does not stop the song", vm.transport.value.playing)
        vm.togglePlay()
    }
}
