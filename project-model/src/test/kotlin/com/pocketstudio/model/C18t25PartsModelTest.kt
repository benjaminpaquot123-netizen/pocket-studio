package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-25: what the part sheet writes in the song (from the round 18 search, plus V1-058). */
class C18t25PartsModelTest {
    private val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 4)

    /** Parts of [bars] bars each, a scene each. */
    private fun song(vararg bars: Int): Project = Project(
        drums = drums, scenes = bars.indices.map { Scene(Scene.NAMES[it], drums, label = "Partie ${it + 1}") },
        song = bars.mapIndexed { i, n -> SongPart(i, n) },
    ).sanitized()

    /** The whole mix's volume the song hears at bar [bar] (null: no curve), read as the engine is sent it. */
    private fun Project.mixAt(bar: Int, target: AutoTarget = AutoTarget.masterVolume()): Float {
        val lane = automation.firstOrNull { it.target == target } ?: return settingOf(target)
        return lane.songValueAtStep(bar * stepsPerBar, songBars * lane.pointsPerBar(beatsPerBar), stepsPerBar) ?: settingOf(target)
    }

    private fun styleSongs(): Map<String, Project> = StarterWizard.STYLES.associate { style ->
        val lines = style.lines.associate { it.role to null as PadSample? }
        val parts = StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }
        style.id to StarterWizard.build(style, lines, style.melody?.mood ?: StarterWizard.Mood.Dark, parts)
    }

    @Test
    fun aFadeOutFallsOnItsPartWhenTheVolumeCurveCountsBeats() {
        // What « Automatiser » on a song and « 1 point par temps » write: a point per beat.
        val lane = AutomationLane(AutoTarget.masterVolume(), mode = AutomationLane.SONG, songPerBeat = true).withSongPoint(0, 1f)
        val p = song(8, 8, 8, 8).let { it.copy(automation = listOf(lane)) }
        val q = p.fadeOut(3)
        assertNotEquals("the touch wrote something", p, q)
        assertTrue("the song's last bar is faded, it plays at ${q.mixAt(31)}", q.mixAt(31) < 0.2f)
        for (bar in 0 until 24) assertEquals("bar $bar, before the part, keeps its level", 1f, q.mixAt(bar), 0.01f)
    }

    @Test
    fun theEndingOfAStyleSongFadesOutAtTheEnd() {
        // Most styles already stop on their « Fin »: taken off first, so every style is measured.
        val songs = styleSongs().mapValues { (_, p) -> if (p.hasEnding()) p.copy(song = p.song.dropLast(1)) else p }
        val wrong = songs.mapNotNull { (id, p) ->
            val q = p.withEnding()
            if (q == p) return@mapNotNull "$id: no ending added"
            val end = q.mixAt(q.songBars - 1)
            val early = (0 until p.songBars).filter { q.mixAt(it) < p.mixAt(it) - 0.05f }
            if (end < 0.2f && early.isEmpty()) null else "$id: last bar at $end, bars lowered before the ending $early"
        }
        assertEquals("styles whose « Fin » does not fade at the end", emptyList<String>(), wrong)
    }

    @Test
    fun aBuildUpRisesBeforeItsPartWhenTheCurveCountsBeats() {
        // A Live take with « Montée » leaves this curve, a point per beat.
        val t = AutoTarget.live(AutoTarget.LIVE_BUILD_UP)
        val lane = AutomationLane(t, mode = AutomationLane.SONG, songPerBeat = true).withSongPoint(0, 0f)
        val p = song(8, 8, 8, 8).let { it.copy(automation = listOf(lane)) }
        val q = p.buildUpBefore(3, 4)
        assertTrue("the bar before the part is at the top, it is at ${q.mixAt(23, t)}", q.mixAt(23, t) > 0.5f)
    }

    @Test
    fun aFadeInOnAOneBarPartRises() {
        val p = song(4, 1, 4)
        val q = p.fadeIn(1)
        assertTrue("the part starts low, it starts at ${q.mixAt(4)}", q.mixAt(4) < 0.5f)
    }

    @Test
    fun aFadeOutOnAOneBarPartStartsAtItsLevel() {
        val p = song(4, 1, 4)
        val q = p.fadeOut(1)
        assertTrue("the part starts at its level, it starts at ${q.mixAt(4)}", q.mixAt(4) > 0.5f)
    }

    @Test
    fun aSecondTouchOnTheEndingAddsNoOther() {
        val once = song(4, 4).withEnding()
        val twice = once.withEnding()
        assertEquals("parts: " + twice.song.map { twice.sceneLabel(it.scene) }, once.song.size, twice.song.size)
    }

    @Test
    fun aSecondTouchOnTheFillAddsNoOther() {
        val twice = song(4, 4).fillAtEnd(0).fillAtEnd(0)
        assertEquals(1, twice.song.count { twice.isFillPart(it) })
    }

    @Test
    fun aVariationOfALongNameHasItsOwnName() {
        val p = Project(drums = drums, scenes = listOf(Scene("A", drums, label = "Refrain avec cuivres")), song = listOf(SongPart(0, 2), SongPart(0, 2))).sanitized()
        val q = p.variationOfPart(1)
        assertNotEquals(q.sceneLabel(q.song[0].scene), q.sceneLabel(q.song[1].scene))
    }

    /** V1-058: the pieces of one section are parts of their own on screen; only the one touched changes. */
    @Test
    fun theEnergyOfAPartLeavesTheOthersAlone() {
        val style = StarterWizard.style("retro_techno")!!
        val lines = style.lines.associate { it.role to null as PadSample? }
        val p = StarterWizard.build(style, lines, StarterWizard.Mood.Dark, StarterWizard.Part.entries.associateWith { StarterWizard.soundsFor(it, style).first() })
        val section = p.songSections().first { it.count() > 1 }
        for (i in section) for (level in 1..4) {
            val q = p.withPartEnergy(i, level)
            // A piece the level would silence keeps a sound (said by the sheet): it may read higher.
            if (!p.energyKeepsASound(i, level)) assertEquals("piece $i, energy $level", level, q.partEnergy(i))
            for (j in p.song.indices) if (j != i) {
                assertEquals("piece $j shows its energy, piece $i set to $level", p.partEnergy(j), q.partEnergy(j))
                assertEquals("piece $j plays as before, piece $i set to $level", p.song[j], q.song[j])
            }
            // Back to 3: the piece plays its own drums again (a fill stays a fill).
            assertEquals("piece $i back from $level", p.song[i].play, q.withPartEnergy(i, 3).song[i].play)
        }
    }

    /** V1-058: the same extra layer set on several pieces takes one brick, not one each. */
    @Test
    fun theExtraLayerIsSharedByThePiecesOfAScene() {
        val p = Project(drums = drums, scenes = listOf(Scene("A", drums, label = "Drop")), song = List(3) { SongPart(0, 2) }).sanitized()
        val q = p.withPartEnergy(0, 4).withPartEnergy(1, 4).withPartEnergy(2, 4)
        assertEquals(listOf(4, 4, 4), q.song.indices.map { q.partEnergy(it) })
        assertEquals(1, q.allScenes.count { it.label.endsWith(Scene.ENERGY_SUFFIX) })
    }

    /** V1-058, a filter curve that counts beats: the part is darkened, not the start of the song. */
    @Test
    fun aLowEnergyDarkensItsPartWhenTheCurveCountsBeats() {
        val t = AutoTarget.live(AutoTarget.LIVE_FILTER)
        val lane = AutomationLane(t, mode = AutomationLane.SONG, songPerBeat = true).withSongPoint(0, PartIntents.FILTER_OPEN)
        val q = song(8, 8, 8, 8).let { it.copy(automation = listOf(lane)) }.withPartEnergy(3, 1)
        assertEquals(PartIntents.ENERGY_1_FILTER, q.mixAt(26, t), 0.01f)
        assertEquals(PartIntents.FILTER_OPEN, q.mixAt(7, t), 0.01f)
    }
}
