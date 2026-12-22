package com.pocketstudio.app.rhythm

import android.app.Application
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.app.projects.CurrentProject
import com.pocketstudio.app.remix.SongInfo
import com.pocketstudio.app.remix.StemStore
import com.pocketstudio.engine.CommandSink
import com.pocketstudio.engine.ExportResult
import com.pocketstudio.engine.NativeEngine
import com.pocketstudio.app.library.KIT_OTHER_CATEGORY
import com.pocketstudio.app.library.SoundRef
import com.pocketstudio.app.library.libraryChoices
import com.pocketstudio.model.*
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import com.pocketstudio.model.i18n.tr
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.time.Duration
import java.util.concurrent.CountDownLatch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/** CHERCHE-18, zone « rythme »: names the app itself gives, shown in another language. Red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18RythmeLangueTest {
    private val app: Application = ApplicationProvider.getApplicationContext()

    /** A separated song of 20 s at 120 BPM: a kick each half second, a bass holding one note for its first [bassSeconds]. */
    private class Sink(val bassSeconds: Double = 2.0) : CommandSink {
        private var next = 100L
        val frames = 48_000L * 20
        override fun post(target: Long, type: Int, value: Float, a: Int, b: Int) = Unit
        override fun scheduleFrom(target: Long, frame: Long) = Unit
        override fun install(target: Long, kind: CommandSink.Install, index: Int, sample: Long) = Unit
        @Synchronized override fun sampleCreate(data: FloatArray, channels: Int, sampleRate: Int): Long = next++
        override fun sampleFrames(handle: Long): Long = 4800L
        override fun sampleRelease(handle: Long) = Unit
        @Synchronized override fun exportCreate(): Long = next++
        override fun exportRender(target: Long, path: String, frames: Long, tailFrames: Long, fadeOutFrames: Long, autoTail: Boolean, floatWav: Boolean, sampleRate: Int, bits: Int): ExportResult =
            ExportResult.Cancelled
        override fun exportRenderFloat(target: Long, frames: Long, tailFrames: Long): FloatArray = FloatArray(frames.toInt() * 2) { 0.1f }
        override fun exportDestroy(target: Long) = Unit
        @Synchronized override fun stemsLoad(paths: Array<String>): Long = next++
        override fun stemsFrames(handle: Long): Long = frames
        override fun stemsExtract(handle: Long, stem: Int, start: Long, count: Long): FloatArray {
            val n = maxOf(0L, minOf(count, frames - start)).toInt()
            return FloatArray(n * 2) { i ->
                val t = (start + i / 2) / 48_000.0
                when (stem) {
                    0 -> (t % 0.5).let { u -> (0.8 * sin(2 * PI * 55 * u) * exp(-14 * u)).toFloat() }
                    1 -> if (t < bassSeconds) (0.5 * sin(2 * PI * 55 * t)).toFloat() else 0f
                    else -> (0.3 * sin(2 * PI * 220 * t)).toFloat()
                }
            }
        }
        override fun stemsPeaks(handle: Long, stem: Int, buckets: Int): FloatArray = FloatArray(buckets) { 0.5f }
        override fun stemsStretched(handle: Long, ratio: Double): Long = 9_000L
        override fun stemsRelease(handle: Long): Boolean = true
        override fun stemPosition(): Long = -1L
    }

    @After
    fun tearDown() {
        I18n.lang = Lang.FR
        NativeEngine.sink = null
        CurrentProject.set(app, RhythmViewModel.PROJECT_ID)
    }

    private fun pass(ms: Long) = shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(ms))

    private fun waitUntil(what: () -> String, check: () -> Boolean) {
        val until = System.currentTimeMillis() + 40_000
        while (!check()) {
            assertTrue(what(), System.currentTimeMillis() < until)
            pass(20)
            Thread.sleep(5)
        }
    }

    private fun open(p: Project, sink: CommandSink = Sink()): RhythmViewModel {
        val id = "c18l-${System.nanoTime()}"
        ProjectStore(File(app.filesDir, "projects")).save(id, p.copy(name = id))
        CurrentProject.set(app, id)
        NativeEngine.sink = sink
        val vm = RhythmViewModel(app)
        waitUntil({ "the project never opened" }) { vm.project.value.name == id }
        return vm
    }

    private fun withSong(vm: RhythmViewModel) {
        val dir = StemStore.dirFor(app, "c18l-song")
        dir.mkdirs()
        listOf("drums", "bass", "other", "vocals").forEach { File(dir, "$it.wav").writeBytes(ByteArray(44)) }
        vm.useSong(StemStore.commit(dir, "Ma chanson", 20.0, SongInfo(bpm = 120.0, firstBeat = 0.0, root = 9, minor = true)))
        waitUntil({ "the stems never loaded" }) { vm.stemOverview.value != null }
    }

    /** Stem [stem] of a separated song, cut to a free pad of a new project. */
    private fun cut(stem: Int): Pair<RhythmViewModel, Int> {
        val vm = open(Project(tempoBpm = 120.0))
        withSong(vm)
        vm.stemToPad(stem, 1)
        val lane = vm.stemPadAsk.value!!.lane
        vm.confirmStemPad()
        waitUntil({ "never cut: ${vm.sampleTask.value}" }) { vm.project.value.drums.lanes[lane].sample != null }
        return vm to lane
    }

    /** The « Reste » stem cut to a pad, the app in English: its pad says « Rest 1 », as « Voix » says « Vocals 1 ». */
    @Test
    fun aCutOfTheRestIsTranslatedLikeTheOtherStems() {
        I18n.lang = Lang.EN
        val (vm, lane) = cut(2)
        assertEquals(tr("Reste") + " 1", padName(vm.project.value, lane))
    }

    @Test
    fun control_aCutOfTheVoiceIsTranslated() {
        I18n.lang = Lang.EN
        val (vm, lane) = cut(3)
        assertNotEquals("Voix", tr("Voix"))
        assertEquals(tr("Voix") + " 1", padName(vm.project.value, lane))
    }

    /** In French: a cut on a free pad never renames the kit. */
    @Test
    fun aCutOfTheRestDoesNotRenameTheKit() {
        val before = kitName(Project(tempoBpm = 120.0))
        assertEquals(before, kitName(cut(2).first.project.value))
    }

    @Test
    fun control_aCutOfTheVoiceDoesNotRenameTheKit() {
        val before = kitName(Project(tempoBpm = 120.0))
        assertEquals(before, kitName(cut(3).first.project.value))
    }

    /** « La batterie en kit », the app in English: the snare it cuts is named by [DefaultNames.stemPad] (RhythmViewModel.drumsToKit). */
    @Test
    fun aKitPadNamedAfterTheSongIsTranslated() {
        I18n.lang = Lang.EN
        assertEquals("${tr("Caisse")} · Ma chanson", DefaultNames.shownOnPad(DefaultNames.stemPad("Caisse", "Ma chanson")))
    }

    /** « La basse en notes », the app in English: its track says « Bass · … », as the same name does on a pad. */
    @Test
    fun theTrackOfTheBassInNotesIsTranslated() {
        I18n.lang = Lang.EN
        val vm = open(Project(tempoBpm = 120.0, scenes = listOf(Scene("A")), scene = 0, song = listOf(SongPart(0))).sanitized())
        withSong(vm)
        val before = vm.project.value.tracks.size
        vm.bassToNotes(false)
        waitUntil({ "no track: ${vm.sampleTask.value} ${vm.notice.value}" }) { vm.project.value.tracks.size > before }
        assertEquals("${tr("Basse")} · Ma chanson", DefaultNames.shown(vm.project.value.tracks.last().name))
    }

    @Test
    fun control_theSameNameOnAPadIsTranslated() {
        I18n.lang = Lang.EN
        assertEquals("${tr("Basse")} · Ma chanson", DefaultNames.shownOnPad("Basse · Ma chanson"))
    }

    private fun hit() = Pcm(FloatArray(4_800) { if (it < 2_400) 0.5f else 0f }, 1, 48_000)

    private fun place(vm: RhythmViewModel, lane: Int, name: String): String {
        vm.selectPad(lane)
        assertTrue(vm.placeOnPad(hit(), name, oneShot = true))
        waitUntil({ "never on pad ${lane + 1}" }) { vm.project.value.drums.lanes[lane].sample != null }
        return padName(vm.project.value, lane)
    }

    /** « Autres sons du kit », the open hi-hat put on [lane]: what its pad then says. */
    private fun openHat(lane: Int): String {
        I18n.lang = Lang.EN
        val option = libraryChoices("kick", emptyList(), null).first { it.id == KIT_OTHER_CATEGORY }.options.first { it.ref == SoundRef.Kit(6) }
        return place(open(Project(tempoBpm = 120.0)), lane, option.name.substringBefore(" · "))
    }

    /** Pad 7 already is the open hi-hat: pad 9 gets « (pad 9) » after the name, in the app's language. */
    @Test
    fun aKitSoundPutOnAnotherPadStaysTranslated() = assertEquals("${tr2("Charley ouvert")} (pad 9)", openHat(8))

    @Test
    fun control_aKitSoundPutOnItsOwnPadIsTranslated() = assertEquals(tr2("Charley ouvert"), openHat(6))

    private fun tr2(fr: String): String {
        I18n.lang = Lang.EN
        return tr(fr).also { assertNotEquals(fr, it) }
    }

    /** A party sound on two pads, the app in English. */
    @Test
    fun theSecondPadOfAPartySoundIsTranslatedToo() {
        I18n.lang = Lang.EN
        val vm = open(Project(tempoBpm = 120.0))
        assertEquals("the control: the first pad", tr("Klaxon de DJ"), place(vm, 8, "Klaxon de DJ"))
        assertEquals("${tr("Klaxon de DJ")} (pad 10)", place(vm, 9, "Klaxon de DJ"))
    }

    /** The bass track, frozen while the app speaks [frozenIn], read in [readIn]: its frozen twin's name. */
    private fun frozenName(frozenIn: Lang, readIn: Lang): String {
        val p = Project(tempoBpm = 120.0, scenes = listOf(Scene("A")), scene = 0, song = listOf(SongPart(0))).addTrack("Basse")!!.sanitized()
        val id = p.instrumentTracks.last().id
        val q = p.withTrack(p.track(id).copy(notes = NoteClip(16, listOf(Note(0, 4, 40)))))
        I18n.lang = frozenIn
        val vm = open(q)
        vm.freezeTrack(id)
        waitUntil({ "never frozen: ${vm.notice.value}" }) { vm.project.value.audioTracks.any { it.frozenFrom == id } }
        I18n.lang = readIn
        return DefaultNames.shown(vm.project.value.audioTracks.first { it.frozenFrom == id }.name)
    }

    @Test
    fun aTrackFrozenInFrenchReadsInEnglish() = assertEquals("❄ Bass", frozenName(Lang.FR, Lang.EN))

    @Test
    fun aTrackFrozenInEnglishReadsInFrench() = assertEquals("❄ Basse", frozenName(Lang.EN, Lang.FR))

    @Test
    fun control_aTrackFrozenAndReadInEnglish() = assertEquals("❄ Bass", frozenName(Lang.EN, Lang.EN))

    /** A track called « Melody » (typed in English), the app in German: it reads « Melodie », and is the melody track. */
    @Test
    fun aMelodyTrackNamedInAnotherLanguageIsStillTheMelody() {
        val (p, id) = Project(tempoBpm = 120.0).addTrack("Melody")!!.let { it to it.instrumentTracks.last().id }
        I18n.lang = Lang.EN
        assertEquals("the control: in English", id, open(p).melodyTrackId())
        I18n.lang = Lang.DE
        assertEquals("the screen says", tr("Mélodie"), DefaultNames.shown("Melody"))
        assertEquals(id, open(p).melodyTrackId())
    }

    /** « Ma mélodie » made next to a track « Melody » with a sound of its own, the app in [lang]: has it that sound? */
    private fun myMelodyTakesItsSound(lang: Lang): Boolean {
        val p = Project(tempoBpm = 120.0).addTrack("Melody")!!
        val id = p.instrumentTracks.last().id
        val sound = SynthPatch().with(0, 0.13f)
        I18n.lang = lang
        val vm = open(p.withTrack(p.track(id).copy(synth = sound)))
        vm.selectTrack(0)
        val mine = vm.simpleMelodyTrack()!!
        assertNotEquals(id, mine)
        return vm.project.value.track(mine).synth == sound
    }

    @Test
    fun myMelodyTakesTheSoundOfTheMelodyNamedInEnglish() = assertTrue("a French app gives another sound", myMelodyTakesItsSound(Lang.FR))

    @Test
    fun control_inEnglishMyMelodyTakesThatSound() = assertTrue(myMelodyTakesItsSound(Lang.EN))
}
