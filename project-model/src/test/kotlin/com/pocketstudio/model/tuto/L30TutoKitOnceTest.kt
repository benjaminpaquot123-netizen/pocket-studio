package com.pocketstudio.model.tuto

import com.pocketstudio.model.PackEntry
import com.pocketstudio.model.Project
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * L30-TUTO-1, TUTOB-30 (tour 9, t9-20, t9-28, t9-40: the kit loaded, or « Plus tard » said, and chapters 11 to 13 still
 * offered « Télécharger le kit … »). « Quand j'ai dit Plus tard ou chargé le kit, je ne vois plus l'offre du kit à chaque
 * étape. » Once the kit is decided, no step of any course offers it again, whatever is on the phone.
 */
class L30TutoKitOnceTest {
    @Test
    fun aDecidedKitIsNeverOfferedAgain() {
        for (id in TutoCourse.STYLES) {
            val target = TutoTarget.of(id) ?: continue
            val s = target.style
            val ids = (s.lines.filter { it.voice == null }.mapNotNull { s.kit[it.role] } + s.id).distinct()
            val index = ids.map { PackEntry(it, "Pack $it", "$it.zip", "a".repeat(64), 1_500_000, 12) }
            for (level in TutoLevel.entries) for (step in TutoCourse.of(id)!!.chaptersFor(level).flatMap { it.steps }) {
                for (kit in listOf(TutoProgress.KIT_PACK, TutoProgress.KIT_BUILT_IN)) {
                    val p = TutoProgress(id, level, done = setOf(step.id), current = step.id, kit = kit)
                    assertEquals("$id, $level, ${step.id}, $kit", TutoKit.Offer.Wait, TutoKit.offer(target, p, Project(), index, emptyList(), asked = false))
                }
            }
        }
    }
}
