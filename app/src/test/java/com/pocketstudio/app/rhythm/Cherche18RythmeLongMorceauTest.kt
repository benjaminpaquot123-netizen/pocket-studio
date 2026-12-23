package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.model.AutoTarget
import com.pocketstudio.model.AutomationLane
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.ProjectStore
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SongVersion
import com.pocketstudio.model.fadeOut
import com.pocketstudio.model.withVersionKept
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** CHERCHE-18, zone « rythme »: what is said of a fade past bar 256, and of a version taken back without its curves. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeLongMorceauTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    private fun song(parts: Int) = Project(drums = DrumPattern().toggle(0, 0).toggle(5, 2)).sanitized()
        .let { p -> p.copy(song = List(parts) { SongPart(0, bars = 100) }).sanitized() }

    private fun opened(p: Project): RhythmViewModel {
        File(app.filesDir, "projects").deleteRecursively()
        ProjectStore(File(app.filesDir, "projects")).save(RhythmViewModel.PROJECT_ID, p)
        com.pocketstudio.app.projects.CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
        val vm = RhythmViewModel(app)
        repeat(100) {
            if (vm.project.value.song.size == p.song.size) return vm
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(50))
            Thread.sleep(10)
        }
        error("the song never opened")
    }

    private fun said(vm: RhythmViewModel) = listOfNotNull(vm.notice.value, vm.done.value).joinToString(" | ")

    private fun faded(parts: Int): Pair<Int, String> {
        val vm = opened(song(parts))
        vm.partIntent(parts - 1, PartIntent.FadeOut)
        return vm.project.value.automation.size to said(vm)
    }

    @Test
    fun control_aFadeInAShortSongIsMade() = faded(2).let { (curves, said) -> assertTrue("$curves: $said", curves == 1 && "16 courbes" !in said) }

    @Test
    fun aFadePastBar256DoesNotSayTheSixteenCurvesAreTaken() =
        faded(4).let { (curves, said) -> assertFalse("$curves curves: $said", "16 courbes" in said) }

    private fun back(since: Int): Pair<Boolean, String> {
        val kept = song(1).fadeOut(0).withVersionKept(SongVersion.RESTORE, 1L)
        val lanes = (0 until since).map { AutomationLane(AutoTarget(AutoTarget.SEND, it % 8, it / 8)).withPoint(0, 0.5f) }
        val vm = opened(kept.copy(automation = lanes).sanitized())
        vm.restoreSongVersion(0)
        return vm.project.value.automation.any { it.target == AutoTarget.masterVolume() } to said(vm)
    }

    @Test
    fun control_aVersionTakenBackHasItsFade() = back(15).let { (fade, said) -> assertTrue(said, fade) }

    @Test
    fun aVersionTakenBackWithoutItsFadeSaysSo() = back(16).let { (fade, said) -> assertTrue(said, fade || "courbe" in said) }
}
