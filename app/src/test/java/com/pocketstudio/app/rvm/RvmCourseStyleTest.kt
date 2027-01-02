package com.pocketstudio.app.rvm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** LOT-CAPTURES-5: the course style has a production reader (the share sheet's), not only a « ForTest » one. */
@RunWith(RobolectricTestRunner::class)
class RvmCourseStyleTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun theCourseStyleIsReadByItsProductionName() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        assertNull(vm.courseStyleNow)
        vm.setCourseStyle("jungle")
        assertEquals("jungle", vm.courseStyleNow)
        vm.setCourseStyle(null)
        assertNull(vm.courseStyleNow)
    }
}
