package com.pocketstudio.app.live

import android.app.Application
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.app.ui.liveActionsOf
import com.pocketstudio.model.AcidPattern
import com.pocketstudio.model.AcidStep
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.EffectType
import com.pocketstudio.model.Insert
import com.pocketstudio.model.LiveState
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.ui.PocketStudioTheme
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Lot C18T-17: the Live effects and their pads XY (TalkBack, two fingers, small phones, words). */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t17LiveTest {
    @get:Rule
    val compose = createComposeRule()

    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun freshVm(): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm ->
            vm.toggleHit(0, 0)
            while (vm.project.value.instrumentTracks.size < 2) vm.addTrack()
            vm.session.edit { it.copy(acid = AcidPattern(steps = List(AcidPattern.MAX_STEPS) { s -> AcidStep(gate = s % 4 == 0) })) }
        }
    }

    @Composable
    private fun Page(vm: RhythmViewModel, tab: LivePanelTab, state: LiveState) {
        val p by vm.project.collectAsState()
        val fx by vm.liveFx.collectAsState()
        val chops by vm.liveChops.collectAsState()
        LiveScreen(LiveScreenUi(p, state, clock = 5, playing = true, chops = chops, fx = fx), liveActionsOf(vm), initialTab = tab)
    }

    private fun show(vm: RhythmViewModel, tab: LivePanelTab = LivePanelTab.Effets, state: LiveState = LiveState.on(0)) =
        compose.setContent { PocketStudioTheme { Page(vm, tab, state) } }

    private fun choose(tag: String) {
        compose.onNodeWithTag(tag).performSemanticsAction(SemanticsActions.OnClick)
        compose.waitForIdle()
    }

    private fun action(tag: String, name: String) {
        val list = compose.onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
        compose.runOnIdle { list.first { it.label == name }.action() }
        compose.waitForIdle()
    }

    private fun sends(vm: RhythmViewModel) = vm.project.value.mixer.channels[0].sends.take(2).map { Math.round(it * 100) }

    /** TalkBack on « Espace » of the drums: a step up and one right, then « Remettre ». */
    @Test
    fun putBackWorksOnTheSpacePadOfATrack() {
        val vm = freshVm()
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_SPACE")
        val before = sends(vm)
        val tag = "live_xy_sends_${SongPart.DRUMS}"
        action(tag, "↑ Plus d'écho")
        action(tag, "Plus de réverbe →")
        assertNotEquals("the steps move the sends", before, sends(vm))
        action(tag, "Remettre")
        assertEquals("« Remettre » done, the sends", before, sends(vm))
    }

    /** Witness: the same on « Son cassé ». */
    @Test
    fun putBackWorksOnTheBrokenSoundPadOfATrack() {
        val vm = freshVm()
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_CRUSH")
        fun macros() = vm.project.value.mixer.channels[0].macros.map { Math.round(it * 100) }
        val before = macros()
        val tag = "live_xy_crush_${SongPart.DRUMS}"
        action(tag, "Sale →")
        assertNotEquals(before, macros())
        action(tag, "Remettre")
        assertEquals(before, macros())
    }

    /** A finger dragging on the drums' « Espace », another finger touches another track's chip: that track is not changed by the drag. */
    @Test
    fun theDragStaysOnItsTrack() {
        val vm = freshVm()
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_SPACE")
        val other = liveColumnsOf(vm.project.value).first { it.channel != 0 && it.key != SongPart.ACID }
        val before = vm.project.value.mixer.channels[other.channel].sends
        compose.onNodeWithTag("live_xy_sends_${SongPart.DRUMS}").performScrollTo().performTouchInput { down(center); moveBy(androidx.compose.ui.geometry.Offset(40f, 0f)) }
        choose("live_fx_${other.key}")
        compose.onNodeWithTag("live_xy_sends_${other.key}").performTouchInput { moveBy(androidx.compose.ui.geometry.Offset(60f, -60f)); up() }
        compose.waitForIdle()
        assertEquals("sends of the track whose chip was only touched", before, vm.project.value.mixer.channels[other.channel].sends)
    }

    /** The three « Sans … » buttons of « Tenu »: their heights as laid out, in dp (in a page that scrolls, whole even when below). */
    private fun killHeights(): List<Int> {
        val vm = freshVm()
        show(vm)
        compose.onNodeWithTag("live_page_HOLDS").performClick()
        compose.waitForIdle()
        return (0..2).map { i -> compose.onNodeWithTag("live_kill_$i").fetchSemanticsNode().size.let { (it.height / compose.density.density).toInt() } }
    }

    /** Scrolled to if need be, the last row is really on screen. */
    private fun cutsCanBeReached() = (0..2).forEach { i -> compose.onNodeWithTag("live_kill_$i").performScrollTo().assertIsDisplayed() }

    /** On a usual phone the page fits: a finger that slides a little while it holds keeps its effect. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun aFingerThatSlidesALittleKeepsItsEffectOnAUsualPhone() {
        val vm = freshVm()
        show(vm)
        choose("live_page_HOLDS")
        compose.onNodeWithTag("live_hold_chop").performTouchInput {
            down(center)
            repeat(5) { moveBy(androidx.compose.ui.geometry.Offset(0f, -4f * density)) }
        }
        compose.waitForIdle()
        assertTrue("still held", vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
        compose.onNodeWithTag("live_hold_chop").performTouchInput { up() }
        compose.waitForIdle()
        assertEquals("let go", false, vm.liveFx.value.on(AutoTarget.LIVE_CHOP))
    }

    /** Whatever the panel's height, to the pixel: the page scrolls only once its buttons are at their smallest (48 dp). */
    @Test
    @Config(qualifiers = "w411dp-h890dp-420dpi")
    fun theHeldPageNeverScrollsForARoundedPixel() {
        val vm = freshVm()
        val px = mutableStateOf(0)
        val state = LiveFxState().also { it.page = LivePage.HOLDS }
        val density = app.resources.displayMetrics.density
        val ui = LiveScreenUi(vm.project.value, LiveState.on(0))
        compose.setContent {
            PocketStudioTheme { LiveFx(ui, emptyList(), LiveActions(), Modifier.height((px.value / density).dp), state) }
        }
        val scrolling = mutableListOf<Int>()
        var fitted = 0
        for (h in (260 * density).toInt()..(310 * density).toInt() step 1) {
            px.value = h
            compose.waitForIdle()
            val range = compose.onNode(
                SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and hasAnyDescendant(hasTestTag("live_holds")),
            ).fetchSemanticsNode().config[SemanticsProperties.VerticalScrollAxisRange]
            val button = compose.onNodeWithTag("live_hold_brake").fetchSemanticsNode().size.height
            if (range.maxValue() == 0f) fitted++
            if (range.maxValue() > 0f && button > (48 * density).toInt() + 1) scrolling += h
        }
        assertTrue("witness: some heights fit", fitted > 0)
        assertEquals("panel heights (px) that scroll with room left in the buttons", emptyList<Int>(), scrolling)
    }

    /** Witness: on a tall phone, the three buttons are whole. */
    @Test
    @Config(qualifiers = "w400dp-h1100dp-xxhdpi")
    fun theCutsAreWholeOnATallPhone() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
    }

    /** The same on a small phone, then lying down. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theCutsAreWholeOnAUsualPhone() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
    }

    @Test
    @Config(qualifiers = "w360dp-h640dp-xxhdpi")
    fun theCutsAreWholeOnASmallPhone() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
        cutsCanBeReached()
    }

    @Test
    @Config(qualifiers = "w800dp-h360dp-land-xxhdpi")
    fun theCutsAreWholeLyingDown() {
        val h = killHeights()
        assertTrue("heights in dp of « Sans graves / médiums / aigus »: $h", h.all { it >= 44 })
        cutsCanBeReached()
    }

    private fun filter(label: String) = action("xy_pad", label)

    /** TalkBack: a first step to the low-pass moves the filter, not the resonance. */
    @Test
    fun theFirstStepOfTheFilterLeavesTheResonance() {
        val vm = freshVm()
        show(vm)
        filter("← Passe-bas")
        assertEquals("the resonance, never asked for", 0.3f, vm.liveFx.value.value(AutoTarget.LIVE_RESONANCE, 0.3f), 0.001f)
    }

    /** The lock on, a track's chopper held, another track chosen by another finger: the unlock frees the first track. */
    @Test
    fun aTrackChopperHeldThroughATrackChangeIsFreedByTheUnlock() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        choose("live_fx_acid")
        compose.onNodeWithTag("live_track_chop_acid").performScrollTo().performTouchInput { down(center) }
        // P-47, S-17-2: « Je fais défiler les effets du Live en partant d'un bouton : l'effet ne s'allume pas » : on a page
        // that scrolls, a finger is a press once it has stayed a moment.
        compose.mainClock.advanceTimeBy(100)
        compose.waitForIdle()
        assertEquals("held", 1, vm.liveChops.value.size)
        choose("live_fx_drums")
        compose.onNodeWithTag("live_track_chop_drums").performTouchInput { up() }
        compose.waitForIdle()
        choose("live_lock")
        assertEquals("tracks still chopped, unlocked", emptySet<Int>(), vm.liveChops.value)
    }

    /** TalkBack, the lock on: « Remettre » puts the DJ filter back, without a padlock. */
    @Test
    fun putBackWithTheLockOnDoesNotLockTheFilter() {
        val vm = freshVm()
        show(vm)
        choose("live_lock")
        fun custom(label: String) {
            val list = compose.onNodeWithTag("xy_pad").fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()
            val action = list.firstOrNull { it.label == label } ?: error("no « $label » in ${list.map { it.label }}")
            compose.runOnIdle { action.action() }
            compose.waitForIdle()
        }
        val first = compose.onNodeWithTag("xy_pad").fetchSemanticsNode().config.getOrNull(SemanticsActions.CustomActions).orEmpty()[1].label
        custom(first)
        custom("Remettre")
        assertEquals("locks after « Remettre »", emptySet<Int>(), vm.liveFx.value.locks)
    }

    /** The countdown of a tap that ended with ■ does not come back when the music starts again. */
    @Test
    fun aCountdownEndedByStopDoesNotComeBack() {
        var clock = 100
        val wait = StartWait { clock }
        wait.arm(16)
        clock = -1
        assertEquals("stopped", null, wait.left())
        clock = 0
        assertEquals("nothing waits any more", null, wait.left())
    }

    /** « Remettre » on the Wobble pad of a track: its two knobs back to the effect's own start. */
    @Test
    fun putBackWorksOnTheWobblePadOfATrack() {
        val vm = freshVm()
        val start = Insert.of(EffectType.WOBBLE)
        vm.session.edit { p ->
            val c = p.mixer.channels[0]
            p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, x -> if (i == 0) c.copy(inserts = listOf(start) + c.inserts.drop(1)) else x }))
        }
        show(vm)
        choose("live_fx_${SongPart.DRUMS}")
        choose("live_xy_mode_WOBBLE")
        fun knobs() = vm.project.value.mixer.channels[0].inserts[0].params.take(2).map { Math.round(it * 100) }
        val before = knobs()
        val tag = "live_xy_wobble_${SongPart.DRUMS}"
        action(tag, "Rapide →")
        action(tag, "↑ Plus profond")
        assertNotEquals(before, knobs())
        action(tag, "Remettre")
        assertEquals("« Remettre » done, the wobble's knobs", before, knobs())
    }

    /** V1-254: the arrow, the padlock and the wheel each show their word, whole, in the panel's header. */
    @Test
    @Config(qualifiers = "w360dp-h780dp-xxhdpi")
    fun theArrowThePadlockAndTheWheelHaveTheirWord() {
        show(freshVm())
        assertEquals(listOf("Remettre", "Verrou", "Régler"), toolWords())
    }

    /** The same row on a wide panel (full-screen pads): the wheel has its word there too. */
    @Test
    @Config(qualifiers = "w400dp-h890dp-xxhdpi")
    fun theWheelHasItsWordOnAWidePanelToo() {
        compose.setContent { PocketStudioTheme { LiveFxSafety(LiveScreenUi(freshVm().project.value, LiveState.on(0)), LiveActions(), LiveFxState()) } }
        assertEquals(listOf("Tout remettre", "Verrouiller", "Régler"), toolWords())
    }

    /** The words drawn whole in the three tools (« ✂ » after a word that is cut, null: no word). */
    private fun toolWords(): List<String?> = listOf("live_reset", "live_lock", "live_fx_settings").map { tag ->
        val texts = compose.onAllNodes(hasAnyAncestor(hasTestTag(tag)) and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text), useUnmergedTree = true)
        texts.fetchSemanticsNodes().firstOrNull()?.let { node ->
            val laid = ArrayList<TextLayoutResult>()
            node.config[SemanticsActions.GetTextLayoutResult].action!!(laid)
            node.config[SemanticsProperties.Text].joinToString("") + if (laid[0].hasVisualOverflow || laid[0].isLineEllipsized(0)) " ✂" else ""
        }
    }
}
