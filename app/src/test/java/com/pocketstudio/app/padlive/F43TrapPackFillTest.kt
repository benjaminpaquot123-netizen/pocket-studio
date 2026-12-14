package com.pocketstudio.app.padlive

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadLive
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot F43, LP-04: « Quand je choisis le pack Trap, tous ses pads sont remplis et nommés dans ma langue. » */
class F43TrapPackFillTest {
    @After
    fun french() {
        I18n.lang = Lang.FR
    }

    @Test
    fun everyStylePackHasLoopsForItsTwoRows() {
        PadLive.PACKS.filter { it.style != null }.forEach { pack ->
            val song = PadLive.packSong(pack, PadLive.TEMPO)!!
            val loops = packLoops(song, PadLive.MAX_LOOPS)
            // A loop's render can come out silent and be skipped: more candidates than places.
            assertTrue("${pack.id}: ${loops.size} loops for ${PadLive.MAX_LOOPS} pads", loops.size >= PadLive.MAX_LOOPS)
            val shown = loops.take(PadLive.MAX_LOOPS)
            assertEquals("${pack.id}: the same loop twice", shown.size, shown.map { it.key to it.scene }.distinct().size)
            assertEquals("${pack.id}: two pads with the same name", shown.size, shown.map { it.name }.distinct().size)
        }
    }

    @Test
    fun trapPadsAreNamedInTheUsersLanguage() {
        val trap = PadLive.pack("trap")!!
        val song = PadLive.packSong(trap, PadLive.TEMPO)!!
        val names = packLoops(song, PadLive.MAX_LOOPS).map { it.name } + trap.hits.map { it.name }
        Lang.entries.forEach { lang ->
            I18n.lang = lang
            names.forEach { n ->
                // « Batterie 2 »: another part of an app's name, numbered (translated as its name is).
                val base = n.replace(Regex(""" \d+$"""), "")
                assertTrue("$lang: « $n » is not one of the app's names", DefaultNames.isDefault(base) || DefaultNames.shownSample(n) != n)
            }
        }
    }
}
