package com.pocketstudio.app.nav

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot C18T-47A: the master's reference song taken out, then Annuler, in the app's own view model (C18-morceau-27). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class C18t47aEffectsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)

    @After
    fun end() = h.finish()

    /** The reference taken out, then Annuler: the panel names it again, its sound must be there too. */
    @Test
    fun undoingTheReferenceTakenOutBringsItsSoundBack() {
        h.start(simple = false) {
            songWithTracks()
            session.edit { p -> p.copy(mixer = p.mixer.copy(pro = (p.mixer.pro ?: com.pocketstudio.model.MasterPro()).copy(reference = "song.wav", referenceName = "Modèle", referenceLufs = -9f))) }
        }
        val app = compose.activity.application
        val file = File(app.filesDir, "references/${h.vm.projectId}.wav").apply { parentFile!!.mkdirs(); writeBytes(ByteArray(64)) }
        h.vm.masterPro.clearReference()
        compose.waitForIdle()
        h.vm.undo()
        compose.waitForIdle()
        assertEquals("the reference is named again", "Modèle", h.vm.project.value.mixer.pro?.referenceName)
        assertTrue("its sound file is gone: the panel shows a reference that cannot be heard", file.exists())
    }
}
