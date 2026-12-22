package com.pocketstudio.app.petits

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.guide.GuideActions
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.guide.GuideRoles
import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.guide.guideTracks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** Lot REP-T17-PETITS, the Guide as the app shows it (tour 17). */
@RunWith(RobolectricTestRunner::class)
class RepT17PetitsGuideScreenTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun song(): Project {
        val style = StarterWizard.style("jump_up")!!
        return GuideActions.withBaseline(StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }))
    }

    private fun vmWith(p: Project): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        return RhythmViewModel(app).also { vm -> vm.session.edit { p } }
    }

    private fun await(what: String, ok: () -> Boolean) {
        val end = System.currentTimeMillis() + 60_000
        while (!ok()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "$what: not in time" }
            Thread.sleep(5)
        }
    }

    /** T17-61: the bar's percentage when a melody is added to the song. */
    @Test
    fun theGuidesPercentageDoesNotDropWhenAMelodyIsAdded() {
        val full = song()
        val lead = full.guideTracks().first { it.role == GuideRoles.LEAD }.key.removePrefix("inst:").toInt()
        var p = full.copy(scenes = full.scenes.map { s -> s.copy(trackNotes = s.trackNotes - lead) }, tracks = full.tracks.map { if (it.id == lead) it.copy(notes = NoteClip()) else it })
        GuideAnalyzer.analyze(p).cards.filter { it.applicable && !it.settled }.dropLast(4).forEach { p = GuideActions.skip(p, it.card.id, 500L) }
        val vm = vmWith(p)
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        val before = guide.ui.value.percent
        val total = guide.ui.value.total
        vm.session.edit { cur -> cur.copy(scenes = full.scenes, tracks = full.tracks) }
        await("the melody's cards") { guide.ui.value.total > total }
        assertTrue("the plan alone drops", GuideAnalyzer.analyze(vm.project.value).percent < before)
        assertEquals("the percentage held", before, guide.ui.value.percent)
    }

    /** T17-62: the step that finds nothing to change: said as it is, the Guide on the next one, never « C'est fait ». */
    @Test
    fun aStepWithNothingToChangeIsPassedAndNotSaidDone() {
        val full = song()
        val scenes = full.scenes.take(2).mapIndexed { i, s -> s.copy(name = "Partie ${i + 1}", label = "Partie ${i + 1}") }
        val vm = vmWith(full.copy(scenes = scenes, scene = 0, song = full.song.map { it.copy(scene = it.scene % 2) }))
        val guide = vm.guide
        val notices = ArrayList<String>()
        val job = CoroutineScope(Dispatchers.Unconfined).launch { guide.notices.collect { notices += it } }
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        guide.apply("arr.subtract", "lighten")
        await("the step passed") { vm.project.value.guide.statusOf("arr.subtract") == GuideStatus.SKIPPED }
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200))
        job.cancel()
        assertEquals("one sentence", 1, notices.size)
        assertTrue(notices.single(), "Le Guide passe à la suite." in notices.single())
        assertEquals("nothing done", 0, guide.edits)
    }

    /** T17-63: the option « C'est fait » answers « C'est fait. », not « C'est fait : C'est fait. ». */
    @Test
    fun theOptionDoneIsAnsweredOnce() {
        val vm = vmWith(song())
        val guide = vm.guide
        await("first analysis") { !guide.ui.value.loading && guide.ui.value.next != null }
        val card = GuideAnalyzer.analyze(vm.project.value).cards.first { c -> c.applicable && !c.settled && (c.card.proposals + c.card.elsewhere).any { it.label == "C'est fait" } }.card
        val option = (card.proposals + card.elsewhere).first { it.label == "C'est fait" }
        guide.apply(card.id, option.id)
        await("the answer") { vm.done.value != null }
        assertEquals("C'est fait.", vm.done.value)
        assertEquals("the card is decided", GuideStatus.DONE, vm.project.value.guide.statusOf(card.id))
    }
}
