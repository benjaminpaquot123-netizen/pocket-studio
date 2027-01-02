package com.pocketstudio.app.library

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.export.FlacEncoder
import com.pocketstudio.app.human.BenchFlac
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.MultiInstrument
import com.pocketstudio.model.MultiInstruments
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File

/** Lot C18T-24: what deleting an instrument really does (AIL-24), and the assistant's sounds in the interface's language (V1-150). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t24LibraryTest {
    @get:Rule val compose = createComposeRule()
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Before fun fresh() { I18n.lang = Lang.FR; PackStore.dir(app).deleteRecursively() }

    @After fun back() { I18n.lang = Lang.FR; PackStore.dir(app).deleteRecursively() }

    private val piano = MultiInstruments.KNOWN.first()

    private fun askToDelete(instrument: Boolean) {
        val m = if (instrument) PackManifest(piano.pack, piano.name, MultiInstruments.FAMILY, instrument = MultiInstrument(piano.category))
        else PackManifest("drums", "Drums", "Techno")
        val e = PackEntry(m.id, m.name, "${m.id}.zip", "a".repeat(64), 1000, family = m.family)
        compose.setContent {
            PocketStudioTheme { LibraryScreen(LibraryUi(PacksUi(IndexState.Ready(PackIndex(listOf(e))), installed = listOf(m)), target = ""), LibraryActions()) }
        }
        compose.onNodeWithTag("library_delete_${m.id}").performScrollTo().performClick()
    }

    private fun shown(text: String) = compose.onAllNodesWithText(text, substring = true).fetchSemanticsNodes().size

    /** AIL-24: a project only names its instrument, whose sounds go with the pack: its track plays its synth sound. */
    @Test
    fun deletingAnInstrumentSaysWhatItsProjectsBecome() {
        askToDelete(true)
        assertEquals("a promise the app does not keep", 0, shown("Tes projets gardent ceux"))
        assertEquals("what its projects become", 1, shown("leur son de synthé"))
    }

    @Test
    fun controlDeletingADrumPackSaysProjectsKeepTheirSounds() {
        askToDelete(false)
        assertEquals(1, shown("Tes projets gardent ceux"))
        assertEquals(0, shown("leur son de synthé"))
    }

    private fun waitFor(done: () -> Boolean) {
        val until = System.currentTimeMillis() + 60_000
        while (!done() && System.currentTimeMillis() < until) {
            shadowOf(Looper.getMainLooper()).idle()
            Thread.sleep(10)
        }
    }

    /** The song the assistant makes with a downloaded pack whose snare is called [name]. */
    private fun song(name: String): Project {
        val wav = File(app.cacheDir, "c24-src.wav")
        FloatWav.write(wav, Pcm(FloatArray(2 * 4800) { k -> 0.4f * kotlin.math.sin(k * 0.05f) * (1f - k / 9600f) }, 2, 48_000))
        val folder = File(PackStore.dir(app), "sel_dnb").apply { mkdirs() }
        File(folder, "Snare_1.flac").writeBytes(File(app.cacheDir, "c24-src.flac").also { FlacEncoder.encode(wav, it) }.readBytes())
        File(folder, "pack.json").writeText("""{"id":"sel_dnb","name":"Pack","bpm":174.0,"sounds":[{"file":"Snare_1.flac","kind":"snare","name":"$name"}],"version":1}""")
        BenchFlac(app, PackStore.dir(app)).register()
        val vm = SoundLibraryViewModel(app)
        vm.refreshPacks()
        waitFor { vm.packs.value.installed.isNotEmpty() }
        vm.chooseStyle("dnb")
        // The built-in kit is not rendered on this bench: only the lines with a sound of the pack.
        vm.wizard.value.rows.filterValues { it.sound?.ref !is SoundRef.Pack }.keys.forEach { vm.setRowEnabled(it, false) }
        var made: Project? = null
        vm.create { p, _, _ -> made = p }
        waitFor { made != null || vm.wizard.value.error != null }
        assertNull(vm.wizard.value.error)
        return made!!
    }

    private fun padNames(p: Project) = p.drums.lanes.mapNotNull { it.sample }.map { DefaultNames.shownOnPad(it.name) }

    /** V1-150: the assistant puts a sound of the app's on a pad under the name the library gives it. */
    @Test
    fun aSoundTheAssistantPutsOnAPadIsSaidInTheInterfacesLanguage() {
        val p = song("Tom grave")
        I18n.lang = Lang.EN
        assertTrue("the pads say ${padNames(p)}", padNames(p).any { it == tr("Tom grave") })
        assertTrue("a French name in English: ${padNames(p)}", padNames(p).none { it == "Tom grave" })
    }

    @Test
    fun controlInFrenchThePadSaysItsFrenchName() {
        assertTrue("Tom grave" in padNames(song("Tom grave")))
    }
}
