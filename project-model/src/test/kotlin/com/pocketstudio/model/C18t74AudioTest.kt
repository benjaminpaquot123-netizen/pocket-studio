package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** C18T-74: the audio tracks: a loop that follows the tempo, a take over a loop, a part that carries on, a take sung on a variation. */
class C18t74AudioTest {
    /** A loop stretched to the song's tempo: never said off the beat, its length counted as it plays. */
    @Test
    fun aLoopThatFollowsTheTempoIsNotSaidOffTheBeat() {
        val clip = AudioClip("b.wav", "b", seconds = 4.248, loopSteps = 32, bpm = 113.0, fit = true)
        assertFalse("said off the beat", clip.tempoDiffers(150.0))
    }

    /** In 5/4, a long sound comes back on a bar line. */
    @Test
    fun aLongSoundInFiveFourLoopsOnTheBar() {
        val clip = AudioClip("b.wav", "b", seconds = 200.0, loopSteps = AudioClip.barsFor(200.0, 120.0, 5) * 20, bpm = 120.0).sanitized()
        assertEquals("steps past the last bar line", 0, clip.loopSteps % 20)
    }

    /** The loop counts for the bars it plays: two bars, whatever the song's tempo. */
    @Test
    fun aLoopThatFollowsTheTempoCountsItsBars() {
        val clip = AudioClip("b.wav", "b", seconds = 4.0, loopSteps = 0, once = true, bpm = 120.0, fit = true)
        for (tempo in listOf(90.0, 120.0, 150.0)) assertEquals("at $tempo", 32, clip.steps(tempo))
        assertEquals("one that keeps its speed", 40, clip.copy(fit = false).steps(150.0))
        assertTrue(clip.copy(fit = false).tempoDiffers(150.0))
    }

    /** Past what a loop can be stretched by, it keeps its speed: still said off the beat. */
    @Test
    fun control_aLoopTooFarFromTheTempoIsStillSaidOffTheBeat() {
        val clip = AudioClip("b.wav", "b", seconds = 4.0, loopSteps = 32, bpm = 60.0, fit = true)
        assertTrue(clip.tempoDiffers(150.0))
    }

    /** In 4/4 nothing changes, and a loop never passes the longest one. */
    @Test
    fun control_aLongSoundInFourFour() = assertEquals(AudioClip.MAX_LOOP / 16, AudioClip.barsFor(100_000.0, 120.0, 4))

    private fun retaken(fit: Boolean): AudioClip {
        val loop = AudioClip("boucle.wav", "Boucle", seconds = 4.8, loopSteps = 32, bpm = 100.0, fit = fit, scene = 0)
        val p = Project(audioTracks = listOf(AudioTrack(0, "Voix", clip = loop)))
        val q = p.withTake(PendingTake(0, "prise.wav", "Prise", seconds = 4.0, bpm = 120.0, replaces = "boucle.wav", scene = 0))
        return q.audioTracks.first { it.id == 0 }.clip!!.also { assertEquals("prise.wav", it.file) }
    }

    @Test
    fun aVoiceRecordedOverALoopKeepsItsSpeed() {
        assertFalse("a take is not stretched when the tempo changes", retaken(fit = true).follows)
    }

    @Test
    fun control_aVoiceRecordedOverAnotherSoundKeepsItsSpeed() {
        assertFalse(retaken(fit = false).follows)
    }

    private val voice = SongPart.audio(0)

    /** One bar of drums at 120, its part eight times. */
    private fun song(repeats: Int = 8) = Project(tempoBpm = 120.0, song = listOf(SongPart(0, repeats = repeats))).sanitized()

    /** A take of the scene, « une fois par partie », on audio track 0. */
    private fun Project.withVoice(seconds: Double): Project {
        val p = if (audioTracks.isEmpty()) addAudioTrack()!! else this
        return p.copy(audioTracks = p.audioTracks.map { it.copy(clip = AudioClip("v.wav", "Prise", seconds = seconds, scene = 0, once = true)) })
    }

    @Test
    fun theVoiceIsNotDrawnAgainWhereItCarriesOn() {
        val p = song().withVoice(2.0).fillAtEnd(0)
        val spans = p.audioSpans(0)
        assertEquals("control: drawn in its part", 1, spans[0].size)
        assertEquals("the take ended long before the fill", 7, p.song[1].fromBars(voice))
        assertEquals("drawn over the fill", emptyList<ClosedFloatingPointRange<Float>>(), spans[1])
    }

