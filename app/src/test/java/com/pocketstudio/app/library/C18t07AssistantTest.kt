package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.MySound
import com.pocketstudio.model.MySoundStore
import com.pocketstudio.model.StarterWizard
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

/** C18T-07: the assistant left while it prepares the song. */
@RunWith(RobolectricTestRunner::class)
class C18t07AssistantTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val vm by lazy { SoundLibraryViewModel(app) }

    /** No pack is fetched here: the server is nowhere. */
    @Before
    fun start() { PackStore.releasesBase = "http://127.0.0.1:1/" }

    @After
    fun stop() { PackStore.releasesBase = "https://github.com/benjaminpaquot123-netizen/pocket-studio/releases/download/" }

    /** ✕ › « Quitter » (« Quitter sans créer le morceau ? ») while the song is being prepared: no song. */
    @Test
    fun leavingTheAssistantWhileItPreparesCreatesNoSong() {
        for (v in 0 until 16) vm.kitCache[v] = com.pocketstudio.app.audio.Pcm(FloatArray(960), 2, 48000)
        vm.openWizard()
        vm.chooseStyle("techno")
        vm.setMood(StarterWizard.Mood.Dark)
        vm.stopPreview()
        // A line on one of my own sounds: read from the phone, so the song is not ready at once (20 s of it: a tiny
        // file could be read before the assistant even waited for it).
        val store = MySoundLibrary.store(app)
        val f = store.newFile()
        com.pocketstudio.app.audio.FloatWav.write(f, com.pocketstudio.app.audio.Pcm(FloatArray(1_920_000) { 0.2f }, 2, 48000))
        store.add(MySound(f.nameWithoutExtension, "Mon clap", "clap", f.name, seconds = 20.0, createdAt = 1L))
        @Suppress("UNCHECKED_CAST")
        val wizard = SoundLibraryViewModel::class.java.getDeclaredField("_wizard").apply { isAccessible = true }.get(vm) as MutableStateFlow<WizardUi>
        val line = wizard.value.rows.entries.first { it.value.enabled }
        wizard.value = wizard.value.copy(rows = wizard.value.rows + (line.key to line.value.copy(sound = SoundOption(SoundRef.Mine(f.nameWithoutExtension), "Mon clap"), chosen = true)))
        var made = 0
        vm.create { _, _, _ -> made++ }
        assertTrue("still preparing: creating ${vm.wizard.value.creating}, made $made, error ${vm.wizard.value.error}", vm.wizard.value.creating && made == 0)
        vm.closeWizard()
        val until = System.currentTimeMillis() + 5_000
        while (made == 0 && System.currentTimeMillis() < until) { shadowOf(Looper.getMainLooper()).idle(); Thread.sleep(5) }
        assertEquals("songs made after « Quitter »", 0, made)
    }

}
