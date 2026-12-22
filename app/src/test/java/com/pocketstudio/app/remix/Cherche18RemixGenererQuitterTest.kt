package com.pocketstudio.app.remix

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.projects.AppViewModels
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.generate.Generated
import com.pocketstudio.app.generate.GenerateViewModel
import com.pocketstudio.app.human.BenchAudioTrack
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** CHERCHE-18, zone remix (generate): the app left from Sons › Voix › « Générer » while its sound plays, or while it is made. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp-xhdpi", shadows = [BenchAudioTrack::class])
class Cherche18RemixGenererQuitterTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)

    @After
    fun back() = h.finish()

    /** « Générer » on screen, the longest sound the page can make (11 s) ready. */
    private fun page(): GenerateViewModel {
        h.start(simple = false)
        shell.tap("tab_Sons")
        shell.tap("sons_Audio")
        shell.idle(600)
        compose.onNodeWithTag("audio_page_3").performScrollTo().performClick()
        shell.idle(600)
        val vm = ViewModelProvider(AppViewModels.of(h.app))[GenerateViewModel::class.java]
        assertTrue("the page « Générer » is on screen", vm.visible)
        @Suppress("UNCHECKED_CAST")
        val result = GenerateViewModel::class.java.getDeclaredField("_result").apply { isAccessible = true }.get(vm) as MutableStateFlow<Generated?>
        result.value = Generated(Pcm(FloatArray(48_000 * 2 * 11), 2, 48_000), "vent", 1L)
        shell.idle(100)
        return vm
    }

    private fun leave() {
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
    }

    @Test
    fun theSoundListenedToStopsWhenTheAppIsLeft() {
        val vm = page()
        vm.play()
        assertTrue("the sound plays", vm.playing.value)
        leave()
        assertFalse("the app is left, the sound still plays", vm.playing.value)
    }

    /** [GenerateViewModel.visible]: « only then does a finished sound play by itself ». */
    @Test
    fun aSoundReadyWhileTheAppIsLeftDoesNotPlayByItself() {
        val vm = page()
        leave()
        assertFalse("the app is left, a sound made now would play by itself", vm.visible)
    }

    @Test
    fun controlAnotherPageStopsTheSound() {
        val vm = page()
        vm.play()
        assertTrue("the sound plays", vm.playing.value)
        shell.tap("audio_page_0")
        shell.idle(300)
        assertFalse(vm.playing.value)
        assertFalse(vm.visible)
    }
}
