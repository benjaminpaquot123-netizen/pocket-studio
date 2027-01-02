package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.record.TakeSource
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** C18T-89 (C18-rythme-242): « Ramener » an older version of the song while a take runs. */
@RunWith(RobolectricTestRunner::class)
class C18t89VersionDuringTakeTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun withAVersion(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.playingForTest = true
        vm.session.edit { p ->
            val drums = DrumPattern(steps = 16)
            val old = p.copy(drums = drums.toggle(1, 4), scenes = listOf(Scene("A"), Scene("B")), song = listOf(SongPart(0, 1), SongPart(1, 1)))
                .sanitized().withVersionKept(SongVersion.RESTORE, 1L)
            old.copy(drums = drums).sanitized()
        }
        assertEquals("one version kept aside", 1, vm.project.value.songVersions.size)
        return vm
    }

    /** The sheet closes on « Ramener »: either the version is back, or the app says why it is not. */
    @Test
    fun aVersionAskedForDuringATakeComesBackOrSaysWhy() {
        val vm = withAVersion()
        vm.recordTake(TakeSource.PADS)
        assertTrue("the take runs", vm.recording.value)
        vm.dismissNotice()
        val before = vm.project.value
        com.pocketstudio.app.ui.liveActionsOf(vm).restoreVersion(0)
        assertTrue("nothing back and not a word", vm.project.value != before || vm.notice.value != null)
    }

    /** Control: moving a part during the same take is refused with its reason. */
    @Test
    fun control_movingAPartDuringATakeSaysWhy() {
        val vm = withAVersion()
        vm.recordTake(TakeSource.PADS)
        vm.dismissNotice()
        vm.moveScene(0, 1)
        assertNotNull(vm.notice.value)
    }

    /** Control: with no take, the version comes back. */
    @Test
    fun control_withNoTakeTheVersionComesBack() {
        val vm = withAVersion()
        com.pocketstudio.app.ui.liveActionsOf(vm).restoreVersion(0)
        assertEquals(setOf(4), vm.project.value.drums.lanes[1].hits.keys)
    }
}
