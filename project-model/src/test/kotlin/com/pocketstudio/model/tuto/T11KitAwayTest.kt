package com.pocketstudio.model.tuto

import com.pocketstudio.model.PackEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tour 11, P055 (seats Bc synthwave, Bd house, Cb): « Quand le tuto dit que le kit du style est chargé, l'écran affiche
 * le nom de ce kit, pas « Perso ». » « Plus tard » touched (or the course gone on without an answer), the pads kept the
 * app's sounds and the ready step still said « le kit de la synthwave est déjà chargé ».
 */
class T11KitAwayTest {
    private fun entries(target: TutoTarget): List<PackEntry> {
        val s = target.style
        val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
        return ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }
    }

    @Test
    fun theReadyStepDoesNotSayTheKitIsThereAfterLater() {
        for (style in listOf("house", "synthwave")) {
            val target = TutoTarget.of(style)!!
            val index = entries(target)
            val ready = TutoCourse.of(style)!!.chaptersFor(TutoLevel.Facile).flatMap { it.steps }.first { it.id == "ready" }
            val later = TutoProgress(style, TutoLevel.Facile, kit = TutoProgress.KIT_BUILT_IN)
            assertTrue("$style: « Plus tard », the kit is away", TutoKit.away(target, later, index))
            assertEquals("$style: the ready step said the kit was loaded", TutoKit.READY_PENDING, TutoKit.readyText(ready.text, TutoKit.away(target, later, index)))
            // Its pack on the pads, or no catalogue (nothing known): the words stay.
            assertFalse(TutoKit.away(target, later.copy(kit = TutoProgress.KIT_PACK), index))
            assertFalse(TutoKit.away(target, later, null))
            // A style whose catalogue has no pack: the built-in kit is its own.
            assertFalse(TutoKit.away(target, later, emptyList()))
        }
    }
}
