package com.pocketstudio.app.library

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.human.BenchEngine
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.Tour6Shell
import com.pocketstudio.app.sounds.presetMark
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.StarterWizard
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

/**
 * REP-MUET-FAVORIS, in the whole app. V1-168: « J'ôte un favori : un message le dit et propose « Annuler ». », in the sound
 * chooser of the Pad Live and in the assistant. S-76-4: « Deux sons du même nom : seul celui qui joue est coché. », in
 * the sound chooser of the Pad Live.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h780dp-xhdpi")
class RepMuetStarsTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val h = AppHarness(compose)
    private val shell = Tour6Shell(compose)
    private val lib get() = ViewModelProvider(compose.activity)[SoundLibraryViewModel::class.java]

    @After
    fun end() {
        h.finish()
        NativeEngine.sink = null
        File(h.app.filesDir, "mysounds").deleteRecursively()
    }

    private fun keep(vararg names: String) {
        File(h.app.filesDir, "mysounds").deleteRecursively()
        runBlocking { names.forEachIndexed { k, n -> MySoundLibrary.keep(h.app, Pcm(FloatArray(48_000) { i -> if (i < 4_000 * (k + 1)) 0.4f else 0f }, 2, 48_000), n, "kick") } }
    }

    private fun star(ref: SoundRef) {
        compose.runOnIdle { if (keyOf(ref) !in lib.favorites.value) lib.toggleFavorite(ref) }
        assertTrue("control: starred", shell.reached(5_000) { keyOf(ref) in lib.favorites.value })
    }

    /** Touch [star], read the message under [tag], « Annuler », and the star is where it was. */
    private fun takenOffAndGivenBack(tag: String, star: String, name: String, loose: String? = null) {
        val before = lib.favorites.value
        compose.onNodeWithTag(star, useUnmergedTree = true).performScrollTo().performClick()
        assertTrue("control: taken off", shell.reached(5_000) { lib.favorites.value.size == before.size - 1 })
        assertTrue("nothing says it", shell.reached(3_000) { shell.has("${tag}_unstarred") })
        val text = shell.textOf("${tag}_unstarred")
        // [loose]: a tile says more than the name.
        if (loose != null) assertTrue("$text, of $loose", text.substringAfter("« ").substringBefore(" »").let { it.isNotBlank() && it in loose } && "retiré des favoris." in text)
        else assertTrue(text, "« $name » retiré des favoris." in text)
        val page = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
        val said = shell.bounds("${tag}_unstarred")!!
        assertTrue("the message in the page's lower half: $said in $page", said.top > page.center.y && said.bottom <= page.bottom)
        compose.onNodeWithTag("${tag}_unstarred_undo").performClick()
        assertTrue("given back where it was", shell.reached(5_000) { lib.favorites.value == before })
        assertTrue("the message goes", shell.reached(3_000) { !shell.has("${tag}_unstarred") })
    }

    /** The chooser of Pad Live's second pad, empty, open on my sounds. */
    private fun openPadPick() {
        NativeEngine.sink = BenchEngine()
        h.start(launchChoice = true) { session.edit { PadLive.newProject() } }
        h.awaitTag("launch_continue")
        shell.tap("launch_continue")
        assertTrue("Pad Live opens", shell.reached(30_000) { shell.has("padlive_more") })
        shell.idle(600)
        assertTrue("the pads are ready", shell.reached(30_000) { !h.vm.liveStarting.value })
        compose.runOnIdle { h.vm.clearLive(PAD) }
        assertTrue("the pad is empty", shell.reached(5_000) { h.vm.project.value.live.at(PAD) == null })
        shell.tap("padlive_pad_$PAD")
        myKicks()
    }

    private fun myKicks() {
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_kind_kick")
        shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_shelf_mine")
        assertTrue("two sounds of mine", shell.reached(10_000) { shell.has("padlive_pick_sound_use_1") })
    }

    @Test
    fun aStarTakenOffInThePadLiveChooserIsSaidAndCanBeGivenBack() {
        keep("Coup un", "Coup deux")
        openPadPick()
        lib.mySounds.value.forEach { star(SoundRef.Mine(it.id)) }
        compose.waitForIdle()
        val first = (0..1).first { "Coup un" in shell.textOf("padlive_pick_sound_$it") }
        takenOffAndGivenBack("padlive_pick", "padlive_pick_sound_fav_$first", "Coup un")
    }

    /** A drum sound of the assistant: starred by a touch, taken off by the next. */
    @Test
    fun aStarTakenOffInTheAssistantIsSaidAndCanBeGivenBack() {
        h.start(simple = false)
        openWizardAt { it is StarterWizard.Step.Drum }
        val stars = starTags("wizard_sound_fav_")
        assertTrue("control: sounds with a star", stars.isNotEmpty())
        val star = stars.first()
        val before = lib.favorites.value.size
        compose.onNodeWithTag(star, useUnmergedTree = true).performScrollTo().performClick()
        assertTrue("control: starred", shell.reached(5_000) { lib.favorites.value.size == before + 1 })
        assertTrue("a star given says nothing", !shell.has("wizard_unstarred"))
        val tile = shell.textOf(star.replace("_fav_", "_"))
        takenOffAndGivenBack("wizard", star, tile.substringBefore(" · ").trim(), loose = tile)
    }

    /** A ready-made synth sound, starred in the assistant's parts. */
    @Test
    fun aReadyMadeSoundsStarTakenOffInTheAssistantIsSaidByItsName() {
        h.start(simple = false)
        val part = openWizardAt { it is StarterWizard.Step.Melodic } as StarterWizard.Step.Melodic
        val style = StarterWizard.style(lib.wizard.value.styleId!!)!!
        val sounds = StarterWizard.soundsFor(part.part, style, lib.packs.value.installed)
        val (i, sound) = sounds.withIndex().first { (_, s) -> s.sampled == null && s.multi == null && (SoundLibrary.SYNTH + SoundLibrary.PLAITS).any { it.name == s.name } }
        star(presetMark((if (sound.plaits != null) SoundLibrary.PLAITS else SoundLibrary.SYNTH).first { it.name == sound.name }))
        star(SoundRef.Kit(0))
        takenOffAndGivenBack("wizard", "wizard_part_fav_$i", StarterWizard.shownLabel(sound.name))
    }

    private fun starTags(prefix: String): List<String> = shell.nodes().mapNotNull { n ->
        n.config.getOrElseNullable(androidx.compose.ui.semantics.SemanticsProperties.TestTag) { null }?.takeIf { it.startsWith(prefix) && Regex("_fav_\\d+$").containsMatchIn(it) }
    }

    private fun openWizardAt(at: (StarterWizard.Step) -> Boolean): StarterWizard.Step {
        compose.runOnIdle { lib.openWizard("techno") }
        h.awaitTag("wizard")
        repeat(20) {
            val step = lib.wizard.value.steps.getOrNull(lib.wizard.value.step)
            if (step != null && at(step)) { shell.idle(300); return step }
            compose.runOnIdle { lib.next() }
            compose.waitForIdle()
        }
        error("no such step")
    }

    /** The chooser's « Favoris »: the tile of the app's Kick, then mine. */
    private fun twoKicks(): Pair<Int, Int> {
        assertTrue("the chooser opens", shell.reached(10_000) { shell.has("padlive_pick") })
        shell.tap("padlive_pick_kind_kick")
        if (shell.has("padlive_pick_back")) shell.tap("padlive_pick_back")
        shell.tap("padlive_pick_favorites")
        assertTrue("both", shell.reached(10_000) { shell.has("padlive_pick_sound_use_1") })
        // Starred last, shown first.
        return if (lib.favorites.value.first() == keyOf(SoundRef.Kit(0))) 0 to 1 else 1 to 0
    }

    private fun put(tile: Int) {
        shell.tap("padlive_pick_sound_use_$tile")
        assertTrue("on the pad", shell.reached(20_000) { h.vm.project.value.live.at(PAD) != null && !shell.has("padlive_pick") })
        shell.idle(600)
        shell.tap("padlive_mode_$PAD")
        assertTrue("the pad's settings", shell.reached(5_000) { shell.has("padlive_settings") })
        shell.tap("padlive_change_sound")
    }

    /** The app's Kick on [pad], emptied first, its chooser opened from its square. */
    private fun putOnAnotherPad(pad: Int) {
        if (shell.has("padlive_pick_close")) shell.tap("padlive_pick_close")
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        assertTrue("the pad's settings close", shell.reached(5_000) { !shell.has("padlive_settings") })
        compose.runOnIdle { h.vm.clearLive(pad) }
        assertTrue("emptied", shell.reached(5_000) { h.vm.project.value.live.at(pad) == null })
        shell.tap("padlive_pad_$pad")
        val (app, _) = twoKicks()
        shell.tap("padlive_pick_sound_use_$app")
        assertTrue("on the other pad", shell.reached(20_000) { h.vm.project.value.live.at(pad) != null && !shell.has("padlive_pick") })
        shell.idle(600)
    }

    private fun checked() = (0..1).filter { "✓" in shell.textOf("padlive_pick_sound_$it") }

    /** S-76-4: my sound has the name of one of the app's; the one on the pad is checked, whichever it is, and it alone. */
    @Test
    fun ofTwoSoundsOfOneNameOnlyTheOneOnThePadIsChecked() {
        keep("Kick", "Coup deux")
        openPadPick()
        star(SoundRef.Mine(lib.mySounds.value.first { it.name == "Kick" }.id))
        star(SoundRef.Kit(0))
        val (app, mine) = twoKicks()
        listOf(app, mine).forEach { assertTrue("control: both are « Kick »", shell.textOf("padlive_pick_sound_$it").startsWith("Kick")) }
        put(mine)
        twoKicks()
        assertEquals("mine plays, it alone is checked", listOf(mine), checked())
        put(app)
        twoKicks()
        assertEquals("the app's plays, it alone is checked", listOf(app), checked())
    }

    /** S-76-4: each pad checks the one it plays, not the one last put anywhere. */
    @Test
    fun withANamesakeOnEachOfTwoPadsEachChecksItsOwn() {
        keep("Kick", "Coup deux")
        openPadPick()
        star(SoundRef.Mine(lib.mySounds.value.first { it.name == "Kick" }.id))
        star(SoundRef.Kit(0))
        val (_, mine) = twoKicks()
        put(mine)
        putOnAnotherPad(PAD + 1)
        shell.tap("padlive_mode_$PAD")
        assertTrue("the pad's settings", shell.reached(5_000) { shell.has("padlive_settings") })
        shell.tap("padlive_change_sound")
        twoKicks()
        assertEquals("mine still plays on the first pad, it alone is checked", listOf(mine), checked())
    }

    private companion object {
        const val PAD = 1
    }
}
