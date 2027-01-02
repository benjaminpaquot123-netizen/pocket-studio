package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.TestScreens
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File

/** REP-GEL, S-89-3: « Le garder sans effets », touched on a sound kept long ago, says what it did. */
@RunWith(RobolectricTestRunner::class)
class RepGelKeptDryTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val screens = TestScreens()

    @After
    fun close() = screens.closeAll()

    private fun saidOfTheNext(vm: RhythmViewModel, keep: () -> Unit): String? {
        vm.dismissNotice()
        keep()
        val until = System.currentTimeMillis() + 10_000
        while (vm.notice.value == null && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
        return vm.notice.value
    }

    private fun open(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return screens.open { RhythmViewModel(app) }
    }

    /** The favourites as an older version wrote them: nothing says the sound was kept without effects. */
    private fun RhythmViewModel.asBefore() = editFavorites { f -> f.copy(synth = f.synth.map { it.copy(dry = false) }, plaits = f.plaits.map { it.copy(dry = false) }) }

    @Test
    fun anOldSoundIsSaidKeptWithoutEffects() {
        val vm = open()
        saidOfTheNext(vm) { vm.keepSynthSoundBody(0, "Ma basse") }
        vm.asBefore()
        assertEquals("Son gardé dans tes favoris sans effets : « Ma basse ».", saidOfTheNext(vm) { vm.keepSynthSoundBody(0, null) })
        assertTrue(vm.favorites.value.synth.single { it.name == "Ma basse" }.dry)
        assertEquals("control: then it is there already", "Ce son est déjà dans tes favoris : « Ma basse ».", saidOfTheNext(vm) { vm.keepSynthSoundBody(0, null) })
    }

    @Test
    fun anOldPlaitsSoundToo() {
        val vm = open()
        saidOfTheNext(vm) { vm.keepPlaitsSoundBody(0, "Ma cloche") }
        vm.asBefore()
        assertEquals("Son gardé dans tes favoris sans effets : « Ma cloche ».", saidOfTheNext(vm) { vm.keepPlaitsSoundBody(0, null) })
        assertTrue(vm.favorites.value.plaits.single { it.name == "Ma cloche" }.dry)
    }
}