    /** A take that lasts into the part that carries on: what is left of it is shown there, from its start. */
    @Test
    fun aVoiceStillSingingIsDrawnToItsEnd() {
        val p = song().withVoice(15.0).fillAtEnd(0)
        assertEquals(7, p.song[1].fromBars(voice))
        val span = p.audioSpans(0)[1].single()
        assertEquals(0f, span.start, 0.001f)
        assertEquals("half a bar is left", 0.5f, span.endInclusive, 0.01f)
    }

    /** A loop carries on where it was: heard all along the part. */
    @Test
    fun control_aLoopThatCarriesOnIsDrawnAllAlong() {
        val base = song().withVoice(2.0)
        val p = base.copy(audioTracks = base.audioTracks.map { t -> t.copy(clip = t.clip!!.copy(once = false, loopSteps = 16)) }).fillAtEnd(0)
        val spans = p.audioSpans(0)[1]
        assertEquals(0f, spans.first().start, 0.001f)
        assertEquals(1f, spans.last().endInclusive, 0.001f)
    }

    /** Two scenes, the part plays the variation while the audio track is set on the first one. */
    private fun varied(takeOn: Int): Project {
        val p = Project().syncScenes()
        val two = p.copy(scenes = listOf(p.allScenes[0], p.allScenes[0].copy(label = "Variation")), song = listOf(SongPart(0), SongPart(1, play = mapOf(voice to 0))))
        return two.addAudioTrack()!!.let { q -> q.copy(audioTracks = q.audioTracks.map { it.copy(clip = AudioClip("v.wav", "Prise", seconds = 2.0, loopSteps = 16, scene = takeOn)) }) }.sanitized()
    }

    private fun Project.sungOn(scene: Int, file: String = "w.wav") =
        withTake(PendingTake(0, file, "Prise", seconds = 2.0, bpm = 120.0, replaces = audioTracks[0].clip?.file, scene = scene))

    @Test
    fun aTakeMadeOnAVariationIsHeardInItsPart() {
        val p = varied(takeOn = 0).sungOn(1)
        assertTrue("heard where it was sung", p.audioPlays(0, p.song[1]))
        assertFalse("not in the other part", p.audioPlays(0, p.song[0]))
        assertEquals("the menu says the scene that is heard", 1, p.song[1].sceneFor(voice))
    }

    /** « Prise précédente » : the voice before is heard again in the variation, and the new one once chosen again. */
    @Test
    fun goingBackToTheTakeBeforeGivesTheVariationItsVoiceBack() {
        val sung = varied(takeOn = 0).sungOn(1)
        val back = sung.restorePreviousTake(0)
        assertTrue(back.audioPlays(0, back.song[0]) && back.audioPlays(0, back.song[1]))
        val again = back.restorePreviousTake(0)
        assertTrue(again.audioPlays(0, again.song[1]) && !again.audioPlays(0, again.song[0]))
        val twice = sung.sungOn(1, "x.wav")
        val first = twice.chooseTake(0, twice.audioTracks[0].otherTakes.indexOfFirst { it.scene == 0 })
        assertTrue(first.audioPlays(0, first.song[0]) && first.audioPlays(0, first.song[1]))
    }

    /** The variation carried on the voice from its second bar: the take sung on it starts at its own first bar. */
    @Test
    fun aTakeOnAVariationThatCarriedOnIsHeardFromItsStart() {
        val base = varied(takeOn = 0)
        val p = base.copy(song = listOf(base.song[0], base.song[1].copy(from = mapOf(voice to 1))))
        val sung = p.sungOn(1)
        assertEquals(0, sung.song[1].fromBars(voice))
        assertTrue("heard at its first beat", sung.audioSpans(0)[1].first().start < 0.001f)
        assertEquals("the voice before carries on as it did", 1, sung.restorePreviousTake(0).song[1].fromBars(voice))
        assertEquals(0, sung.restorePreviousTake(0).restorePreviousTake(0).song[1].fromBars(voice))
    }

