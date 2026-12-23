package com.pocketstudio.model

import com.pocketstudio.model.guide.GuideSignatures
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** C18T-AILLEURS: findings noted in passing, played on the model. A red test states what the user should see; each has its witness `control…`. */
class C18tAilleursModelTest {
    private val dir = Files.createTempDirectory("c18t-ailleurs").toFile()

    @After fun clean() { dir.deleteRecursively() }

    // D3: « Copie d'avant la dernière séance » asked twice.
    private fun namesAfterCopies(n: Int): List<String> {
        val catalog = ProjectCatalog(File(dir, "projects"), File(dir, "trash"))
        val a = catalog.create(Project(name = "Nuit"))
        catalog.store.keepOpening(a)
        repeat(n) { catalog.restoreOpening(a, ProjectCatalog.beforeSessionName("Nuit")) }
        return catalog.list().map { it.name }
    }

    @Test fun twoCopiesFromBeforeTheSessionHaveTwoNames() = namesAfterCopies(2).let { assertEquals("$it", 3, it.toSet().size) }

    @Test fun controlOneCopyFromBeforeTheSessionHasItsOwnName() = namesAfterCopies(1).let { assertEquals("$it", 2, it.toSet().size) }

    // L19: the chords of a part not shown, the 303's root moved.
    private fun acidAfterChords(root: Int, shown: Int): List<AcidStep> {
        val line = AcidPattern(length = 16, steps = List(AcidPattern.MAX_STEPS) { i -> AcidStep(note = listOf(0, 2, 3, 5, 7, 8, 10, 12)[i % 8], gate = i < 16) })
        val a = Scene("A", drums = DrumPattern().toggle(0, 0), acid = line)
        val b = Scene("B", drums = DrumPattern().toggle(1, 4), acid = line, chords = listOf(0))
        val p = Project(scenes = listOf(a, b), scene = 0, drums = a.drums, acid = line).sanitized()
        val moved = p.copy(acid = p.acid.copy(root = root)).sanitized().let { if (shown == 0) it else it.switchScene(shown) }
        return ChordTrack.withChordsOf(moved, mapOf(1 to listOf(3)), setOf(ChordTrack.ACID)).sceneView(1).acid.steps.take(16)
    }

    @Test fun theAcidOfAPartNotShownFollowsTheChordsFromItsRealRoot() = assertEquals(acidAfterChords(45, shown = 1), acidAfterChords(45, shown = 0))

    @Test fun controlWithTheRootOfTheStartBothAreTheSame() = Project().acid.root.let { assertEquals(acidAfterChords(it, shown = 1), acidAfterChords(it, shown = 0)) }

