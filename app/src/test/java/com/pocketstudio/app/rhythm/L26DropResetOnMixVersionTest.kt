package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * L26, REV-147 m13: the live Drop target's « settled » estimate was forgotten only with another project, not when
 * the song's mix version changed: the live level stayed on the old mix's music. Now a new mix version starts it over.
 */
@RunWith(RobolectricTestRunner::class)
class L26DropResetOnMixVersionTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun anotherMixVersionStartsTheLiveEstimateOverOnce() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.syncEngine()
        val before = vm.loudnessResetsForTest
        val other = if (vm.project.value.mixVersion == Project.MIX_V5) Project.MIX_V4 else Project.MIX_V5
        vm.session.edit { it.copy(mixVersion = other) }
        vm.syncEngine()
        assertEquals("a new mix version: the estimate starts over", before + 1, vm.loudnessResetsForTest)
        vm.syncEngine()
        assertEquals("the same mix version sent again: kept", before + 1, vm.loudnessResetsForTest)
    }
}
