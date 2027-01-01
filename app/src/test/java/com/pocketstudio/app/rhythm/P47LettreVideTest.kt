package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.engine.NativeEngine
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/** P-47, C18-live-114: a letter of the Live page with no part behind it. */
@RunWith(RobolectricTestRunner::class)
class P47LettreVideTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun noEngine() {
        ClosingSaves.awaitIdleBlocking(15_000)
        NativeEngine.sink = null
    }

    @Test
    fun aLetterWithoutAPartSaysItIsEmpty() {
        File(app.filesDir, "projects").deleteRecursively()
        NativeEngine.sink = BenchEngine()
        val vm = RhythmViewModel(app)
        vm.launchRow(1)
        assertEquals("La brique B est vide : touche une de ses cases pour la remplir.", vm.notice.value)
    }
}