    // Y13: « Ce qui joue » and the points past the loop's end.
    private val rise = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0)).withStepLine(0, 0f, 31, 1f)

    private fun acting(steps: Int, lane: AutomationLane) = Project(drums = DrumPattern(steps = steps).toggle(0, 0), automation = listOf(lane))
    private fun last(p: Project) = p.whatActs(0).filterIsInstance<Acting.Moves>().single().shape.last

    @Test fun aRiseCutByAShorterLoopEndsWhereItIsHeard() = assertEquals(0.48f, last(acting(16, rise)), 0.03f)

    @Test fun controlTheWholeRiseIsHeardOverTwoBars() = assertEquals(1f, last(acting(32, rise)), 0.03f)

    @Test fun aCurveWhosePointsAreAllPastTheLoopIsNotMoving() {
        val lane = AutomationLane(AutoTarget(AutoTarget.VOLUME, 0), mode = AutomationLane.PER_SCENE, sceneValues = mapOf(0 to List(128) { if (it in 16..31) (it - 16) / 15f else null }))
        assertNull(lane.shapeIn(acting(16, lane), 0))
    }

    // Y14: the Guide's measures, out of date for nothing, or kept though the notes changed.
    private fun guided(stepsB: Int = 16): Project {
        val a = DrumPattern().toggle(0, 0)
        return Project(name = "Guide", scenes = listOf(Scene("A", a), Scene("B", a.copy(steps = stepsB))), scene = 0, drums = a).sanitized()
    }

    private fun sameAfterShowingB(p: Project) = assertEquals(GuideSignatures.sound(p), GuideSignatures.sound(p.switchScene(1)))

    @Test fun showingALongerPartKeepsTheMeasures() = sameAfterShowingB(guided(stepsB = 32))

    @Test fun controlShowingAPartOfTheSameLengthKeepsTheMeasures() = sameAfterShowingB(guided())

    @Test fun loopingThePartKeepsTheMeasures() = guided().let { assertEquals(GuideSignatures.sound(it), GuideSignatures.sound(it.copy(loopPart = !it.loopPart))) }

    private fun onePart() = Project(name = "G", drums = DrumPattern().toggle(0, 0), song = listOf(SongPart(0, 2))).sanitized()
    private fun heardAgain(p: Project) = assertNotEquals(GuideSignatures.sound(p), GuideSignatures.sound(p.copy(drums = p.drums.toggle(2, 4).toggle(2, 12)).sanitized()))

    @Test fun anotherBeatInASongOfOnePartIsListenedToAgain() = heardAgain(onePart())

    @Test fun controlAnotherBeatInASongOfTwoPartsIsListenedToAgain() = heardAgain(onePart().let { it.copy(scenes = listOf(Scene("A", it.drums), Scene("B", it.drums)), scene = 0) }.sanitized())

    // Y15: the short name of a piece kept in « Ma bibliothèque ».
    private val store by lazy { MySoundStore(File(dir, MySoundStore.DIR)) }

    private fun keep(song: String, start: Long): String {
        val f = store.newFile().apply { writeBytes(ByteArray(64)) }
        return store.add(MySound(f.nameWithoutExtension, "Voix · $song", "vocal", f.name, 2.0, origin = song, setId = "set1", start = start, end = start + 48_000)).shortName
    }

    @Test fun controlTheFirstPieceIsShownWithoutItsSong() = assertEquals("Voix", keep("Chanson", 0))

    @Test fun theSecondPieceIsShownWithoutItsSongToo() { keep("Chanson", 0); assertEquals("Voix 2", keep("Chanson", 96_000)) }

    @Test fun aPieceOfASongWithALongNameIsShownWithoutIt() = assertEquals("Voix", keep("Une chanson dont le titre est vraiment tres long", 0))

    // 11a: a whole song imported while the beat is in brick B only.
    private fun partScene(beatIn: Int): Int? {
        val scenes = List(2) { i -> Scene(if (i == 0) "A" else "B", drums = if (i == beatIn) DrumPattern().toggle(0, 0) else DrumPattern()) }
        val p = Project(tempoBpm = 120.0, scenes = scenes, scene = beatIn, drums = scenes[beatIn].drums, remix = Remix("set", "Chanson", songBpm = 120.0, seconds = 64.0)).sanitized()
        return p.withRemixPlaced().song.single().scene
    }

    @Test fun aSongImportedOverABeatInBrickBPlaysThatBeat() = assertEquals(1, partScene(beatIn = 1))

    @Test fun controlASongImportedOverABeatInBrickAPlaysThatBeat() = assertEquals(0, partScene(beatIn = 0))

    // 11b: a brick duplicated with the voice recorded in it.
    private fun duplicated(): Project {
        val drums = DrumPattern().toggle(0, 0)
        val voice = AudioTrack(0, "Voix", clip = AudioClip("v.wav", "Prise 1", seconds = 2.0, scene = 0))
        return Project(scenes = listOf(Scene("A", drums)), scene = 0, drums = drums, audioTracks = listOf(voice)).sanitized().copySceneTo(1)
    }

    @Test fun aBrickDuplicatedKeepsTheVoiceRecordedInIt() = assertTrue(duplicated().audioTracks.any { it.clip?.belongsTo(1) == true })

    @Test fun controlABrickDuplicatedKeepsItsBeat() = duplicated().let { p ->
        assertTrue(p.scenes[1].drums.lanes[0].hits.containsKey(0))
        assertTrue("the voice stays in the brick copied", p.audioTracks.single().clip!!.belongsTo(0))
    }

    // 15d: « Ping-pong », the first hit forgotten, the three others on their beat.
    private fun missed(skipped: Int): List<Int> {
        val c = PadChallenge.make(2, listOf(8, 9, 10), 120.0)!!
        val taps = c.hits.withIndex().filter { it.index != skipped }.map { (_, h) -> PadChallenge.Tap(h.pad, Math.round(h.beat * c.beatMs)) }
        return PadChallenge.score(c, taps).matched.withIndex().filter { !it.value }.map { it.index }
    }

    @Test fun theFirstHitForgottenIsTheOnlyOneToReview() = assertEquals(listOf(0), missed(0))

    @Test fun controlTheThirdHitForgottenIsTheOnlyOneToReview() = assertEquals(listOf(2), missed(2))

    // 60a: a track called « Basson » is not a bass.
    @Test fun aBassoonIsNotTreatedAsABass() = assertNotEquals(SoundKind.BASS, SoundKind.ofName("Basson"))

    @Test fun controlABassIsABass() = assertEquals(SoundKind.BASS, SoundKind.ofName("Basse"))

    // R22: a voice of forty bars turned into notes keeps its first sixteen only.
    private fun turned(notes: Int) = Transcription.toClip(List(notes) { HeardNote(it * 2.0, it * 2.0 + 1.0, 60, 0.8f) }, 120.0).notes.size

    @Test fun aLongVoiceTurnedIntoNotesKeepsThemAll() = assertEquals(40, turned(40))

    @Test fun controlAShortVoiceTurnedIntoNotesKeepsThemAll() = assertEquals(8, turned(8))

    // --- 03b: green on the base, set aside ---

    private fun remixLoop(beats: Int) = Project(beatsPerBar = beats, remix = Remix("song", "Song", songBpm = 120.0, cells = listOf(RemixCell(0, "c.wav", "Voix", 1, 120.0))))
        .let { it.remix.cell(0)!!.loopSteps(it.stepsPerBar) }

    @Test
    fun aPassageOfOneBarLoopsOverThreeBeatsInAWaltz() = assertEquals(12, remixLoop(3))

    @Test
    fun controlAPassageOfOneBarLoopsOverFourBeats() = assertEquals(16, remixLoop(4))
}
