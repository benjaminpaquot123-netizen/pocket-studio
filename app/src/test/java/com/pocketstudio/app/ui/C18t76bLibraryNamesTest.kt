package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.human.BenchFlac
import com.pocketstudio.app.library.MySoundLibrary
import com.pocketstudio.app.library.PackStore
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideLibrary
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.i18n.Lang
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/** Lot C18T-76B, rest of V1-150: « En anglais, un son de la bibliothèque posé sur un pad porte son nom traduit ; un fichier à moi garde le sien. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class C18t76bLibraryNamesTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val pack get() = File(PackStore.dir(h.app), "c18t76b")

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        pack.deleteRecursively()
        File(h.app.filesDir, "mysounds").deleteRecursively()
    }

    /** A tenth of a second of mono FLAC as its header says it (the bench's decoder reads no more). */
    private fun flac(f: File) {
        val info = (44_100L shl 44) or (15L shl 36) or 4_410L
        f.writeBytes("fLaC".toByteArray() + ByteArray(14) + ByteArray(8) { (info ushr (56 - 8 * it)).toByte() })
    }

    /** A pack of the app's with one kick, « Kick analogique » (« Analog kick » in English). */
    private fun packOnPhone() {
        NativeEngine.sink = BenchEngine()
        pack.mkdirs()
        flac(File(pack, "a.flac"))
        File(pack, "pack.json").writeText("""{"id":"c18t76b","name":"Essai","sounds":[{"file":"a.flac","kind":"kick","name":"$NAME"}]}""")
        BenchFlac(h.app, PackStore.dir(h.app)).register()
    }

    private fun tile(prefix: String): String? = (0 until 12).map { "$prefix$it" }.firstOrNull { tag ->
        compose.onAllNodesWithTag(tag).fetchSemanticsNodes().any { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().any { "Essai" in it.text } }
    }

    private fun sample() = h.vm.project.value.drums.lanes[0].sample

    // The pad's sheet of the Rythme tab.

    private fun padSheet() {
        packOnPhone()
        h.start(lang = Lang.EN)
        shell.idle(600)
        shell.tap("tab_Sons")
        h.vm.selectPad(0)
        shell.idle(300)
        shell.tap("pad_settings")
        assertTrue("the pad's sheet", shell.reached(10_000) { shell.has("pad_sheet") })
        assertTrue("my pack is offered", shell.reached(10_000) { tile("pad_sound_") != null })
        shell.tap(tile("pad_sound_")!!)
        assertTrue("the sound on the pad", shell.reached(20_000) { sample() != null })
        shell.idle(600)
    }

    @Test
    fun aSoundOfTheSheetWearsItsTranslatedName() {
        padSheet()
        assertEquals("Analog kick", DefaultNames.shownOnPad(sample()!!.name))
    }

    @Test
    fun aLayerWearsItsTranslatedName() {
        padSheet()
        if (!shell.has("pad_sheet")) shell.tap("pad_settings")
        assertTrue("the layers", shell.reached(10_000) { shell.has("pad_layer_add") })
        shell.tap("pad_layer_add")
        assertTrue("my pack is offered", shell.reached(5_000) { tile("pad_layer_sound_") != null })
        shell.tap(tile("pad_layer_sound_")!!)
        assertTrue("the layer is there", shell.reached(20_000) { sample()!!.layers.isNotEmpty() })
        assertEquals("Analog kick", DefaultNames.shownSample(sample()!!.layers.single().name))
    }

    /** The same sheet, opened by the Guide over another page: a path of its own. */
    @Test
    fun aSoundOfTheGuidesSheetWearsItsTranslatedName() {
        packOnPhone()
        val style = StarterWizard.style("uk_garage")!!
        val p = StarterWizard.build(
            style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() },
        )
        val guide = GuideLibrary.forProject(p).cards.map { it.id }.filter { it != CARD }
            .fold(p.guide) { g, c -> g.withStatus(c, GuideStatus.DONE, System.currentTimeMillis(), "keep") }
        h.start(simple = true, lang = Lang.EN) { session.edit { p.copy(guide = guide, audioTracks = listOf(AudioTrack(0, "Voix"))) } }
        assertTrue("the Guide is ready", shell.reached(60_000) { h.vm.guide.ui.value.next?.id == CARD })
        shell.idle(600)
        shell.tap("tab_simple_Clavier")
        if (!shell.has("guide_panel")) shell.tap("guide_bar")
        assertTrue("the card", shell.reached(5_000) { shell.has("guide_card_$CARD") })
        shell.tap("guide_open_other")
        assertTrue("the pad's sheet", shell.reached(10_000) { shell.has("pad_sheet") && tile("pad_sound_") != null })
        val before = h.vm.project.value.drums.lanes.map { it.sample?.name }
        shell.tap(tile("pad_sound_")!!)
        fun changed() = h.vm.project.value.drums.lanes.map { it.sample?.name }.filterIndexed { i, n -> n != before[i] }
        assertTrue("the sound on the pad", shell.reached(20_000) { changed().isNotEmpty() })
        assertEquals("Analog kick", DefaultNames.shownOnPad(changed().single()!!))
    }

    // The sound chooser of a live pad.

    private fun chooser() {
        packOnPhone()
        File(h.app.filesDir, "mysounds").deleteRecursively()
        runBlocking { MySoundLibrary.keep(h.app, Pcm(FloatArray(48_000) { i -> if (i < 4_800) 0.5f else 0f }, 2, 48_000), NAME, "kick") }
        h.start(launchChoice = true, lang = Lang.EN) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        assertTrue("the pads are ready", shell.reached(30_000) { !h.vm.liveStarting.value })
        compose.runOnIdle { h.vm.clearLive(PAD) }
        assertTrue("the pad is empty", shell.reached(5_000) { live() == null })
        shell.tap("padlive_pad_$PAD")
        kicks()
    }

    private fun kicks() {
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_kind_kick")
        shell.idle(600)
    }

    private fun live() = h.vm.project.value.live.at(PAD)

    /** To the folder of my pack: whatever the chooser's folders are, the one that shows its sound. */
    private fun toThePack(says: String = "Essai"): String {
        if (shell.has("padlive_pick_back")) shell.tap("padlive_pick_back")
        val folders = shell.nodes().mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }.filter { it.startsWith("padlive_pick_folder_") }
        for (f in folders) {
            shell.tap(f)
            shell.idle(400)
            (0 until 30).firstOrNull { i -> says in shell.textOf("padlive_pick_sound_$i") }?.let { return "padlive_pick_sound_use_$it" }
            shell.tap("padlive_pick_back")
        }
        throw AssertionError("my pack is nowhere in $folders: ${shell.textOf("padlive_pick")}")
    }

    @Test
    fun aSoundOfTheAppOnALivePadWearsItsTranslatedNameAndIsTickedInTheList() {
        chooser()
        shell.tap(toThePack())
        assertTrue("on the pad", shell.reached(20_000) { live() != null && !shell.has("padlive_pick") })
        assertEquals("Analog kick", DefaultNames.shownOnPad(live()!!.name))
        shell.idle(600)
        assertTrue("the pad says it: ${shell.textOf("padlive_name_$PAD")}", "Analog kick" in shell.textOf("padlive_name_$PAD"))
        // Opened again: its own line is the one said to be on the pad, not my file of the same French name.
        shell.tap("padlive_mode_$PAD")
        assertTrue("the pad's settings", shell.reached(5_000) { shell.has("padlive_settings") })
        shell.tap("padlive_change_sound")
        kicks()
        // Its line says « ✓ On the pad now » in place of its pack's name.
        val row = toThePack("✓").replace("sound_use_", "sound_")
        assertTrue("ticked: ${shell.textOf(row)}", "Analog kick" in shell.textOf(row))
    }

    /** Control: a file of mine keeps the name I gave it, in every language. */
    @Test
    fun control_aFileOfMineKeepsItsName() {
        chooser()
        if (shell.has("padlive_pick_back")) shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("my sound", shell.reached(10_000) { shell.has("padlive_pick_sound_use_0") })
        shell.tap("padlive_pick_sound_use_0")
        assertTrue("on the pad", shell.reached(20_000) { live() != null })
        assertEquals(NAME, live()!!.name)
        assertEquals(NAME, DefaultNames.shownOnPad(live()!!.name))
    }

    private companion object {
        const val NAME = "Kick analogique"
        const val PAD = 15
        const val CARD = "sound.kick"
    }
}
