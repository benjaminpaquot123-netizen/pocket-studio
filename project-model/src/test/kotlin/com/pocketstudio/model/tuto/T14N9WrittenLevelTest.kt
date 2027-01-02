package com.pocketstudio.model.tuto

import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.log10
import kotlin.math.roundToInt

/**
 * Tour 14, N9 (lo-fi and afrobeats « levels », seats lotA/a #186, lotA/b #152): the card says « Normal » becomes « −1 »,
 * « Montre-moi » lowered the faders to « −4 » and the app ticked that. Acceptance: « Montre-moi et la validation utilisent
 * la valeur écrite dans la carte. »
 *
 * T16-04 (tour 16) replaces that acceptance: « une baisse au moins égale à celle demandée valide (−4 quand la carte dit −1
 * coche ; une hausse ou une baisse plus faible ne coche pas) ». Montre-moi still lowers to the written « −1 ».
 */
class T14N9WrittenLevelTest {
    private fun upTo(style: String, id: String): Project {
        val target = TutoTarget.of(style)!!
        var p = target.blank()
        for (s in TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }) {
            if (s.id == id) return p
            if (s.listening) continue
            var tries = 0
            while (!TutoChecks.done(s, p, target, null) && tries++ < 8) {
                val need = TutoChecks.need(s, p, target, null)
                val q = need?.let { TutoChecks.fulfil(it, s, p, target)?.first } ?: TutoChecks.show(s, p, target) ?: break
                if (q == p) break
                p = q
            }
        }
        error("no step $id")
    }

    private fun step(style: String) = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.first { it.id == "levels" }

    /** The fader's words' number (« −1 »), from where it was to where it is (the app's 0.8 = unity, gain squared). */
    private fun moved(before: Float, now: Float) = (40 * log10(now / before)).roundToInt()

    @Test
    fun t16_04_aDropAtLeastTheWrittenLevelTicks() {
        for (style in listOf("lofi", "afrobeats")) {
            val target = TutoTarget.of(style)!!
            val s = step(style)
            val p = upTo(style, "levels")
            val armed = TutoChecks.signature("volumes:pad,lead", p)
            val chans = listOf("pad", "lead").map { InstrumentTrack.mixerChannel(TutoChecks.trackFor(p, it)!!) }
            val shown = TutoChecks.show(s, p, target)!!
            for (ch in chans) assertEquals("$style: Montre-moi shows « −1 »", -1, moved(p.mixer.channels[ch].volume, shown.mixer.channels[ch].volume))
            assertTrue("$style: the demonstration ticks", TutoChecks.done(s, shown, target, armed))
            val four = TutoChecks.withChannels(p, chans) { it.copy(volume = it.volume * 0.8f) }
            for (ch in chans) assertEquals(-4, moved(p.mixer.channels[ch].volume, four.mixer.channels[ch].volume))
            assertTrue("$style: T16-04 « −4 » is at least the « −1 » the card writes", TutoChecks.done(s, four, target, armed))
            val weaker = TutoChecks.withChannels(p, chans) { it.copy(volume = it.volume * 0.99f) }
            assertFalse("$style: T16-04 a weaker drop does not tick", TutoChecks.done(s, weaker, target, armed))
            val raised = TutoChecks.withChannels(p, chans) { it.copy(volume = it.volume * 1.2f) }
            assertFalse("$style: T16-04 a raise does not tick", TutoChecks.done(s, raised, target, armed))
        }
    }
}
