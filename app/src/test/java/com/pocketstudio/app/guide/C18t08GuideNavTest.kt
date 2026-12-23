package com.pocketstudio.app.guide

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.rhythm.RhythmViewModel
import com.pocketstudio.model.AudioClip
import com.pocketstudio.model.AudioTrack
import com.pocketstudio.model.LiveSlots
import com.pocketstudio.model.Note
import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.Remix
import com.pocketstudio.model.RemixCell
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.StemMix
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.allScenes
import com.pocketstudio.model.copySceneTo
import com.pocketstudio.model.track
import com.pocketstudio.model.withTrack
import com.pocketstudio.model.guide.GuideStart
import com.pocketstudio.model.guide.GuideStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration

/** C18T-08 (V1-068, V1-067): the Guide proposes the melody's sound only when a melody plays, and hears the remix's own drums. */
@RunWith(RobolectricTestRunner::class)
class C18t08GuideNavTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val scope: CoroutineScope = MainScope()

    @After fun close() = scope.cancel()

    private fun song(id: String, parts: Set<StarterWizard.Part>): Project {
        val style = StarterWizard.style(id)!!
        val sounds = StarterWizard.defaultParts(style).filter { it in parts }.associateWith { StarterWizard.soundsFor(it, style).first() }
        return GuideStart.begin(StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood, sounds), GuideStart.FIRST)
    }

    private fun uiOf(p: Project): GuideUi {
        File(app.filesDir, "projects").deleteRecursively()
        val vm = RhythmViewModel(app).also { it.session.edit { p } }
        val guide = GuideViewModel(vm.session, scope)
        val end = System.currentTimeMillis() + 60_000
        while (guide.ui.value.loading || guide.ui.value.cards.isEmpty()) {
            shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(100))
            check(System.currentTimeMillis() < end) { "analysis: not in time" }
            Thread.sleep(5)
        }
        return guide.ui.value
    }

    private fun melodyButtons(ui: GuideUi) = ui.cards.values.flatMap { c -> (c.options + c.elsewhere).filter { it.opens == "sounds.main" }.map { "${c.id}/${it.id}" } }

    private fun go(p: Project) = GuideNav.go(GuideOpen("sounds.main", "song"), p, simple = true)

    /** « Je touche « Son de la mélodie » : le son de la mélodie s'ouvre ; sans mélodie, le bouton n'est pas proposé. » */
    @Test
    fun sansMelodieLeBoutonNEstPasPropose() {
        for (parts in listOf(setOf(StarterWizard.Part.Pad), setOf(StarterWizard.Part.Bass), setOf(StarterWizard.Part.Pad, StarterWizard.Part.Bass))) {
            val p = song("house", parts)
            assertFalse("$parts: chords or a bass open as the melody (${go(p)})", go(p) is GuideGo.Sound)
            val ui = uiOf(p)
            assertTrue("$parts: the card is there", "start.sound" in ui.cards)
            assertEquals("$parts: a button for a melody there is not", emptyList<String>(), melodyButtons(ui))
        }
    }

    @Test
    fun avecUneMelodieLeBoutonOuvreSonSon() {
        val p = song("house", StarterWizard.Part.entries.toSet())
        val lead = p.tracks.first { it.name == "Lead" }
        assertEquals(GuideGo.Sound(lead.id), go(p))
        assertTrue("start.sound/melody" in melodyButtons(uiOf(p)))
    }

    /** A line played by hand on a track of any name is the melody; the same track with chords is not. */
    @Test
    fun uneLigneJoueeALaMainEstLaMelodie() {
        fun track(notes: List<Note>) = Project().addTrack("Piste 2")!!.let { it.withTrack(it.track(1).copy(notes = NoteClip(notes = notes))) }
        assertEquals(GuideGo.Sound(1), go(track(listOf(Note(0, 2, 72), Note(2, 2, 74), Note(4, 4, 76)))))
        assertFalse(go(track(listOf(0, 4, 8).flatMap { s -> listOf(60, 64, 67).map { Note(s, 4, it) } })) is GuideGo.Sound)
    }

    /** The same one-note tune in every scene is a tune still, not chords. */
    @Test
    fun laMemeLigneDansDeuxScenesResteLaMelodie() {
        val one = Project().addTrack("Piste 2")!!.let { it.withTrack(it.track(1).copy(notes = NoteClip(notes = listOf(Note(0, 8, 72))))) }
        val two = one.copySceneTo(1)
        assertEquals("two scenes play it", 2, two.allScenes.count { it.trackNotes[1]?.notes?.isNotEmpty() == true })
        assertEquals(GuideGo.Sound(1), go(two))
    }

    private fun beatStatus(p: Project) = uiOf(p).cards.getValue("start.beat").status

    /** « Mon remix a déjà sa batterie : le Guide ne demande plus « Pose un rythme ». » */
    @Test
    fun leRemixADejaSaBatterie() {
        val remix = Project().copy(remix = Remix(setId = "a_song", name = "A song", songBpm = 120.0, seconds = 180.0))
        assertEquals(GuideStatus.DONE_ELSEWHERE, beatStatus(remix))
    }

    /** The song's drums dropped in the Live grid, or on an audio track, are its rhythm too; muted, they are not. */
    @Test
    fun laBatterieDuLiveOuDUnePisteAudioCompte() {
        val live = Project().copy(remix = Remix(cells = listOf(RemixCell(scene = 0, file = "a.wav", name = "Batterie", stem = 0))))
        assertEquals(GuideStatus.DONE_ELSEWHERE, beatStatus(live))
        val audio = Project().copy(audioTracks = listOf(AudioTrack(0, "Audio 1", clip = AudioClip("a.wav", "Batterie A song", seconds = 8.0))))
        assertEquals(GuideStatus.DONE_ELSEWHERE, beatStatus(audio))
        val named = Project().copy(audioTracks = listOf(AudioTrack(0, "Batterie", clip = AudioClip("a.wav", "a", seconds = 8.0))))
        assertEquals("a track named just « Batterie »", GuideStatus.DONE_ELSEWHERE, beatStatus(named))
        fun Project.muted(strip: Int) = copy(mixer = mixer.copy(channels = mixer.channels.mapIndexed { i, c -> if (i == strip) c.copy(mute = true) else c }))
        assertEquals("the audio track is muted", GuideStatus.TODO, beatStatus(audio.muted(AudioTrack.mixerChannel(0))))
        assertEquals("the remix's strip is muted", GuideStatus.TODO, beatStatus(live.muted(LiveSlots.REMIX_CHANNEL)))
    }

    /** No drums heard (the remix's are muted, or another part plays alone), or no remix: the rhythm is still to lay. */
    @Test
    fun sansBatterieEntendueLeGuideLaDemande() {
        assertEquals(GuideStatus.TODO, beatStatus(Project()))
        val remix = Remix(setId = "a_song", name = "A song", songBpm = 120.0, seconds = 180.0)
        val muted = remix.copy(stems = List(Remix.STEMS) { StemMix(mute = it == 0) })
        val voiceAlone = remix.copy(stems = List(Remix.STEMS) { StemMix(solo = it == 3) })
        assertEquals(GuideStatus.TODO, beatStatus(Project().copy(remix = muted)))
        assertEquals(GuideStatus.TODO, beatStatus(Project().copy(remix = voiceAlone)))
    }
}
