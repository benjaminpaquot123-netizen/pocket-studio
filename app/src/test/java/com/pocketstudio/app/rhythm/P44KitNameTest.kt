package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.PackIndex
import com.pocketstudio.model.PadSample
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** S-n9-2: « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. », in the whole app. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp")
class P44KitNameTest {
    @get:Rule
    val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val kit = "Ma batterie de rue"

    @Before
    fun aKitOfEighteenLettersOnThePhone() {
        check(kit.length == 18)
        val folder = File(PackStore.dir(app), "p44kit").apply { mkdirs() }
        File(folder, "pack.json").writeText("""{"id":"p44kit","name":"$kit","sounds":[{"file":"kick.flac","kind":"kick","name":"Kick 1"},{"file":"snare.flac","kind":"snare","name":"Snare 1"}]}""")
        listOf("kick.flac", "snare.flac").forEach { File(folder, it).writeBytes(ByteArray(16)) }
        PackStore.catalogueForTest = { PackIndex(listOf(PackEntry("p44kit", kit, "p44.zip", "sha", 1_000L, sounds = 2))) }
        NativeEngine.sink = BenchEngine()
    }

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        PackStore.catalogueForTest = null
        File(PackStore.dir(app), "p44kit").deleteRecursively()
    }

    @Test
    fun theNameOfMyKitIsWholeOnItsChip() {
        h.start {
            session.edit { p -> p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> l.copy(sample = PadSample("p44-$i.wav", DefaultNames.kitPad(kit, i))) })) }
        }
        shell.tap("tab_Sons")
        repeat(5) { shell.idle(100) }
        if (shell.has("sons_Rythme")) shell.tap("sons_Rythme")
        assertTrue("no chip", shell.reached(10_000) { shell.has("kit_chip") })
        shell.reached(5_000) { kit in shell.textOf("kit_chip") }
        assertTrue("« ${shell.textOf("kit_chip")} »", kit in shell.textOf("kit_chip"))
        assertEquals("the pads", kit, DefaultNames.shownSample(h.vm.project.value.drums.lanes[0].sample!!.name).substringBefore(" · "))
    }
}
