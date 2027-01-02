package com.pocketstudio.model.guide

import com.pocketstudio.model.NoteClip
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot REP-T17-PETITS, the Guide's own words and figures (tour 17). */
class RepT17PetitsGuideTest {
    private val song: Project by lazy {
        val style = StarterWizard.style("jump_up")!!
        GuideActions.withBaseline(StarterWizard.build(style, style.lines.associate { it.role to null as PadSample? }, style.melody.mood,
            StarterWizard.defaultParts(style).associateWith { StarterWizard.soundsFor(it, style).first() }))
    }

    private fun raw(p: Project) = GuideAnalyzer.analyze(p).percent

    /** The song before its lead has a note: the lead is what gets added. */
    private fun Project.withoutLead(): Project {
        val lead = guideTracks().first { it.role == GuideRoles.LEAD }.key.removePrefix("inst:").toInt()
        return copy(scenes = scenes.map { s -> s.copy(trackNotes = s.trackNotes - lead) }, tracks = tracks.map { if (it.id == lead) it.copy(notes = NoteClip()) else it })
    }

    /** T17-61: an added melody brings cards to decide: the percentage stays where it was (seen: 44 % then 43 %). */
    @Test
    fun thePercentageDoesNotDropWhenSomethingIsAdded() {
        // Some of the plan decided, as when one works with the Guide.
        var p = song.withoutLead()
        GuideAnalyzer.analyze(p).cards.filter { it.applicable && !it.settled }.dropLast(4).forEach { p = GuideActions.skip(p, it.card.id, 500L) }
        val added = song.copy(guide = p.guide)
        val progress = GuideProgress()
        val style = GuideLibrary.forProject(p).style
        val before = progress.shown(p, style, raw(p))
        assertEquals("the first figure is the plan's", raw(p), before)
        assertTrue("the plan alone would drop: ${raw(p)} then ${raw(added)}", raw(added) < raw(p))
        assertEquals("the figure held", before, progress.shown(added, style, raw(added)))
        // Deciding goes on from there, never back.
        val next = GuideAnalyzer.analyze(added).next!!.card.id
        val decided = GuideActions.skip(added, next, 600L)
        assertTrue(progress.shown(decided, style, raw(decided)) >= before)
        // The melody taken away again: the plan's own figure.
        val gone = p.copy(guide = decided.guide)
        assertEquals(raw(gone), progress.shown(gone, style, raw(gone)))
    }

    /** A choice undone, or something taken away, may bring it down: the figure stays honest. */
    @Test
    fun aChoiceUndoneBringsThePercentageDown() {
        val undone = song
        var p = undone
        val ids = GuideAnalyzer.analyze(p).cards.filter { it.applicable && !it.settled }.take(4).map { it.card.id }
        ids.forEach { p = GuideActions.skip(p, it, 500L) }
        val progress = GuideProgress()
        val style = GuideLibrary.forProject(p).style
        val high = progress.shown(p, style, raw(p))
        assertTrue(raw(undone) < high)
        assertEquals(raw(undone), progress.shown(undone, style, raw(undone)))
    }

    /** The song whose parts are only « Partie 1 » and « Partie 2 » (neither intro nor verse, as in the tester's). */
    private val twoParts: Project by lazy {
        val scenes = song.scenes.take(2).mapIndexed { i, s -> s.copy(name = "Partie ${i + 1}", label = "Partie ${i + 1}") }
        song.copy(scenes = scenes, scene = 0, song = song.song.map { it.copy(scene = it.scene % 2) })
    }

    /** Every choice of the plan that finds nothing to change: card, option, what the Guide answers. */
    private fun nothingToChange(p: Project): List<Triple<GuideCard, GuideProposal, GuideOutcome>> =
        GuideAnalyzer.analyze(p).cards.filter { it.applicable && !it.settled }.flatMap { c ->
            c.card.proposals.filter { it.action.edits && it.action.type != GuideAction.BALANCE }
                .map { o -> Triple(c.card, o, GuideActions.tryApply(p, c.card.id, o.id, 700L)) }
        }.filter { (_, _, out) -> out.problem != null }

