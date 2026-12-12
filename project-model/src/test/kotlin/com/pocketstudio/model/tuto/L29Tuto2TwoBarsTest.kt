package com.pocketstudio.model.tuto

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Lot L29-TUTO-2, TUTOA-51 (tours 6 and 9, Rythme step 15: « un bouton « Passer à 2 mesures » et deux mesures à
 * remplir / aucun bouton de ce nom, chapitre réussi avec 3 cases sur 1 seule mesure » ; « tous mes coups sont à
 * 100 % et le tuto les accepte »). « Quand la consigne parle de deux mesures ou d'un bouton, ce bouton existe et
 * l'étape demande bien les deux mesures. »
 */
class L29Tuto2TwoBarsTest {
    private val passTo = Regex("""Passer à (\d+) mesures""")
    /** A drum step's words counting its loop's bars (« les cases en pointillé des 2 mesures »). */
    private val overBars = Regex("""(?<!toutes )(?:des|les|sur) (\d+) mesures""")

    @Test
    fun aStepNamingPasserADeuxMesuresOffersTheButtonAndWantsBothBars() {
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                for (s in TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }) {
                    val words = s.textFor(level)
                    val bars = (passTo.find(words) ?: overBars.find(words)?.takeIf { s.check.startsWith("lane:") })?.groupValues?.get(1)?.toInt() ?: continue
                    val where = "$style/$level/${s.id}"
                    val shown = TutoChecks.show(s, target.blank(), target, level)
                    if (shown == null) { failed += "$where: no answer to show"; continue }
                    val per = shown.stepsPerBar
                    checked++
                    if (shown.drums.steps < bars * per) failed += "$where: the answer holds ${shown.drums.steps / per} bar(s), the words say $bars"
                    val blank = target.blank()
                    val one = blank.copy(drums = blank.drums.copy(steps = per))
                    val need = TutoChecks.need(s, one, target, level = level)
                    if (need != TutoNeed.Bars(bars)) failed += "$where: on one bar the panel offers $need, not « Passer à $bars mesures »"
                    // Only the first bar of the answer played: the step must not tick.
                    val firstBar = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.map { l -> l.copy(hits = l.hits.filterKeys { it < per }) }))
                    if (TutoChecks.done(s, firstBar, target)) failed += "$where: ticks with only the first bar played"
                    if (TutoChecks.done(s, firstBar.copy(drums = firstBar.drums.copy(steps = per)), target)) failed += "$where: ticks on a one-bar loop"
                }
            }
        }
        assertTrue("no « Passer à N mesures » step checked", checked >= 10)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }

    /** Words asking softer or louder hits (« plus doux », « fantôme », « accent »...): every lane step saying them. */
    @Test
    fun aDrumStepAskingSofterHitsDoesNotTickWithEveryHitLoud() {
        val words = Regex("""\bdoux\b|\bdouces?\b|fantômes?|plus forts?\b|accent|deux forces""", RegexOption.IGNORE_CASE)
        val failed = mutableListOf<String>()
        var checked = 0
        for (style in TutoCourse.STYLES) {
            val target = TutoTarget.of(style)!!
            for (level in TutoLevel.entries) {
                val all = TutoCourse.of(style)!!.chaptersFor(level).flatMap { it.steps }
                for ((i, s) in all.withIndex()) {
                    if (!s.check.startsWith("lane:") || !words.containsMatchIn(s.textFor(level))) continue
                    if (all.drop(i + 1).any { it.check == "velocity:" + TutoChecks.argOf(s.check) }) continue
                    val shown = TutoChecks.show(s, target.blank(), target, level) ?: continue
                    val lane = TutoChecks.laneOf(TutoChecks.argOf(s.check))
                    val soft = shown.drums.lanes[lane].hits.filterValues { it.velocity < TutoChecks.SOFT_LINE }.keys
                    if (soft.isEmpty() || !TutoChecks.done(s.copy(shownAt = level), shown, target)) continue
                    val loud = shown.copy(drums = shown.drums.copy(lanes = shown.drums.lanes.mapIndexed { j, l ->
                        if (j != lane) l else l.copy(hits = l.hits.mapValues { (k, h) -> if (k in soft) h.copy(velocity = 1f) else h })
                    }))
                    checked++
                    if (TutoChecks.done(s.copy(shownAt = level), loud, target)) failed += "$style/$level/${s.id}: ticks at 100 % (« ${s.textFor(level).take(70)} »)"
                }
            }
        }
        assertTrue("no soft step checked", checked >= 5)
        assertTrue(failed.joinToString("\n"), failed.isEmpty())
    }
}
