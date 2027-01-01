package com.pocketstudio.app.midi

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** REP-GEL, C18-live-114: « Je lance une lettre sans brique : l'appli dit qu'elle est vide. », from a controller's pad. */
@RunWith(RobolectricTestRunner::class)
class RepGelLetterTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() {
        screens.closeAll()
        NativeEngine.sink = null
    }

    private fun opened(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        return screens.open { RhythmViewModel(app) }
    }

    @Test
    fun aLetterWithoutAPartSaysItIsEmpty() {
        val vm = opened()
        assertNull("nothing was launched", rhythmKnobHost(vm).act(ControllerAction.LaunchRow(1)))
        assertEquals("La brique B est vide : touche une de ses cases pour la remplir.", vm.notice.value)
    }

    /** The same letter from the 303's column of the controller. */
    @Test
    fun aCellOfALetterWithoutAPartSaysItToo() {
        val vm = opened()
        assertNull("nothing was launched", rhythmKnobHost(vm).act(ControllerAction.LaunchCell(com.pocketstudio.model.SongPart.ACID, 1)))
        assertEquals("La brique B est vide : touche une de ses cases pour la remplir.", vm.notice.value)
    }

    @Test
    fun control_aLetterWithAPartIsLaunched() {
        assertEquals("Ligne A", rhythmKnobHost(opened()).act(ControllerAction.LaunchRow(0)))
    }
}