    /** T17-62: a step with nothing to change says so and is passed over: one more touch never finds it still there. */
    @Test
    fun aStepWithNothingToChangeSaysSoAndIsPassed() {
        val found = nothingToChange(twoParts)
        assertTrue("a song of Partie 1 and 2 has such steps", found.isNotEmpty())
        val stuck = ArrayList<String>()
        for ((card, option, out) in found) {
            val others = card.proposals.any { o -> o.id != option.id && o.action.edits && o.action.type != GuideAction.BALANCE && GuideActions.tryApply(twoParts, card.id, o.id, 700L).problem == null }
            val passed = out.project.guide.statusOf(card.id) == GuideStatus.SKIPPED && "Le Guide passe à la suite." in out.problem!!
            // Another choice of the step does change something: the step stays, the words do not say it is passed.
            if (if (others) out.project !== twoParts || "passe à la suite" in out.problem!! else !passed) stuck += "${card.id}/${option.id}: ${out.problem}"
        }
        assertEquals("steps where the Guide stays", emptyList<String>(), stuck)
        assertTrue("at least one is passed", found.any { (c, _, out) -> out.project.guide.statusOf(c.id) == GuideStatus.SKIPPED })
    }

    /** T17-62: « la piste n'a pas cet effet » is said of effects only, never of a part the song does not have. */
    @Test
    fun aMissingPartIsNotSaidToBeAMissingEffect() {
        val parts = setOf(GuideAction.SUBTRACT, GuideAction.CURVE, GuideAction.FILL, GuideAction.MUTE)
        val found = nothingToChange(twoParts).filter { (_, o, _) -> o.action.type in parts }
        assertTrue("a song of Partie 1 and 2 has such steps", found.isNotEmpty())
        assertEquals(emptyList<String>(), found.filter { (_, _, out) -> "cet effet" in out.problem!! }.map { (c, o, out) -> "${c.id}/${o.id}: ${out.problem}" })
    }

    /** The song with every fader of the Mix where a new strip starts (0 dB), then channel [ch] at [volume]. */
    private fun flat(p: Project, ch: Int = -1, volume: Float = 0.8f): Project =
        p.copy(mixer = p.mixer.copy(channels = p.mixer.channels.mapIndexed { i, c -> c.copy(volume = if (i == ch) volume else 0.8f) }))

    private fun hasFact(p: Project, id: String) = GuideAnalyzer.analyze(p).facts.any { it.id == id }

    /** T17-128: « Tous les faders » are those the Mix shows: the 303's at -4.6 dB, though it plays nothing, is one of them. */
    @Test
    fun allTheFadersAreAtZeroOnlyWhenEveryoneOfTheMixIs() {
        assertTrue("every fader at 0 dB", hasFact(flat(song), "mix.faders_flat"))
        assertFalse("the 303's fader moved", hasFact(flat(song, 1, 0.6f), "mix.faders_flat"))
        assertFalse("the drums' fader moved", hasFact(flat(song, 0, 0.6f), "mix.faders_flat"))
        // An instrument the song does not play yet has its strip in the Mix all the same.
        val idle = song.withoutLead()
        val ch = song.guideTracks().first { it.role == GuideRoles.LEAD }.channel
        assertTrue("an idle track at 0 dB", hasFact(flat(idle), "mix.faders_flat"))
        assertFalse("the idle track's fader moved", hasFact(flat(idle, ch, 0.6f), "mix.faders_flat"))
    }

    /** T17-129: « N pistes, toutes au centre » says which tracks it counts: the Mix shows more of them. */
    @Test
    fun theTracksAtTheCentreAreNamed() {
        val centred = song.copy(mixer = song.mixer.copy(channels = song.mixer.channels.map { it.copy(pan = 0f) }))
        val report = GuideAnalyzer.analyze(centred)
        val fact = report.facts.single { it.id == "mix.no_pans" }
        val names = centred.guideTracks().filter { it.key in fact.tracks }.map { it.name }
        assertTrue("some tracks are counted", names.isNotEmpty())
        assertTrue("the count said: ${fact.text}", "${names.size} pistes" in fact.text)
        assertEquals("not named in: ${fact.text}", emptyList<String>(), names.filter { it !in fact.text })
    }
}
