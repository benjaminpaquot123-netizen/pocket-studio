package com.pocketstudio.app.padlive

import android.app.Application
import android.os.Looper
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.Project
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
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lot L22, RET-177 (Benjamin: « le tempo se cale automatiquement au premier son qu'on met sur le Live et il
 * doit pouvoir s'ajuster facilement depuis le Live », « surtout sur le pad »): in Pad Live itself, the first
 * loop with a tempo says « Tempo calé sur … » with « Annuler », and the bar's « − 113 + » reads and moves it.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xxhdpi")
class L22PadLiveTempoTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun open(p: Project): RhythmViewModel {
        com.pocketstudio.engine.NativeEngine.sink = com.pocketstudio.app.human.BenchEngine()
        val id = "l22-" + System.nanoTime()
        ProjectStore(File(app.filesDir, "projects")).save(id, p.sanitized())
        CurrentProject.set(app, id)
        return RhythmViewModel(app)
    }

    private fun tone(seconds: Double) = Pcm(FloatArray((seconds * 48_000).toInt() * 2) { i -> (0.3 * sin(2 * PI * 220 * (i / 2) / 48_000.0)).toFloat() }, 2, 48_000)

    @Test
    fun theFirstLoopOnAPadSaysItsTempoInPadLiveAndTheBarMovesIt() {
        val vm = padLiveWithItsFirstLoop()
        // The bar's tempo, under the finger during the Live: « + » makes it faster.
        compose.onNodeWithTag("padlive_tempo_more").performClick()
        compose.waitForIdle()
        assertEquals(114.0, vm.project.value.tempoBpm, 0.0)
        // Set by hand since: « le bandeau ne peut plus reprendre ce choix » (C18-rythme-314,
        // docs/audits/ultra/c18t-86-rapport.md), « Annuler » closes the banner and keeps 114. It was 120 here before.
        compose.onNodeWithTag("tempo_banner_undo").performClick()
        compose.waitForIdle()
        assertEquals(114.0, vm.project.value.tempoBpm, 0.0)
        compose.onNodeWithTag("tempo_banner").assertDoesNotExist()
    }

    @Test
    fun annulerRightAfterTheFirstLoopGivesTheTempoBefore() {
        val vm = padLiveWithItsFirstLoop()
        compose.onNodeWithTag("tempo_banner_undo").performClick()
        compose.waitForIdle()
        assertEquals(120.0, vm.project.value.tempoBpm, 0.0)
        compose.onNodeWithTag("tempo_banner").assertDoesNotExist()
    }

    private fun padLiveWithItsFirstLoop(): RhythmViewModel {
        val vm = open(Project(name = "Vide"))
        compose.setContent {
            PocketStudioTheme {
                PadLiveRoute(
                    vm, LocalLifecycleOwner.current, close = {}, browse = {}, openLive = {}, openEffects = {},
                    fete = { emptyMap() }, welcome = false, welcomed = {},
                )
            }
        }
        compose.onNodeWithTag("padlive_tempo").assertIsDisplayed()
        assertTrue(vm.placeOnLivePad(0, tone(8 * 60.0 / 113), "Boys", known = 113.0))
        until("the loop never reached the pad") { vm.project.value.live.clips[0] != null }
        compose.waitForIdle()
        // In Pad Live, not only under the tabs' top bar (hidden there): who set it, and « Annuler ».
        compose.onNodeWithTag("tempo_banner").assertIsDisplayed()
        compose.onNodeWithText("Tempo calé sur Boys : 113").assertIsDisplayed()
        compose.onNodeWithTag("tempo_banner_undo").assertIsDisplayed()
        return vm
    }

    @After
    fun end() {
        com.pocketstudio.engine.NativeEngine.sink = null
    }

    private fun until(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 30_000
        while (!ok()) {
            check(System.currentTimeMillis() < end) { what }
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(20))
            Thread.sleep(5)
        }
    }
}
