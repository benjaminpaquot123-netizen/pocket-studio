package com.pocketstudio.app.ui

import com.pocketstudio.app.rhythm.kitName
import com.pocketstudio.app.tuto.tutoText
import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.PackSound
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.StarterWizard
import com.pocketstudio.model.tuto.TutoTarget
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** F01, TUTOB-31: the kit the tutorial offers (its card) and the Kit button say the same name. */
class F01TutoKitNameTest {
    @Test(timeout = 60_000)
    fun kitButtonNamesTheKitTheTutorialOffered() {
        val targets = StarterWizard.STYLES.mapNotNull { TutoTarget.of(it.id) }
        assertTrue(targets.isNotEmpty())
        for (target in targets) {
            val sounds = mapOf(0 to ("pack-a" to PackSound("k.wav", "kick", "Kick")), 2 to ("pack-b" to PackSound("h.wav", "hat", "Hat")))
            val named = tutoKitNamed(target, sounds, mapOf("pack-a" to "Pack A", "pack-b" to "Pack B"))
            val base = DrumPattern()
            val lanes = base.lanes.mapIndexed { i, l -> named[i]?.let { l.copy(sample = PadSample("$i.wav", DefaultNames.kitPad(it.second, i))) } ?: l }
            val p = Project(drums = base.copy(lanes = lanes), style = target.style.id)
            assertEquals("style ${target.style.id}", tutoText(target.style.name), kitName(p))
        }
    }
}
