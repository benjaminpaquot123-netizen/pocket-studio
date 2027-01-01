package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Lot C18T-66 (C18-rythme-253): a kit's long name on « Kit : … ▾ », whole or ended by « … », never cut in a word. */
@RunWith(RobolectricTestRunner::class)
class C18t66KitNameTest {
    @After
    fun end() {
        I18n.lang = Lang.FR
    }

    /** The project once the pack [kit] is on its [pads], each name saved as PadSamples does (40 characters at most). */
    private fun on(kit: String, pads: Iterable<Int>) = Project().let { p ->
        p.copy(drums = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i in pads) l.copy(sample = PadSample("x.wav", DefaultNames.kitPad(kit, i).take(40))) else l }))
    }

    private fun wholeOrEllipsis(kit: String, pads: Iterable<Int>) {
        val shown = kitName(on(kit, pads))
        if (shown == kit) return
        assertTrue("« $shown » is cut with no « … »", shown.endsWith("…"))
        val kept = shown.removeSuffix("…")
        assertTrue("« $shown » is not the start of « $kit »", kept.isNotBlank() && kit.startsWith(kept))
        assertTrue("« $shown » is cut in a word", !kit[kept.length].isLetterOrDigit())
    }

    @Test
    fun aLongKitNameIsNotCutInTheMiddleOfAWord() = wholeOrEllipsis("Un kit au nom vraiment long", listOf(0))

    /** All its pads say the same kit: its name never turns into « Perso ». */
    @Test
    fun aLongKitNameOnAllItsPadsIsNotCutInAWord() = wholeOrEllipsis("Un kit au nom vraiment long", 0..15)

    @Test
    fun aNameJustOverEighteenLettersIsWhole() = assertEquals("Techno industrielle", kitName(on("Techno industrielle", 0..15)))

    @Test
    fun control_aShortKitNameIsWhole() = assertEquals("Boom bap", kitName(on("Boom bap", listOf(0))))

    /**
     * The pad's own name at the end is never the part cut: the next kit still replaces it. What a pad keeps of a name, no
     * more 40 letters (S-n9-2: « Le nom de mon kit se lit en entier sur sa puce et sur ses pads. »).
     */
    @Test
    fun everyPadKeepsItsWholeName() = DefaultNames.KIT_PADS.forEachIndexed { pad, word ->
        val saved = DefaultNames.kitPad("Un kit au nom vraiment très très long", pad).take(com.pocketstudio.model.PadSample.MAX_NAME)
        assertEquals(saved, word, saved.substringAfterLast(" · "))
    }
}
