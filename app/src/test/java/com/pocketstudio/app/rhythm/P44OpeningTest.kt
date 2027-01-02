package com.pocketstudio.app.rhythm

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.audio.FloatWav
import com.pocketstudio.app.audio.Pcm
import com.pocketstudio.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.io.RandomAccessFile
import kotlin.math.sin

/** Lot P-44: what the opening of a song gives back of a take, and what it says of it. */
@RunWith(RobolectricTestRunner::class)
class P44OpeningTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val store = ProjectStore(File(app.filesDir, "projects"), backup = File(app.filesDir, "p44-copies"))
    private val id = "p44-${System.nanoTime()}"
    private val folder get() = store.folder(id)
    private val samples get() = File(folder, "samples").apply { mkdirs() }

    /** A second of a sung note of its own ([pitch]), [gain] loud. */
    private fun voice(pitch: Double, gain: Float = 0.3f, frames: Int = 48_000) = Pcm(FloatArray(frames) { gain * sin(it * pitch).toFloat() }, 1, 48_000)

    private fun sound(file: String, pcm: Pcm = voice(0.05)) = FloatWav.write(File(samples, file), pcm)

    private fun open() = ProjectOpener(id, store, TakeJournalStore(app.filesDir)).open()

    private fun take(n: Int) = AudioClip("take$n.wav", "Prise $n", seconds = 1.0, take = n)

    /** A song whose voice track keeps [kept] takes, the newest playing, each with its sound. */
    private fun song(kept: Int): Project {
        val clips = (kept downTo 1).map(::take)
        clips.forEach { sound(it.file, voice(0.01 * it.take)) }
        return Project(name = "Voix", audioTracks = listOf(AudioTrack(0, "Voix", clip = clips.first(), previous = clips.getOrNull(1), older = clips.drop(2)))).sanitized()
    }

    private fun Project.takes() = audioTracks.flatMap { listOfNotNull(it.clip) + it.otherTakes }

    private fun waiting(file: String = "neuve.wav", replaces: String? = "take1.wav") = PendingTake(0, file, "neuve", 1.0, 120.0, replaces = replaces)

    // --- S-02-3: the take normalised after a save that failed

    private fun normalised(clip: Pcm): List<AudioClip> {
        val p = song(1)
        sound("neuve.wav", voice(0.07))
        sound("forte.wav", clip)
        store.save(id, p.copy(audioTracks = listOf(p.audioTracks[0].copy(clip = AudioClip("forte.wav", "neuve", seconds = 1.0, take = 2), previous = take(1)))))
        PendingTakes.write(folder, waiting())
        return open().project.takes()
    }

    @Test
    fun aTakeNormalisedAfterASaveThatFailedIsThereOnce() =
        assertEquals(listOf("forte.wav", "take1.wav"), normalised(voice(0.07, gain = 0.89f)).map { it.file })

    /** Control: another take of the same name and length is not taken for it. */
    @Test
    fun control_anotherTakeOfThatNameIsNotTheWaitingOne() =
        assertTrue("neuve.wav" in normalised(voice(0.071, gain = 0.89f)).map { it.file })

    // --- N-02-2: where the last take really is

    @Test
    fun theTakeOnItsTrackIsSaidThere() {
        store.save(id, song(1))
        sound("neuve.wav")
        PendingTakes.write(folder, waiting())
        val o = open()
        assertEquals("neuve.wav", o.project.audioTracks[0].clip!!.file)
        assertEquals("Ta dernière prise a été gardée : elle est sur sa piste audio.", o.notice)
    }

    @Test
    fun theTakeKeptInPrisesIsSaidThere() {
        store.save(id, song(2))
        sound("neuve.wav")
        // The track plays another clip than when it began.
        PendingTakes.write(folder, waiting(replaces = "take1.wav"))
        val o = open()
        assertEquals("take2.wav", o.project.audioTracks[0].clip!!.file)
        assertTrue("neuve.wav" in o.project.audioTracks[0].otherTakes.map { it.file })
        assertEquals("Ta dernière prise a été gardée : elle est dans « Prises » de sa piste audio.", o.notice)
    }

    // --- N-02-4: one joined sound only

    private fun joinedFiles(note: (PendingTake) -> PendingTake): Set<String> {
        sound("voix.wav", voice(0.02, frames = 192_000))
        sound("neuve.wav", voice(0.03, frames = 120_000))
        val clip = AudioClip("voix.wav", "Voix", seconds = 4.0, bpm = 120.0, loopSteps = 32)
        store.save(id, Project(name = "Voix", audioTracks = listOf(AudioTrack(0, "Voix", clip = clip))).sanitized())
        PendingTakes.write(folder, note(PendingTake(0, "neuve.wav", "neuve", 2.5, 120.0, replaces = "voix.wav", punch = PunchIn(clip, 0, 16))))
        val p = open().project
        val joined = p.audioTracks[0].clip!!.file
        assertTrue("not joined: $joined", joined != "voix.wav" && File(samples, joined).isFile)
        return samples.list()!!.toSet() - setOf("voix.wav", "neuve.wav", joined)
    }

    @Test
    fun aJoinedSoundLeftByAnOpeningCutShortIsNotLeftOver() {
        sound("recousu.wav")
        assertEquals("sounds no one uses", emptySet<String>(), joinedFiles { it.copy(spliced = "recousu.wav") })
    }

    @Test
    fun control_aPassageJoinedForTheFirstTimeLeavesNothing() = assertEquals(emptySet<String>(), joinedFiles { it })

    // --- S-02-4: the oldest take pushed out

    @Test
    fun theOldestTakePushedOutIsNamed() {
        store.save(id, song(8))
        sound("neuve.wav")
        PendingTakes.write(folder, waiting(replaces = "take8.wav"))
        val o = open()
        assertTrue("take1.wav" !in o.project.takes().map { it.file })
        assertTrue(o.notice, "Huit prises gardées : la plus ancienne (« Prise 1 ») est oubliée." in o.notice.orEmpty())
    }

    // --- The song back from its copy: S-76-2, N-n10-1, S-n4-3

    /** [p] back from its copy, its files damaged. */
    private fun back(p: Project): String {
        store.save(id, p)
        for (f in listOf(ProjectStore.MAIN, ProjectStore.BACKUP)) File(folder, f).writeText("{\"name\":")
        return open().notice.orEmpty()
    }

    private val came = "« Voix » était abîmé : il est revenu, repris de sa dernière sauvegarde."
    private val oneSound = "Un son manque : il n'est plus sur le téléphone. Choisis-le à nouveau."

    private fun Project.pad(file: String) = copy(drums = drums.copy(lanes = drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample(file, "Coup")) else l }))

    @Test
    fun aSoundAndAnOldTakeMissingAreBothSaid() {
        val p = song(2).pad("coup.wav")
        File(samples, "take1.wav").delete()
        assertEquals("$came $oneSound ${ProjectOpening.takesGoneNotice(1)}", back(p))
    }

    @Test
    fun onlyASoundMissing() = assertEquals("$came $oneSound", back(song(2).pad("coup.wav")))

    @Test
    fun twoSoundsMissing() {
        val p = song(2).pad("coup.wav")
        File(samples, "take2.wav").delete()
        assertEquals("$came 2 sons manquent : ils ne sont plus sur le téléphone. Choisis-les à nouveau.", back(p))
    }

    @Test
    fun control_nothingMissing() = assertEquals(came, back(song(2)))

    @Test
    fun aSoundOnlyAKeptVersionNamesIsSaidToo() {
        val p = song(1)
        val version = SongVersion(song = listOf(SongPart(0)), scenes = listOf(Scene("A", drums = DrumPattern().let { d -> d.copy(lanes = d.lanes.mapIndexed { i, l -> if (i == 0) l.copy(sample = PadSample("vieux.wav", "Vieux")) else l }) })))
        val q = p.copy(songVersions = listOf(version))
        assertTrue("control", "vieux.wav" in q.sanitized().versionSampleFiles && "vieux.wav" !in q.sanitized().sampleFiles)
        assertEquals("$came $oneSound", back(q))
    }

    // --- The live pads of a take cut short: S-81-6, S-n10-5, S-20-2

    private fun journal() {
        val pads = PadTakeRecord(0, 0, 16, 120.0, listOf(PadSpanRecord(0, 0.0, 8.0), PadSpanRecord(1, 0.0, 8.0)), mapOf(0 to LiveClip("a.wav", "A"), 1 to LiveClip("b.wav", "B")))
        val j = TakeJournalStore(app.filesDir)
        j.write(TakeJournal(id, takeId = "t1", start = 0, row = 0, playing = List(LiveSlots.COUNT) { 0 }, starts = List(LiveSlots.COUNT) { 0 }, end = 32, pads = pads)).get() // on the disk before the song opens
    }

    private val where = "Les pads live de ta prise sont sur la piste audio « Pads live »."

    @Test
    fun theTrackOfTheLivePadsIsSaidBesideTheOtherWords() {
        store.save(id, song(1))
        listOf("neuve.wav", "a.wav", "b.wav").forEach { sound(it) }
        PendingTakes.write(folder, waiting())
        journal()
        val said = open().notice.orEmpty()
        assertTrue("the take: $said", "Ta dernière prise a été gardée" in said && "Ta prise Live a été gardée" in said)
        assertTrue("where the pads are: $said", where in said)
    }

    @Test
    fun aPadThatCannotBeReadIsSaid() {
        store.save(id, song(1))
        sound("a.wav")
        File(samples, "b.wav").writeText("not a sound")
        journal()
        val said = open().notice.orEmpty()
        assertTrue(said, "Il manque un pad dans ta prise : son fichier est illisible." in said)
    }

    @Test
    fun aPadTooBigForTheMemoryIsNotSaidUnreadable() {
        store.save(id, song(1))
        sound("a.wav")
        sound("b.wav")
        // A sound of 2 GB (a hole on the disk): more than the memory there is.
        val data = (Int.MAX_VALUE - 1_000) / 4 * 4
        RandomAccessFile(File(samples, "b.wav"), "rw").use { f ->
            val head = ByteArray(200).also { f.read(it) }
            val at = String(head, Charsets.ISO_8859_1).indexOf("data")
            f.seek(at + 4L)
            f.write(byteArrayOf(data.toByte(), (data shr 8).toByte(), (data shr 16).toByte(), (data shr 24).toByte()))
            f.setLength(at + 8L + data)
        }
        journal()
        val said = open().notice.orEmpty()
        assertTrue("said unreadable: $said", "illisible" !in said)
        assertTrue(said, "Il manque un pad dans ta prise : pas assez de mémoire pour le charger." in said)
    }
}
