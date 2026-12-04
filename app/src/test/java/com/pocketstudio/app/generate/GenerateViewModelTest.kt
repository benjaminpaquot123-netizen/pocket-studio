package com.pocketstudio.app.generate

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.separation.StableAudio
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/**
 * REV-31: the Générer screen's view model, without the model (the host has no native generator):
 * what the user types and chooses, and what is said when a generation cannot start.
 */
@RunWith(RobolectricTestRunner::class)
class GenerateViewModelTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun vm() = GenerateViewModel(app).also { shadowOf(Looper.getMainLooper()).idle() }

    @Test
    fun theWordsAreKeptUpTo300CharactersAndTheLengthStaysInTheModelsRange() {
        val vm = vm()
        vm.setPrompt("x".repeat(400))
        assertEquals(300, vm.prompt.value.length)
        assertEquals(4f, vm.seconds.value)
        vm.setSeconds(0.2f)
        assertEquals(1f, vm.seconds.value)
        vm.setSeconds(99f)
        assertEquals(StableAudio.MAX_SECONDS, vm.seconds.value)
        vm.setSeconds(6.5f)
        assertEquals(6.5f, vm.seconds.value)
    }

    @Test
    fun nothingWrittenSaysWhatToDoAndTypingClearsTheMessage() {
        val vm = vm()
        vm.setPrompt("   ")
        vm.generate()
        assertEquals(GenerateState.Failed("Écris d'abord ce que tu veux entendre."), vm.state.value)
        vm.setPrompt("une batterie funk")
        assertEquals(GenerateState.Idle, vm.state.value)
        vm.generate()
        vm.dismissError()
        assertEquals(GenerateState.Idle, vm.state.value)
    }

    @Test
    fun withoutTheGeneratorItSaysSoAndNothingStaysBusy() {
        val vm = vm()
        assertFalse("no generator on the host", StableAudio.isAvailable)
        vm.generate("une batterie funk", 4f)
        assertEquals(GenerateState.Failed("La génération n'est pas disponible sur cet appareil."), vm.state.value)
        assertFalse("no generation left marked running", GenerationJob.generating.get())
        assertNull(vm.result.value)
        assertFalse("no model installed in a fresh app", vm.installed.value)
    }

    @Test
    fun withoutASoundPlayAndDiscardDoNothing() {
        val vm = vm()
        vm.play()
        assertFalse(vm.playing.value)
        assertEquals(GenerateState.Idle, vm.state.value)
        vm.discard()
        assertNull(vm.result.value)
        vm.cancel()
        assertEquals(GenerateState.Idle, vm.state.value)
        assertTrue(vm.prompt.value.isEmpty())
    }
}