    /** The scenes moved since: « Prise précédente » still finds the variation, and what it played. */
    @Test
    fun goingBackStillWorksOnceTheScenesHaveMoved() {
        for (moved in listOf(varied(takeOn = 0).sungOn(1).moveScene(0, 1), varied(takeOn = 0).sungOn(1).moveScene(1, 4))) {
            val back = moved.restorePreviousTake(0)
            assertTrue(back.audioPlays(0, back.song[0]) && back.audioPlays(0, back.song[1]))
            val again = back.restorePreviousTake(0)
            assertTrue(again.audioPlays(0, again.song[1]) && !again.audioPlays(0, again.song[0]))
        }
    }

    /** Several parts of the variation: each one gets back what it played, a silenced one its silence. */
    @Test
    fun goingBackGivesEachPartWhatItPlayed() {
        val base = varied(takeOn = 0).let { it.copy(scenes = it.allScenes + it.allScenes[0].copy(label = "Autre")) }
        val p = base.copy(song = listOf(SongPart(0), SongPart(1, play = mapOf(voice to 2)), SongPart(1, play = mapOf(voice to 0), from = mapOf(voice to 1)), SongPart(1, play = mapOf(voice to 0))))
        val back = p.sungOn(1).restorePreviousTake(0)
        assertEquals(p.song.map { p.audioPlays(0, it) }, back.song.map { back.audioPlays(0, it) })
        assertEquals(p.song.map { it.fromBars(voice) }, back.song.map { it.fromBars(voice) })
        val again = back.restorePreviousTake(0)
        assertEquals(listOf(false, true, true, true), again.song.map { again.audioPlays(0, it) })
    }

    /** Bars sung over a stretched loop, the track's sound changed meanwhile: they are kept in « Prises », whatever comes first. */
    @Test
    fun aPassageSungOverAStretchedLoopIsNeverLost() {
        val loop = AudioClip("loop.wav", "Boucle", seconds = 8.0, loopSteps = 64, bpm = 120.0, fit = true)
        val take = PendingTake(0, "w.wav", "Prise 2", seconds = 2.0, bpm = 150.0, replaces = "loop.wav", punch = PunchIn(loop, 0, 16))
        for (now in listOf(loop, loop.copy(file = "normal.wav"), AudioClip("other.wav", "Autre", seconds = 2.0))) {
            val p = Project(tempoBpm = 150.0, audioTracks = listOf(AudioTrack(0, "Voix", clip = now)))
            assertEquals(null, p.passageBase(take))
            val q = p.withTake(take).audioTracks[0]
            assertEquals("the sound of the track stays", now, q.clip)
            assertTrue("the bars are in the takes: ${now.file}", q.otherTakes.any { it.file == "w.wav" })
        }
    }

    /** Read again from its file, a take still knows what the variation played before it. */
    @Test
    fun goingBackStillWorksOnceTheProjectIsReopened() {
        val p = ProjectJson.decode(ProjectJson.encode(varied(takeOn = 0).sungOn(1))).restorePreviousTake(0)
        assertTrue(p.audioPlays(0, p.song[1]))
    }

    /** A part set on another scene to silence a voice stays silent, in the projects already saved too. */
    @Test
    fun control_aVoiceSilencedByItsPartStaysSilent() {
        val p = varied(takeOn = 1)
        assertFalse(p.audioPlays(0, p.song[1]))
    }

    /** Sung again where another part already plays the scene: the silenced part keeps its choice. */
    @Test
    fun control_aRetakeLeavesTheOtherPartsAsTheyAreSet() {
        val base = varied(takeOn = 1)
        val p = base.copy(song = base.song + SongPart(1)).sungOn(1)
        assertFalse(p.audioPlays(0, p.song[1]))
        assertTrue(p.audioPlays(0, p.song[2]))
    }

    @Test
    fun control_aTakeOfTheSceneItsPartPlaysIsHeard() {
        val p = varied(takeOn = 0)
        assertTrue(p.audioPlays(0, p.song[0]) && p.audioPlays(0, p.song[1]))
    }

