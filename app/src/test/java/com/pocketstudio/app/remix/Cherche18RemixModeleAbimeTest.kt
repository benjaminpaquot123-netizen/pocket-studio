package com.pocketstudio.app.remix

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.generate.GenerateActions
import com.pocketstudio.app.generate.GenerateScreen
import com.pocketstudio.app.generate.GenerateState
import com.pocketstudio.app.generate.GenerateUi
import com.pocketstudio.app.generate.GenerateViewModel
import com.pocketstudio.app.generate.GenerationJob
import com.pocketstudio.app.generate.GenerationModel
import com.pocketstudio.app.generate.ModelDownload
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.RandomAccessFile

/** CHERCHE-18, zone remix (red test, nothing repaired): « Générer un son » with a damaged model. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Cherche18RemixModeleAbimeTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()
    private val damaged = tr("Modèle abîmé, supprimé : retélécharge-le.")

    @After
    fun clean() {
        GenerationJob.set(ModelDownload.Idle)
        GenerationModel.remove(app)
    }

    /** What `generate` leaves when `verify` refuses the model: files gone, the reason in the state. */
    @Test
    fun theScreenSaysWhyTheModelIsAskedAgain() {
        val ui = GenerateUi(installed = false, download = ModelDownload.Idle, state = GenerateState.Failed(damaged), prompt = "drum loop", seconds = 4f)
        compose.setContent { PocketStudioTheme { GenerateScreen(ui, GenerateActions()) } }
        compose.waitForIdle()
        assertTrue("the model vanished and nothing says why", compose.onAllNodesWithText(damaged, substring = true).fetchSemanticsNodes().isNotEmpty())
    }

    private fun idleUntil(done: () -> Boolean) {
        repeat(100) {
            shadowOf(Looper.getMainLooper()).idle()
            if (done()) return
            Thread.sleep(20)
        }
    }

    @Test
    fun onceDownloadedAgainTheModelIsNoLongerSaidToBeDamaged() {
        GenerationJob.set(ModelDownload.Running(0f))
        val vm = GenerateViewModel(app)
        shadowOf(Looper.getMainLooper()).idle()
        @Suppress("UNCHECKED_CAST")
        val state = GenerateViewModel::class.java.getDeclaredField("_state").apply { isAccessible = true }.get(vm) as MutableStateFlow<GenerateState>
        state.value = GenerateState.Failed(damaged)
        // The download ends: every file there, at its size (empty blocks: nothing is written).
        GenerationModel.dir(app).mkdirs()
        for (spec in GenerationModel.SPECS) RandomAccessFile(GenerationModel.file(app, spec), "rw").use { it.setLength(spec.sizeBytes) }
        GenerationJob.set(ModelDownload.Idle)
        idleUntil { vm.installed.value }
        assertTrue("the new model is there", vm.installed.value)
        assertEquals("the new model is said to be damaged", GenerateState.Idle, vm.state.value)
    }
}
