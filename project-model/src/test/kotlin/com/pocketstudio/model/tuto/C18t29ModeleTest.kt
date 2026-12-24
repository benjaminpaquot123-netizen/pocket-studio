package com.pocketstudio.model.tuto

import com.pocketstudio.model.guide.GuideStatus
import com.pocketstudio.model.Hit
import com.pocketstudio.model.Project
import com.pocketstudio.model.SoundLibrary
import com.pocketstudio.model.instrumentTracks
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.SynthPatch
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-29: the share step of an empty song, the pad a step names, the soft cells and the piano of the stabs. */
class C18t29ModeleTest {

    private fun step(style: String, id: String, level: TutoLevel = TutoLevel.Facile): TutoStep =
        TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.first { it.id == id }

    /** [p] with [hits] alone on [pad], its loop as long as [steps]. */
    private fun on(p: Project, pad: Int, steps: Int, hits: Map<Int, Hit>): Project =
        p.copy(drums = p.drums.copy(steps = steps, lanes = p.drums.lanes.mapIndexed { i, l -> if (i == pad) l.copy(hits = hits) else l }))

    private fun shared(p: Project) = p.copy(guide = p.guide.withStatus(TutoChecks.SHARED_CARD, GuideStatus.DONE, 0L, "keep"))

    // V1-115
    @Test
    fun unMorceauVideNeFinitPasLePartage() {
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val share = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.firstOrNull { it.check == "shared" } ?: continue
            assertFalse("$style: an empty song is not shared work", TutoChecks.done(share, shared(target.blank()), target))
            assertTrue("$style: a real song is", TutoChecks.done(share, shared(on(target.blank(), 0, 16, mapOf(0 to Hit()))), target))
        }
    }

    // V1-117: the pad the words name (the voice of the style's line), on its own.
    private val named = listOf(
        "afro_house" to "perc_do", "afro_house" to "hat_do", "afro_house" to "wood_do", "afrobeats" to "shaker_do",
        "amapiano" to "hat_do", "disco" to "perc_do", "disco" to "tamb_do", "minimal" to "perc2_do", "uk_garage" to "perc_do",
    )

    @Test
    fun lePadNommeParLaConsigneValideLEtape() {
        val refused = ArrayList<String>()
        for ((style, id) in named) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            val s = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.firstOrNull { it.id == id } ?: continue
            val line = target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s))!!
            // As long as « Montre-moi » makes the loop of this step.
            val shown = TutoChecks.show(s, target.blank(), target)!!
            val steps = shown.drums.steps
            val hits = StarterWizard.hits(line, steps)
            if (!TutoChecks.done(s, on(target.blank(), line.voice!!, steps, hits), target)) refused += "$style/$id/$level pad ${line.voice}"
            assertTrue("$style/$id: the role's own pad still counts", TutoChecks.done(s, shown, target))
            assertFalse("$style/$id: another pad does not", TutoChecks.done(s, on(target.blank(), 1, steps, hits), target))
        }
        assertEquals(emptyList<String>(), refused)
    }

    // V1-021: a line that mixes quiet and very quiet cells asks to soften the very quiet ones only.
    @Test
    fun uneLigneTouteDouceNeDemandePasDAdoucirToutesSesCases() {
        val all = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                if (!s.check.startsWith("lane:") || !TutoChecks.softChecked(s, target)) continue
                val line = target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s)) ?: continue
                if ('x' !in line.pattern || 'o' !in line.pattern) continue
                val shown = TutoChecks.show(s, target.blank(), target) ?: continue
                val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) }) }))
                val left = TutoChecks.softCellsLeft(s, loud, target)
                if (left.size == StarterWizard.hits(line, shown.drums.steps).size) all += "$style/$level/${s.id} ${line.pattern}: ${left.size}"
            }
        }
        assertEquals("every cell to soften, no loud one left", emptyList<String>(), all)
    }

    // V1-024
    @Test
    fun laPisteDesStabsDePianoEstUnPiano() {
        for (id in listOf("house", "pop")) {
            val target = TutoTarget.of(id)!!
            // The assistant sets the level, the width and the oversampling of every sound: the timbre is the rest.
            fun timbre(s: SynthPatch) = s.with(SynthPatch.GAIN, 0f).with(SynthPatch.WIDTH, 0f).with(SynthPatch.OVERSAMPLE, 0f)
            val piano = timbre(SoundLibrary.SYNTH.first { it.name == "Piano électrique" }.sound)
            val (made, track) = TutoChecks.partTrack(target.blank(), "pad", target)!!
            assertEquals("$id: the track the step makes", piano, timbre(made.instrumentTracks.first { it.id == track }.synth))
            assertEquals("$id: the example the step plays", piano, timbre(target.assistantSong.instrumentTracks.first { it.id == target.songTrack(StarterWizard.Part.Pad) }.synth))
        }
    }

    private fun hitsFor(s: TutoStep, target: TutoTarget, steps: Int, loud: Boolean = false): Map<Int, Hit> =
        StarterWizard.hits(target.line(TutoChecks.argOf(s.check), TutoChecks.partOf(s))!!, steps).mapValues { (_, h) -> if (loud) h.copy(velocity = 1f) else h }

    // C18-tuto-03, for the drums: the whole line is there in both levels, but only Pro's words ask for the soft hit.
    @Test
    fun unCoupFortNEstPasLeCoupDouxDemandeEnPro() {
        val kept = ArrayList<String>()
        var asked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            val facile = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.associateBy { it.id }
            for (pro in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Pro).flatMap { it.steps }) {
                val easy = facile[pro.id]?.takeIf { pro.check.startsWith("lane:") } ?: continue
                if (!TutoChecks.softChecked(pro, target) || TutoChecks.softChecked(easy, target)) continue
                val shown = TutoChecks.show(pro, target.blank(), target)!!
                val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.map { l -> l.copy(hits = l.hits.mapValues { (_, h) -> h.copy(velocity = 1f) }) }))
                if (!TutoChecks.done(easy, loud, target) || TutoChecks.done(pro, loud, target)) continue
                asked++
                val ticked = TutoProgress(style, TutoLevel.Facile, done = setOf(pro.id))
                if (pro.id in TutoPlay.atLevel(ticked, TutoLevel.Pro, loud, target).done) kept += "$style/${pro.id}"
                assertTrue("$style/${pro.id}: played soft, it stays ticked", pro.id in TutoPlay.atLevel(ticked, TutoLevel.Pro, shown, target).done)
                assertTrue("$style/${pro.id}: back to Facile, nothing is lost", pro.id in TutoPlay.atLevel(ticked.copy(level = TutoLevel.Pro), TutoLevel.Facile, loud, target).done)
            }
        }
        assertTrue("some steps ask it", asked > 0)
        assertEquals(emptyList<String>(), kept)
    }

    // V1-117, the step after: the congas late on the pad where they were accepted.
    @Test
    fun lesCongasEnRetardValentSurLeurPad() {
        val target = TutoTarget.of("afrobeats")!!
        val laid = step("afrobeats", "conga_do", TutoLevel.Pro)
        val late = step("afrobeats", "conga_late", TutoLevel.Pro)
        val hits = hitsFor(laid, target, 32)
        val p = on(target.blank(), 14, 32, hits)
        assertTrue(TutoChecks.done(laid, p, target))
        assertFalse(TutoChecks.done(late, p, target))
        assertTrue(TutoChecks.done(late, on(p, 14, 32, hits.mapValues { (_, h) -> h.copy(offset = 8f) }), target))
        assertTrue("« Montre-moi » too", TutoChecks.done(late, TutoChecks.show(late, p, target)!!, target))
        // The rim of the snare, late on the pad 10, is not the congas.
        assertFalse(TutoChecks.done(late, on(p, 10, 32, hitsFor(step("afrobeats", "rim_do", TutoLevel.Pro), target, 32).mapValues { (_, h) -> h.copy(offset = 8f) }), target))
    }

    // V1-117, the pads crossed: the shaker on the pad its words name is the wood's own; nothing of it is crossed out or erased.
    @Test
    fun leBoisGardeUnPadQuandLeShakerEtLesCongasOntPrisLesSiens() {
        val target = TutoTarget.of("afro_house")!!
        val congas = step("afro_house", "perc_do"); val shaker = step("afro_house", "hat_do"); val wood = step("afro_house", "wood_do")
        for (congaPad in listOf(14, 10)) {
            val p = on(on(target.blank(), congaPad, 32, hitsFor(congas, target, 32)), 13, 32, hitsFor(shaker, target, 32))
            assertTrue(TutoChecks.done(congas, p, target)); assertTrue(TutoChecks.done(shaker, p, target)); assertFalse(TutoChecks.done(wood, p, target))
            assertTrue("congas on $congaPad: no hit of the shaker crossed out", TutoChecks.toErase(wood, p, target).isNullOrEmpty())
            val (pad, cells) = TutoPlay.hint(wood, p, target, 32, null, false)!!
            assertTrue("congas on $congaPad: dotted on a free pad, not $pad", p.drums.lanes[pad].hits.isEmpty())
            assertEquals(hitsFor(wood, target, 32).keys, cells)
            assertTrue("congas on $congaPad: the wood by hand on pad $pad", TutoChecks.done(wood, on(p, pad, 32, hitsFor(wood, target, 32)), target))
            val shown = TutoChecks.show(wood, p, target)!!
            for (s in listOf(congas, shaker, wood)) assertTrue("congas on $congaPad: « Montre-moi » keeps ${s.id}", TutoChecks.done(s, shown, target))
        }
    }

    // The same, in the order of the course: every drum step before the wood stays done, the kick above all (its second pad is not free).
    @Test
    fun leBoisNePrendLePadDAucuneAutreLigne() {
        val target = TutoTarget.of("afro_house")!!
        for (level in TutoLevel.entries) {
            val lanes = TutoCourse.of("afro_house")!!.chaptersFor(level).flatMap { it.steps }.filter { it.check.startsWith("lane:") }
            val wood = lanes.first { it.id == "wood_do" }
            val before = lanes.takeWhile { it.id != wood.id }
            assertTrue("the kick is laid first", before.any { it.check.startsWith("lane:kick") })
            var p = target.blank().let { it.copy(drums = it.drums.copy(steps = 32)) }
            for (s in before) p = when (s.id) {
                "perc_do" -> on(p, 10, 32, hitsFor(s, target, 32))
                "hat_do" -> on(p, 13, 32, hitsFor(s, target, 32))
                else -> TutoChecks.show(s, p, target)!!
            }
            for (s in before) assertTrue("$level: ${s.id} before", TutoChecks.done(s, p, target))
            val (pad, _) = TutoPlay.hint(wood, p, target, 32, null, false)!!
            val byHand = on(p, pad, p.drums.steps, hitsFor(wood, target, p.drums.steps))
            for ((how, q) in listOf("by hand on $pad" to byHand, "« Montre-moi »" to TutoChecks.show(wood, p, target)!!)) for (s in before + wood) {
                assertTrue("$level, the wood $how: ${s.id} still done", TutoChecks.done(s, q, target))
                assertTrue("$level, the wood $how: nothing crossed out for ${s.id}", TutoChecks.toErase(s, q, target).isNullOrEmpty())
            }
        }
    }

    // A line on its named pad stays, even when all its cells are cells of the line that comes next.
    @Test
    fun uneLignePoseeSurLePadNommeNEstJamaisEcrasee() {
        val garage = TutoTarget.of("uk_garage")!!
        val snare = step("uk_garage", "snare_do"); val perc = step("uk_garage", "perc_do")
        val p = on(garage.blank(), 10, 32, hitsFor(snare, garage, 32))
        assertTrue(TutoChecks.done(snare, p, garage))
        for (s in listOf(snare, perc)) assertTrue("uk_garage: ${s.id} after the percussion", TutoChecks.done(s, TutoChecks.show(perc, p, garage)!!, garage))
    }

    // One hit off, and it is still the shaker: not taken for a wrong wood.
    @Test
    fun unCoupDeTraversNOtePasLeShaker() {
        val house = TutoTarget.of("afro_house")!!
        val shaker = hitsFor(step("afro_house", "hat_do"), house, 32); val wood = step("afro_house", "wood_do")
        for ((name, hits) in listOf("one missing" to shaker - shaker.keys.last(), "two missing" to shaker - shaker.keys.first() - shaker.keys.last())) {
            val q = on(house.blank(), 13, 32, hits)
            assertEquals("the shaker, $name: kept", hits, TutoChecks.show(wood, q, house)!!.drums.lanes[13].hits)
            assertTrue("the shaker, $name: nothing crossed out", TutoChecks.toErase(wood, q, house).isNullOrEmpty())
        }
    }

    // Every style, each line laid by hand on the pad its words name when it has one: no step undone by the next, none ticked before its turn.
    @Test
    fun aucuneLigneNEnDefaitUneAutreSurLesPadsNommes() {
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            val lanes = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filter { it.check.startsWith("lane:") && TutoChecks.partOf(it) == null }
            var p = target.blank().let { it.copy(drums = it.drums.copy(steps = 32)) }
            val laid = ArrayList<TutoStep>()
            for (s in lanes) {
                val line = target.line(TutoChecks.argOf(s.check))!!
                val known = laid.any { TutoChecks.argOf(it.check) == TutoChecks.argOf(s.check) }
                if (!known && TutoChecks.done(s, p, target)) wrong += "$style/$level ${s.id}: ticked before its turn"
                val steps = maxOf(p.drums.steps, line.pattern.length)
                val named = TutoChecks.padSets(TutoChecks.argOf(s.check), target, line).getOrNull(1)?.first()
                p = if (!known && named != null && p.drums.lanes[named].hits.isEmpty()) on(p, named, steps, hitsFor(s, target, steps)) else TutoChecks.show(s, p, target) ?: p
                laid += s
                for (e in laid) {
                    if (!TutoChecks.done(e, p, target)) wrong += "$style/$level ${e.id} undone by ${s.id}"
                    if (!TutoChecks.toErase(e, p, target).isNullOrEmpty()) wrong += "$style/$level ${e.id} crossed out after ${s.id}"
                }
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    // The pad of a line half written stays its own: the dots never jump to another one.
    @Test
    fun control_uneLigneEnCoursGardeSonPad() {
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.filter { it.check.startsWith("lane:") }) {
                val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                var hits = emptyMap<Int, Hit>()
                for ((at, h) in hitsFor(s, target, 32)) {
                    hits = hits + (at to h)
                    val p = on(target.blank(), lane, 32, hits)
                    TutoPlay.hint(s, p, target, 32, null, false)?.let { assertEquals("$style/${s.id} ${hits.keys}", lane, it.first) }
                }
            }
        }
    }

    // The line begun, or only its soft hits missing, on the pad its words name: everything stays on that pad.
    @Test
    fun uneLigneEnCoursSurLePadNommeYReste() {
        val wrong = ArrayList<String>()
        for ((style, id) in named) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            val s = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.firstOrNull { it.id == id } ?: continue
            val pad = target.line(TutoChecks.argOf(s.check))!!.voice!!
            val all = hitsFor(s, target, 32, loud = true)
            val begun = all.entries.take(all.size / 2).associate { it.key to it.value }
            val over = (0 until 32).firstOrNull { it !in all }?.let { begun + (it to Hit()) }
            for ((name, hits) in listOfNotNull("half" to begun, "loud" to all, over?.let { "one too many" to it })) {
                val p = on(target.blank(), pad, 32, hits)
                val at = TutoChecks.padOf(s, p, target)
                if (at != pad) wrong += "$style/$id/$level $name: dotted on $at, not $pad"
                val shown = TutoChecks.show(s, p, target)!!
                val holding = shown.drums.lanes.indices.filter { shown.drums.lanes[it].hits.isNotEmpty() }
                if (holding != listOf(pad)) wrong += "$style/$id/$level $name: « Montre-moi » leaves hits on $holding"
                if (name == "one too many" && TutoChecks.toErase(s, p, target)?.get(pad).isNullOrEmpty()) wrong += "$style/$id/$level: the hit too many is not crossed out"
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    // The congas over one bar, made two bars: the very cells of the wood, which the course asks for later. Still the congas.
    @Test
    fun lesCongasAllongeesNeDeviennentPasLeBois() {
        val target = TutoTarget.of("afro_house")!!
        val congas = step("afro_house", "perc_do")
        val bar = hitsFor(congas, target, 32).filterKeys { it < 16 }
        val p = on(target.blank(), 10, 32, bar + bar.mapKeys { it.key + 16 })
        assertEquals("witness: the wood's cells", hitsFor(step("afro_house", "wood_do"), target, 32).keys, p.drums.lanes[10].hits.keys)
        assertEquals(10, TutoChecks.padOf(congas, p, target))
        assertEquals(p.drums.lanes[10].hits.keys - hitsFor(congas, target, 32).keys, TutoChecks.toErase(congas, p, target)?.get(10))
    }

    // The clap's two first hits are the finger snap's whole line: the clap keeps its pad.
    @Test
    fun leClapCommenceNEstPasLeSnap() {
        val target = TutoTarget.of("jersey_club")!!
        val clap = TutoCourse.of("jersey_club")!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.first { it.check.startsWith("lane:clap") }
        assertEquals(4, TutoChecks.padOf(clap, on(target.blank(), 4, 32, mapOf(8 to Hit(), 24 to Hit())), target))
    }

    // Both its pads taken, a percussion goes on a percussion pad: never a tom, a snare or a kick.
    @Test
    fun lePadDeSecoursEstDeLaFamille() {
        for ((style, first, then) in listOf(Triple("pop", TutoLevel.Pro, "perc2_do"), Triple("afro_house", TutoLevel.Facile, "wood_do"))) {
            val target = TutoTarget.of(style)!!
            val steps = TutoCourse.of(style)!!.chaptersFor(first).flatMap { it.steps }.filter { it.check.startsWith("lane:") }
            var p = target.blank().let { it.copy(drums = it.drums.copy(steps = 32)) }
            for (s in steps.takeWhile { it.id != then }) {
                val line = target.line(TutoChecks.argOf(s.check))!!
                p = on(p, if (s.id == "perc_do" && style == "afro_house") 10 else line.voice?.takeIf { it == 13 } ?: TutoChecks.laneOf(TutoChecks.argOf(s.check)), 32, hitsFor(s, target, 32))
            }
            val pad = TutoChecks.padOf(steps.first { it.id == then }, p, target)!!
            assertTrue("$style: $then on pad $pad", pad in setOf(10, 11, 13, 14, 15))
            assertTrue("$style: an empty one", p.drums.lanes[pad].hits.isEmpty())
        }
    }

    // Every style: a step passed over, the later ones laid as dotted, then back to it. No line laid is written over nor crossed out.
    @Test
    fun revenirAUneEtapePasseeNEcrasePasLesSuivantes() {
        val wrong = ArrayList<String>()
        for (style in TutoCourse.STYLES) for (level in TutoLevel.entries) {
            val target = TutoTarget.of(style)!!
            val lanes = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }.filter { it.check.startsWith("lane:") && TutoChecks.partOf(it) == null }
                .distinctBy { TutoChecks.argOf(it.check) }
            val loop = maxOf(32, lanes.maxOf { target.line(TutoChecks.argOf(it.check))!!.pattern.length })
            for (passed in lanes) for (onNamed in listOf(false, true)) {
                var p = target.blank().let { it.copy(drums = it.drums.copy(steps = loop)) }
                val laid = ArrayList<TutoStep>()
                for (s in lanes) if (s !== passed) {
                    val named = target.line(TutoChecks.argOf(s.check))!!.voice?.takeIf { onNamed && it in TutoChecks.padSets(TutoChecks.argOf(s.check), target, target.line(TutoChecks.argOf(s.check))!!).last() && p.drums.lanes[it].hits.isEmpty() }
                    p = if (named != null) on(p, named, loop, hitsFor(s, target, loop)) else TutoChecks.show(s, p, target)!!
                    if (TutoChecks.done(s, p, target)) laid += s
                }
                if (style == "afro_house" && onNamed && passed.id == "perc_do") assertTrue(laid.any { it.id == "wood_do" })
                val after = TutoChecks.show(passed, p, target)!!
                for (e in laid) if (!TutoChecks.done(e, after, target)) wrong += "$style/$level named=$onNamed: ${e.id} undone going back to ${passed.id}"
            }
        }
        assertEquals(emptyList<String>(), wrong)
    }

    // The wood on its spare pad with a hit too many: it is crossed out there, the dots do not leave for another pad.
    @Test
    fun unCoupEnTropSurLePadDeSecoursEstBarre() {
        val target = TutoTarget.of("afro_house")!!
        val wood = step("afro_house", "wood_do")
        val p = on(on(target.blank(), 10, 32, hitsFor(step("afro_house", "perc_do"), target, 32)), 13, 32, hitsFor(step("afro_house", "hat_do"), target, 32))
        val pad = TutoChecks.padOf(wood, p, target)!!
        val q = on(p, pad, 32, hitsFor(wood, target, 32) + (1 to Hit()))
        assertEquals(pad, TutoChecks.padOf(wood, q, target))
        assertEquals(setOf(1), TutoChecks.toErase(wood, q, target)?.get(pad))
    }

    // Retro techno: the zap on the pad its words name, the loop then made four bars by the tutorial's button: it stays there.
    @Test
    fun leZapAllongeResteSurLePadNomme() {
        val target = TutoTarget.of("retro_techno")!!
        val zap = target.style.lines.first { it.voice == 15 }
        val s = TutoCourse.of("retro_techno")!!.chapters.flatMap { it.steps }.first { it.check.startsWith("lane:") && TutoChecks.argOf(it.check) == zap.role.id }
        val p = on(target.blank(), 15, 64, listOf(14, 30, 46, 62).associateWith { Hit() })
        assertEquals(15, TutoChecks.padOf(s, p, target))
        assertEquals(setOf(30, 62), TutoChecks.toErase(s, p, target)?.get(15))
    }

    // The user's own few hits on a spare pad are no beginning of the line: an empty pad is taken, they are not crossed out.
    @Test
    fun quelquesCoupsASoiNeSontPasLaLigne() {
        val target = TutoTarget.of("afro_house")!!
        val wood = step("afro_house", "wood_do")
        val p = on(on(target.blank(), 10, 32, hitsFor(step("afro_house", "perc_do"), target, 32)), 13, 32, hitsFor(step("afro_house", "hat_do"), target, 32))
        val spare = TutoChecks.padOf(wood, p, target)!!
        val q = on(p, spare, 32, listOf(0, 3, 5).associateWith { Hit() })
        assertTrue(TutoChecks.padOf(wood, q, target) != spare)
        assertEquals(null, TutoChecks.toErase(wood, q, target)?.get(spare))
    }
}