    /** V1-231: the bars sung again are a take of their own, with its own name. */
    @Test
    fun aPassageSungAgainHasItsOwnName() {
        val sung = AudioClip("a.wav", "Prise 1", seconds = 4.0, loopSteps = 32, bpm = 120.0, take = 1)
        val p = Project(audioTracks = listOf(AudioTrack(0, "Voix", clip = sung)))
        val take = PendingTake(0, "b.wav", "Prise 2", seconds = 4.0, bpm = 120.0)
        val q = p.withPassage(take, sung, "c.wav", 4.0, 0.0)
        assertEquals("Prise 2", q.audioTracks[0].clip!!.name)
        assertEquals(2, q.audioTracks[0].clip!!.take)
        assertEquals("Prise 1", q.audioTracks[0].previous!!.name)
    }

    private fun String.hasHalfLetter() = indices.any { i ->
        (this[i].isHighSurrogate() && getOrNull(i + 1)?.isLowSurrogate() != true) || (this[i].isLowSurrogate() && getOrNull(i - 1)?.isHighSurrogate() != true)
    }

    /** C18-rythme-13: every name kept by the project is cut on a whole letter. */
    @Test
    fun noNameIsCutInTheMiddleOfAnEmoji() {
        fun long(max: Int) = "a".repeat(max - 1) + "\uD83D\uDD25 fin"
        val names = buildMap {
            for (m in listOf(24, 40, 60)) {
                put("audio track $m", AudioTrack(0, long(m)).sanitized().name)
                put("clip $m", AudioClip("a.wav", long(m), seconds = 1.0).sanitized().name)
                put("track $m", InstrumentTrack(1, long(m)).sanitized().name)
                put("sampled $m", SampledPatch(file = "a.wav", name = long(m)).sanitized().name)
                put("pad $m", PadSample("a.wav", long(m)).sanitized().name)
                put("layer $m", PadLayer.cleaned(listOf(PadLayer("a.wav", long(m), from = 64))).single().name)
                put("synth $m", Project(synthTrackName = long(m)).sanitized().synthTrackName)
                val f = Freeze.frozen(Project(song = listOf(SongPart(0))), 0, "g.wav", 2.0, long(m))!!.audioTracks.single()
                put("frozen $m", f.name)
                put("frozen clip $m", f.clip!!.name)
            }
        }
        assertEquals(emptyMap<String, String>(), names.filterValues { it.hasHalfLetter() })
    }

    /** A pad's name holds sixty letters, a kit's name among them. */
    @Test
    fun aPadsNameHoldsSixtyLetters() = assertEquals(60, PadSample("a.wav", "a".repeat(80)).sanitized().name.length)

    /** The wave drawn where a part carries on starts where the sound is: seven bars into the take. */
    @Test
    fun theWaveCarriesOnWithTheSound() {
        val once = AudioClip("v.wav", "v", seconds = 15.0, once = true, bpm = 120.0)
        assertEquals(0, once.playedBefore(0))
        assertEquals(7 * 16, once.playedBefore(7 * 16))
        assertEquals("a take started later", 7 * 16 - 8, once.copy(start = 8).playedBefore(7 * 16))
        val loop = AudioClip("b.wav", "b", seconds = 4.0, loopSteps = 32, bpm = 120.0)
        assertEquals(16, loop.playedBefore(7 * 16))
        assertEquals(0, loop.playedBefore(8 * 16))
    }

    /** Bars sung over a loop stretched to the tempo: two speeds never go into one file, the loop stays and the bars wait in « Prises ». */
    @Test
    fun barsSungOverAStretchedLoopStayApart() {
        fun after(fit: Boolean, bpm: Double): Pair<Project, PendingTake> {
            val loop = AudioClip("boucle.wav", "Boucle", seconds = 4.8, loopSteps = 32, bpm = bpm, fit = fit, scene = 0)
            val p = Project(audioTracks = listOf(AudioTrack(0, "Voix", clip = loop)))
            return p to PendingTake(0, "prise.wav", "Prise", seconds = 2.0, bpm = 120.0, replaces = "boucle.wav", scene = 0, punch = PunchIn(loop, 0, 16))
        }
        val (p, take) = after(fit = true, bpm = 100.0)
        assertEquals(null, p.passageBase(take))
        val track = p.withTake(take).audioTracks.first { it.id == 0 }
        assertEquals("boucle.wav", track.clip?.file)
        assertTrue("the bars sung are lost", track.otherTakes.any { it.file == "prise.wav" })
        val (q, same) = after(fit = true, bpm = 120.0)
        assertEquals("at its own tempo nothing changes", "boucle.wav", q.passageBase(same)?.file)
    }
}
