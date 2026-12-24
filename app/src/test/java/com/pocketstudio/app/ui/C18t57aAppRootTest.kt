package com.pocketstudio.app.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.lifecycle.ViewModelProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.generate.GenerateViewModel
import com.pocketstudio.app.library.SoundLibraryViewModel
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.app.nav.AppHarness
import com.pocketstudio.app.nav.appViewModelsOfThisTest
import com.pocketstudio.model.PadMode
import com.pocketstudio.app.playback.PlaybackService
import com.pocketstudio.app.projects.AppViewModels
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.rhythm.chosenKitId
import com.pocketstudio.model.LiveClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StudioDrums
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Lot C18T-57a: what finished lots left to do in AppRoot.kt (lots 26, 32, 40, 65, 66). */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xhdpi")
class C18t57aAppRootTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    private val h = AppHarness(compose)

    @After fun end() {
        h.finish()
        I18n.lang = Lang.FR
    }

    private fun tap(tag: String) {
        h.awaitTag(tag)
        val node = compose.onNodeWithTag(tag)
        runCatching { node.performScrollTo() }
        node.performClick()
        compose.waitForIdle()
    }

    private fun there(tag: String) = compose.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun texts(): List<String> = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        .fetchSemanticsNodes().flatMap { n -> n.config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } }

    // Lot 26: the length chosen on the Live page is a choice, as in Pad Live's sheet. (The Structure page's pads never show:
    // arrangeOnly in the full mode, hidden in the simple one.)

    private fun RhythmViewModel.hitMadeALoop() {
        livePadsSoundingForTest = emptySet()
        session.edit { p -> p.copy(live = p.live.withAt(0, LiveClip("coup.wav", "Coup", beats = 1, oneShot = true))) }
        padLive.setMode(0, PadMode.HOLD)
    }

    private fun oneBeatStays() {
        tap("live_beats_2")
        tap("live_beats_1")
        assertEquals(1, h.vm.project.value.live.at(0)!!.beats)
        compose.runOnUiThread { h.vm.padLive.setMode(0, PadMode.LOOP) }
        compose.waitForIdle()
        assertEquals("the beat chosen here stays a beat", 1, h.vm.project.value.live.at(0)!!.beats)
    }

    @Test
    fun oneBeatChosenOnTheLivePageStaysOneBeat() {
        h.start()
        compose.runOnUiThread { h.vm.hitMadeALoop() }
        tap("tab_Live")
        tap("live_tab_Pads")
        h.awaitTag("live_full_pad_0")
        compose.onNodeWithTag("live_full_pad_0").performTouchInput { longClick() }
        compose.waitForIdle()
        tap("live_chooser_settings")
        oneBeatStays()
    }

    // Lot 65, C18-rythme-254: the kits' sheet opened from « Changer le son » marks the kit in use.

    @Test
    fun theKitsSheetOfChangerLeSonMarksTheKitInUse() {
        h.start(simple = true)
        val studio = StudioDrums
        val kit808 = studio.KITS_808.first()
        val kit = "kit808:$kit808"
        compose.runOnUiThread { h.vm.session.edit { studio.with808Kit(it, kit808)!! } }
        compose.waitForIdle()
        assertEquals("the kit is in use", kit, chosenKitId(h.vm.project.value))
        tap("tab_simple_Morceau")
        tap("simple_track_drums")
        h.awaitTag("kit_choice_$kit")
        assertTrue("$kit is marked", compose.onNodeWithTag("kit_choice_$kit").fetchSemanticsNode().config.getOrNull(SemanticsProperties.Selected) == true)
    }

    // Lot 66, V1-150: a pad's name in Korean, its number said once.

    private fun koreanPadFive() {
        h.start(lang = Lang.KO)
        compose.runOnUiThread {
            h.vm.session.edit { p ->
                p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 4) l.copy(sample = PadSample("clap.wav", "Clap (pad 5)")) else l }))
            }
            h.vm.selectPad(4)
        }
        compose.waitForIdle()
        tap("tab_Sons")
        if (there("sons_Rythme")) tap("sons_Rythme")
    }

    @Test
    fun theLibraryNamesThePadOnceInKorean() {
        koreanPadFive()
        tap("open_library")
        val said = tr("Pour %s", tr("le pad %1\$d (%2\$s)", 5, "클랩"))
        assertTrue("« $said » is said; for the pad: ${texts().filter { "5" in it }}", said in texts())
    }

    @Test
    fun theEffectsNameThePadOnceInKorean() {
        koreanPadFive()
        tap("pad_effects")
        val said = tr("Effets · %s", tr("pad %1\$d (%2\$s)", 5, "클랩"))
        assertTrue("« $said » is said; for the pad: ${texts().filter { "5" in it }}", said in texts())
    }

    // Lot 32: a demo that cannot be heard in « Mes projets » says so.

    private val trouble = "Cette écoute n'a pas pu être préparée : réessaie dans un instant."

    private fun demoIn(plays: Boolean): SoundLibraryViewModel {
        h.appViewModelsOfThisTest()
        val library = ViewModelProvider(compose.activity)[SoundLibraryViewModel::class.java]
        library.demoSync = {}
        library.playForTest = { _, _ -> plays }
        library.kitCache[0] = Pcm(FloatArray(2 * 48_000) { 0.3f }, 2, 48_000)
        h.start(simple = true)
        tap("top_projects")
        compose.runOnUiThread { library.preview(SoundRef.Kit(0)) }
        return library
    }

    @Test
    fun aPreviewThatFailsInMyProjectsIsSaid() {
        val library = demoIn(plays = false)
        compose.waitUntil(15_000) { library.packs.value.message == trouble }
        compose.waitForIdle()
        assertTrue("it is said over « Mes projets »", trouble in texts())
        tap("projects_play_failed_ok")
        assertFalse("« Compris » closes it", trouble in texts())
        assertEquals(null, library.packs.value.message)
    }

    /** One that failed earlier, elsewhere: « Mes projets » does not speak of it on opening. */
    @Test
    fun anOldFailedPreviewIsNotSaidOnOpeningMyProjects() {
        h.appViewModelsOfThisTest()
        val library = ViewModelProvider(compose.activity)[SoundLibraryViewModel::class.java]
        library.demoSync = {}
        library.playForTest = { _, _ -> false }
        library.kitCache[0] = Pcm(FloatArray(2 * 48_000) { 0.3f }, 2, 48_000)
        h.start(simple = true)
        compose.runOnUiThread { library.preview(SoundRef.Kit(0)) }
        compose.waitUntil(15_000) { library.packs.value.message == trouble }
        tap("top_projects")
        compose.waitForIdle()
        assertFalse("an old failure is said over « Mes projets »", trouble in texts())
    }

    @Test
    fun controlAPreviewThatPlaysSaysNothing() {
        val library = demoIn(plays = true)
        compose.waitUntil(15_000) { library.playing.value != null }
        compose.waitForIdle()
        assertFalse(trouble in texts())
        compose.runOnUiThread { library.stopPreview() }
    }

    // Lot 40: a call that stops the song is said on the screen.

    private val taken = "Un appel ou une autre appli a pris le son : la lecture s'est arrêtée."

    @Suppress("UNCHECKED_CAST")
    private fun stop(why: String) {
        val f = PlaybackService::class.java.getDeclaredField("_stopRequests").apply { isAccessible = true }
        compose.runOnUiThread { (f.get(null) as MutableSharedFlow<String>).tryEmit(why) }
        compose.waitForIdle()
    }

    /** The service's own word for a call: the screen listens for it. */
    private fun call(): String = PlaybackService::class.java.getDeclaredField("SOUND_TAKEN").apply { isAccessible = true }.get(null) as String

    @Test
    fun aCallThatStopsTheSongIsSaid() {
        h.start(simple = true)
        stop(call())
        assertTrue("said on the screen", taken in texts())
        tap("notice_close")
        assertFalse("closed", taken in texts())
    }

    @Test
    fun controlHeadphonesPulledOutSayNothingOfACall() {
        h.start(simple = true)
        stop("casque débranché")
        assertFalse(taken in texts())
    }

    private fun studioFocus(on: Boolean) {
        compose.runOnUiThread {
            val watched = compose.activity.window.decorView.viewTreeObserver
            android.view.ViewTreeObserver::class.java.getDeclaredMethod("dispatchOnWindowFocusChange", Boolean::class.javaPrimitiveType)
                .apply { isAccessible = true }.invoke(watched, on)
        }
        compose.waitForIdle()
    }

    /** The app's own players take the sound too: no call is to blame. */
    @Test
    fun aFileHeardInMyExportsIsNotACall() {
        h.start(simple = true)
        tap("tab_simple_Envoyer")
        tap("share_my_exports")
        h.awaitTag("my_exports_close")
        // A phone gives the touch to the window on top; Robolectric does not, so it is done here.
        studioFocus(false)
        stop(call())
        tap("my_exports_close")
        studioFocus(true)
        assertFalse("the window is closed", there("my_exports_close"))
        assertFalse("a call is blamed for the file heard", taken in texts())
    }

    @Test
    fun aGeneratedSoundHeardIsNotACall() {
        h.start(simple = true)
        val generate = GenerateViewModel::class.java
        val vm = ViewModelProvider(AppViewModels.of(compose.activity))[generate]
        @Suppress("UNCHECKED_CAST")
        val playing = generate.getDeclaredField("_playing").apply { isAccessible = true }.get(vm) as MutableStateFlow<Boolean>
        compose.runOnUiThread { playing.value = true }
        stop(call())
        assertFalse("a call is blamed for the sound made here", taken in texts())
    }
}
