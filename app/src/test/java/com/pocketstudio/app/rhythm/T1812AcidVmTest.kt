package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.AcidSound
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.guide.GuideAnalyzer
import com.pocketstudio.model.songBars
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/**
 * T18-12, what the 303 says. V2-039: « J'allonge la boucle de la 303 : la durée du morceau ne bouge pas, ou un message dit
 * la nouvelle. » V2-085: « La piste ou un message me dit le nouveau son. »
 */
@RunWith(RobolectricTestRunner::class)
class T1812AcidVmTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private lateinit var vm: RhythmViewModel

    @Before
    fun open() {
        File(app.filesDir, "projects").deleteRecursively()
        vm = RhythmViewModel(app)
        idle(300)
    }

    @After fun tearDown() = idle(3_000)

    private fun idle(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun song(vararg parts: SongPart) {
        vm.session.edit { p -> p.copy(song = parts.toList(), drums = p.drums.copy(steps = 16), acid = p.acid.copy(length = 16)) }
        vm.dismissDone()
        assertNull(vm.done.value)
    }

    @Test
    fun aLongerLineSaysTheSongsNewLength() {
        song(SongPart(scene = 0, repeats = 4))
        val before = GuideAnalyzer.duration(vm.project.value)
        vm.setAcidBars(2)
        val after = GuideAnalyzer.duration(vm.project.value)
        assertNotEquals("the song is longer: the case to say", before, after)
        assertEquals("Ton morceau dure maintenant $after.", vm.done.value)
    }

    @Test
    fun aLengthThatChangesNothingSaysNothing() {
        song(SongPart(scene = 0, repeats = 4, bars = 4))
        val bars = vm.project.value.songBars
        vm.setAcidBars(2)
        assertEquals(bars, vm.project.value.songBars)
        assertNull(vm.done.value)
    }

    /** Without a song, the loop is what the finger just set: nothing more to say. */
    @Test
    fun noSongSaysNothing() {
        song()
        vm.setAcidBars(2)
        assertNull(vm.done.value)
    }

    private fun line(on: Boolean = true) = vm.session.edit { p: Project ->
        p.copy(acid = p.acid.copy(steps = p.acid.steps.mapIndexed { i, s -> s.copy(gate = on && i % 2 == 0) }))
    }

    @Test
    fun aReadyMadeSoundIsNamed() {
        line()
        val now = vm.project.value.acid.sound
        val squelchy = SoundLibrary.ACID.first { it.name == "Squelchy" }
        vm.applyAcidSound(SoundLibrary.withAcidPreset(squelchy.sound, now).sanitized())
        assertEquals("Nouveau son : Squelchy", vm.done.value)
    }

    @Test
    fun aRandomSoundIsSaid() {
        line()
        vm.acidRandomForTest = kotlin.random.Random(7)
        vm.randomAcid()
        assertTrue("nothing said: ${vm.done.value}", vm.done.value.orEmpty().startsWith("Nouveau son : "))
    }

    @Test
    fun theSameSoundSaysNothing() {
        vm.applyAcidSound(vm.project.value.acid.sound)
        assertNull(vm.done.value)
        assertEquals(AcidSound().values().size, vm.project.value.acid.sound.values().size)
    }
}
