package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.app.tuto.TutoHints
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.DrumLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Hit
import com.pocketstudio.model.PackManifest
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** CHERCHE-18, zone « rythme »: the kit's name on « Kit : … ▾ » and the kit marked in its sheet. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Cherche18RythmeNomDeKitTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    private fun vm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app)
    }

    /** The project once the pack [kit] is on its pads (« Kit ▾ » names each pad so). */
    private fun on(kit: String) = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("x.wav", DefaultNames.kitPad(kit, 0))) else l }))
    }

    @Test
    fun aLongKitNameIsNotCutInTheMiddleOfAWord() = assertEquals("Un kit au nom vraiment long", kitName(on("Un kit au nom vraiment long")))

    @Test
    fun control_aShortKitNameIsWhole() = assertEquals("Boom bap", kitName(on("Boom bap")))

    /** Whether the sheet frames the tile of [id] as the chosen one, unlike the tile of [other]. */
    private fun marked(id: String, other: String): Boolean {
        val vm = vm()
        vm.chooseKit(id)
        compose.setContent { PocketStudioTheme { KitSheetContent(kitName(vm.project.value), vm.kitChoices(emptyList(), LibraryState.Missing), {}, {}) } }
        fun edge(tag: String): Int {
            val shot = compose.onNodeWithTag("kit_choice_$tag").captureToImage().asAndroidBitmap()
            // The frame's top line, in the middle of the tile (the touch area may be taller than what is drawn).
            return (0 until shot.height / 2).map { shot.getPixel(shot.width / 2, it) }.maxByOrNull { android.graphics.Color.blue(it) - android.graphics.Color.red(it) }!!
        }
        return edge(id) != edge(other)
    }

    @Test
    fun theTrapKitChosenIsMarkedInTheSheet() = assertTrue("« Trap (808) » is not marked", marked("kit808:trap", "kit808:drill"))

    @Test
    fun control_theClassicKitChosenIsMarkedInTheSheet() = assertTrue(marked("builtin:1", "kit808:drill"))

    private fun packTile(): String {
        val pack = PackManifest("c18_percussions", "Percussions", sounds = listOf(PackSound("kick.wav", "kick", "Kick")))
        return vm().kitChoices(listOf(pack), LibraryState.Missing).last { it.group == KitChoice.PACK }.name
    }

    @Test
    fun aPacksKitIsNamedInTheAppsLanguage() {
        I18n.lang = Lang.EN
        assertEquals("Percussion", packTile())
    }

    @Test
    fun control_aPacksKitInFrench() = assertEquals("Percussions", packTile())
}
