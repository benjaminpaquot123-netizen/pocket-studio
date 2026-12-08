package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.session.songChordsStrip
import com.pocketstudio.model.ChordTrack
import com.pocketstudio.model.Harmony
import com.pocketstudio.model.Progression
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scale
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.model.switchScene
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File

/**
 * DIALOG-71: « Quand j'applique une suite d'accords au morceau, la carte des accords montre la nouvelle suite. »
 * Seats C b#36 and F a#29: two 1-bar parts, Do Sol La m Fa applied, the card still read « B Do A Do ».
 */
@RunWith(RobolectricTestRunner::class)
class C04ChordCardShowsNewSuiteTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    @Test
    fun shortPartsTakeTheSuiteInTurnAndTheCardShowsIt() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        vm.session.edit { Project(harmony = Harmony(0, Scale.Major), scenes = listOf(Scene(), Scene()), song = listOf(SongPart(1), SongPart(0))).switchScene(0) }
        val english = com.pocketstudio.app.settings.SettingsStore.state.value.englishNotes
        val before = songChordsStrip(vm.project.value, english)
        vm.tryProgression(Progression.Pop)
        vm.applyChords()
        val p = vm.project.value
        val card = songChordsStrip(p, english)
        val pop = ChordTrack.degreesOf(p, Progression.Pop).map { ChordTrack.name(p, it, english) }
        // The card reads the suite in the song's order: first part Do, second part Sol.
        assertEquals(listOf(pop[0]), card[0].second)
        assertEquals(listOf(pop[1]), card[1].second)
        assert(card != before) { "card unchanged: $card" }
        assertEquals(tr("Fait : accords du morceau %s", "${pop[0]} ${pop[1]}"), vm.done.value)
    }

    @Test
    fun aPartAsLongAsTheSuiteStillStartsOnItsFirstChord() {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app)
        val long = Scene().let { it.copy(drums = it.drums.withSteps(64)) }
        vm.session.edit { Project(harmony = Harmony(0, Scale.Major), scenes = listOf(Scene(), long, Scene()), song = listOf(SongPart(0), SongPart(1), SongPart(2))).switchScene(0) }
        assertEquals(4, ChordTrack.bars(vm.project.value, 1))
        vm.tryProgression(Progression.Pop)
        vm.applyChords()
        val p = vm.project.value
        val pop = ChordTrack.degreesOf(p, Progression.Pop)
        assertEquals(pop.take(1), ChordTrack.chordsOf(p, 0))
        assertEquals(pop, ChordTrack.chordsOf(p, 1))
        // After a part that holds the whole suite, the next short part starts it again.
        assertEquals(pop.take(1), ChordTrack.chordsOf(p, 2))
    }
}
