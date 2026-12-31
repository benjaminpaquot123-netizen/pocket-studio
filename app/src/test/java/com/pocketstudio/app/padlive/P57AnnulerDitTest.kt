package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.time.Duration

/** S-feuilles-1: « « Annuler » dans Pad Live dit ce qu'il a défait. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-port-hdpi")
class P57AnnulerDitTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun tone() = Pcm(FloatArray(48_000) { 0.2f * kotlin.math.sin(it * 0.01f) }, 2, 48_000)

    private fun shown(): RhythmViewModel {
        NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "p57-" + System.nanoTime()
        val n = PadLive.newProject()
        ProjectStore(File(app.filesDir, "projects")).save(id, n.copy(live = n.live.withAt(0, LiveClip("a.wav", "Avant", 4))).sanitized())
        CurrentProject.set(app, id)
        val vm = RhythmViewModel(app)
        vm.livePadsSoundingForTest = emptySet()
        vm.padLive.makerForTest = PackMaker { _, _, _ -> listOf(PackSound(0, tone(), "Neuf") { file -> LiveClip(file, "Neuf", 4) }) }
        compose.setContent {
            PocketStudioTheme {
                PadLiveRoute(
                    vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {},
                    fete = { emptyMap() }, welcome = false, welcomed = {},
                )
            }
        }
        compose.waitForIdle()
        return vm
    }

    @After
    fun end() {
        NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 15_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { "never: $what" }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }

    private fun there(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun openMore() {
        if (!there("padlive_undo")) compose.onNodeWithTag("padlive_more").performClick()
        compose.waitForIdle()
    }

    @Test
    fun undoSaysWhatItTookBack() {
        val vm = shown()
        vm.session.edit { p -> p.copy(live = p.live.withAt(1, LiveClip("b.wav", "Clap", 4))) }
        compose.waitForIdle()
        org.robolectric.shadows.ShadowToast.reset()
        openMore()
        compose.onNodeWithTag("padlive_undo").performClick()
        compose.waitForIdle()
        assertEquals("control: undone", null, vm.project.value.live.at(1))
        val said = org.robolectric.shadows.ShadowToast.getTextOfLatestToast().orEmpty()
        assertTrue("not a word", said.isNotEmpty())
        assertEquals("what was undone", vm.undoneSaid, said)
    }
}
