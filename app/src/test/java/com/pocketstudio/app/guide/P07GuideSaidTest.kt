package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideLibrary
import com.pocketstudio.model.guide.GuideLevels
import com.pocketstudio.model.guide.GuideMeasures
import com.pocketstudio.model.guide.GuideRoles
import com.pocketstudio.model.guide.GuideSignatures
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.guide.guideTracks
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.ui.PocketStudioTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot P-07: what the Guide answers to a touch (V2-190, V2-191, V2-384, V1-179, C18-tuto-07). */
@RunWith(RobolectricTestRunner::class)
class P07GuideSaidTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val scope: CoroutineScope = MainScope()
    private val said = ArrayList<String>()

    @After fun close() = scope.cancel()

    private fun song(id: String): Project {
        val style = StarterWizard.style(id)!!
        return StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() })
    }

    private fun idle(ms: Long) = repeat((ms / 50).toInt()) { shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50)); Thread.sleep(5) }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    private lateinit var vm: RhythmViewModel

    private fun guideOn(p: Project, measurer: (suspend (Project) -> GuideMeasures?)? = null): GuideViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app).also { it.session.edit { p } }
        return GuideViewModel(vm.session, scope, measurer = measurer, said = { said += it })
            .also { g -> await("analysis") { !g.ui.value.loading && g.ui.value.cards.isNotEmpty() } }
    }

    private fun firstWith(p: Project, option: (com.pocketstudio.model.guide.GuideProposal) -> Boolean): Pair<String, String> =
        GuideLibrary.forProject(p).cards.firstNotNullOf { c -> c.proposals.firstOrNull(option)?.let { c.id to it.id } }

    /** V2-190. */
    @Test
    fun keepingTheTempoIsSaidWithTheSongsOwnTempo() {
        val p = Project(tempoBpm = 120.0)
        val guide = guideOn(p)
        val (card, option) = firstWith(p) { "{bpm}" in it.label }
        guide.apply(card, option)
        await("said") { said.isNotEmpty() }
        assertEquals(listOf("C'est fait : Garder 120 BPM."), said.map { it.replace('\u00a0', ' ') })
    }

    /** V2-191. */
    @Test
    fun plusTardIsSaidPutOffNotDone() {
        val p = song("jump_up")
        val guide = guideOn(p)
        val (card, option) = firstWith(p) { it.action.type == com.pocketstudio.model.guide.GuideAction.LATER }
        guide.apply(card, option)
        await("said") { said.isNotEmpty() }
        assertEquals(listOf("Mis de côté : tu y reviendras plus tard."), said)
        assertEquals(GuideStatus.LATER, vm.project.value.guide.statusOf(card))
    }

    /** V2-384 (already done: the proof). */
    @Test
    fun aStepSkippedIsSaidSkippedNeverDone() {
        val guide = guideOn(song("jump_up"))
        val card = guide.ui.value.next!!.id
        guide.skip(card)
        await("skipped") { guide.ui.value.cards[card]?.status == GuideStatus.SKIPPED && guide.ui.value.next?.id != card }
        assertEquals(listOf("Sauté : le Guide passe à la suite."), said)
        compose.setContent { PocketStudioTheme { GuideCard(guide.ui.value.cards.getValue(card), null, GuidePanelActions()) } }
        compose.onNodeWithTag("guide_card_status", useUnmergedTree = true).assertTextEquals(guideMark(GuideStatus.SKIPPED) + " sauté")
    }

    /** V1-179 (already done: the proof). */
    @Test
    fun changingASoundTicksTheStepAndTheNextOneShows() {
        val begun = GuideStart.begin(song("house"), GuideStart.FIRST)
        val before = GuideLibrary.forProject(begun).cards.map { it.id }.takeWhile { it != "start.sound" }
        val guide = guideOn(begun.copy(guide = before.fold(begun.guide) { g, c -> g.withStatus(c, GuideStatus.DONE, 1L, "keep") }))
        await("on the sound's step") { guide.ui.value.next?.id == "start.sound" }
        vm.session.edit { p -> p.withTrack(p.track(0).let { it.copy(synth = it.synth.with(0, (it.synth.get(0) + 0.3f) % 1f)) }) }
        await("the next step") { guide.ui.value.next?.id != "start.sound" }
        assertEquals(GuideStatus.DONE_ELSEWHERE, guide.ui.value.cards["start.sound"]?.status)
        assertNotEquals(null, guide.ui.value.next)
    }

    /** C18-tuto-07 (already done: the proof). */
    @Test
    fun aChoiceTouchedTwiceIsMadeAndSaidOnce() {
        val guide = guideOn(song("jump_up"))
        val before = vm.project.value.mixer.channels.map { it.pan }
        guide.apply("mix.pans", "place")
        guide.apply("mix.pans", "place")
        await("placed") { vm.project.value.mixer.channels.map { it.pan } != before }
        idle(1_500)
        assertEquals("$said", 1, said.size)
        assertEquals(1, guide.edits)
    }

    /** V2-386, read again: a track still away after « Placer »: not said done, the next touch is asked for; « Ça sonne déjà juste » ends it. */
    @Test
    fun placingThatLeavesATrackAwayAsksForOneMoreTouch() {
        val p = song("jump_up")
        val tracks = p.guideTracks()
        val kick = tracks.first { it.role == GuideRoles.KICK }.key
        val pad = tracks.first { it.name == "Nappe" }
        val start = p.mixer.channels[pad.channel].volume
        val guide = guideOn(p) { q ->
            val heard = -5f + GuideLevels.faderDb(q.mixer.channels[pad.channel].volume) - GuideLevels.faderDb(start)
            GuideMeasures(at = 1L, tracks = mapOf(kick to -10f, pad.key to heard), signature = GuideSignatures.sound(q))
        }
        guide.apply("mix.balance", "balance")
        await("placed and measured again") { said.isNotEmpty() && guide.measureCount == 2 && guide.ui.value.measured }
        assertEquals(GuideStatus.TODO, guide.ui.value.cards["mix.balance"]?.status)
        assertEquals(listOf("Les pistes se rapprochent de leur place. Touche encore « Placer chaque piste pour moi » pour finir."), said)
        guide.apply("mix.balance", "keep")
        await("kept") { guide.ui.value.cards["mix.balance"]?.status == GuideStatus.DONE }
        assertEquals("$said", 2, said.size)
        assertEquals("C'est fait : Ça sonne déjà juste.", said.last())
    }
}
