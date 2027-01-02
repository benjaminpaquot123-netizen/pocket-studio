package com.pocketstudio.app

import com.pocketstudio.app.session.PartIntent
import com.pocketstudio.app.session.applyTo
import com.pocketstudio.app.session.partChoices
import com.pocketstudio.app.session.partSheetUi
import com.pocketstudio.app.session.saidIn
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.Scene
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot C18T-25: what the part sheet offers, does and says. */
class C18t25PartSheetTest {
    private val drums = DrumPattern(steps = 16).toggle(0, 0).toggle(1, 4)

    private fun song(vararg bars: Int): Project = Project(
        drums = drums, scenes = bars.indices.map { Scene(Scene.NAMES[it], drums, label = "Partie ${it + 1}") },
        song = bars.mapIndexed { i, n -> SongPart(i, n) },
    ).sanitized()

    private fun said(p: Project, index: Int, intent: PartIntent) = intent.saidIn(p, index, partSheetUi(p, index)!!)

    /** A fade already there, one curve in all: the reason said is « the 16 curves are taken ». */
    @Test
    fun aFadeAlreadyThereIsNotSaidToLackACurve() {
        val once = PartIntent.FadeOut.applyTo(song(4, 4), 1)
        assertEquals("one curve in all", 1, once.automation.size)
        val line = said(once, 1, PartIntent.FadeOut)
        assertEquals(tr("Rien n'a changé : le fondu est déjà là."), line)
    }

    /**
     * C18T-69 (C18-rythme-428): « Un fondu va au bout de sa partie, même après la mesure 256 ; au-delà de ce qu'une courbe sait
     * tenir (1024 mesures en 4/4), la fiche donne cette limite. » Past bar 256 the fade is made and said done; past the last
     * bar of a curve nothing changes, and no curve is lacking: « the 16 curves are taken » is not said.
     */
    @Test
    fun aFadeTooFarInTheSongIsNotSaidToLackACurve() {
        val far = song(1, 1, 8).let { it.copy(song = listOf(it.song[0].copy(bars = 128), it.song[1].copy(bars = 128), it.song[2])) }
        assertEquals("the fade is made", 1, PartIntent.FadeOut.applyTo(far, 2).automation.size)
        val done = said(far, 2, PartIntent.FadeOut).orEmpty()
        assertTrue("said done: $done", done.startsWith("Fait"))

        val tooFar = song(1).let { it.copy(song = List(9) { _ -> it.song[0].copy(bars = 128) }) }
        assertEquals("nothing changes", tooFar, PartIntent.FadeOut.applyTo(tooFar, 8))
        val line = said(tooFar, 8, PartIntent.FadeOut).orEmpty()
        assertTrue("a refusal is said: $line", line.startsWith("Rien n'a changé"))
        assertFalse("said: $line", line.contains("16 courbes"))
    }

    /** « Montée avant »: the part before with its drums off comes back with them in the added bars. */
    @Test
    fun theAddedBarsOfABuildUpSoundLikeThePartBefore() {
        val p = song(4, 4).let { it.copy(song = listOf(it.song[0].copy(muted = setOf(SongPart.DRUMS)), it.song[1])) }
        val q = PartIntent.BuildUp(4).applyTo(p, 1)
        assertEquals("four bars of their own were added", 3, q.song.size)
        assertEquals(setOf(SongPart.DRUMS), q.song[1].muted)
    }

    /** « Ajouter une fin » once the song has its « Fin »: nothing left to add. */
    @Test
    fun aSongWithItsEndingOffersNoOther() {
        val once = PartIntent.Ending.applyTo(song(4, 4), 1)
        val choice = partChoices(partSheetUi(once, once.song.lastIndex)!!).first { it.intent == PartIntent.Ending }
        assertFalse("« Ajouter une fin » still offered", choice.enabled)
        assertEquals(once.song.size, PartIntent.Ending.applyTo(once, once.song.lastIndex).song.size)
    }

    /** « Fill à la fin » touched twice on a part of four bars: one fill. */
    @Test
    fun aSecondTouchOnFillIsNotAnotherFill() {
        val once = PartIntent.Fill.applyTo(song(4, 4), 0)
        val ui = partSheetUi(once, 0)!!
        assertFalse("« ${tr("Fill à la fin")} » still offered on the part that just got it", partChoices(ui).first { it.intent == PartIntent.Fill }.enabled)
    }

    /** « Fill à la fin », then « Variation » on the part: its fill still follows it, no other is offered. */
    @Test
    fun aVariationKeepsTheFillItEndsOn() {
        val p = song(4, 4).let { it.copy(song = listOf(it.song[0], it.song[1], it.song[0])) }
        val q = PartIntent.Variation.applyTo(PartIntent.Fill.applyTo(p, 0), 0)
        assertFalse("another fill offered", partChoices(partSheetUi(q, 0)!!).first { it.intent == PartIntent.Fill }.enabled)
    }
}
