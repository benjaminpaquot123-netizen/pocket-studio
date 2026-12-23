package com.pocketstudio.app.rhythm

import com.pocketstudio.model.DefaultNames
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.Project
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertFalse
import org.junit.Test

/** CHERCHE-18, zone « rythme »: the kit's name after « Faire un kit avec la batterie ». Red on the frozen code. */
class Cherche18RythmeNomKitCoupsTest {
    private fun made(vararg hits: Pair<Int, String>): Project {
        val p = Project()
        val lanes = p.drums.lanes.toMutableList()
        hits.forEach { (lane, kind) -> lanes[lane] = lanes[lane].copy(sample = PadSample(file = "c$lane.wav", name = DefaultNames.stemPad(kind, "Ma chanson"))) }
        return p.copy(drums = p.drums.copy(lanes = lanes))
    }

    private fun notNamedAfterAHit(p: Project) = assertFalse("the kit is named « ${kitName(p)} »", kitName(p) in listOf("Kick", "Caisse", "Charley").map { tr(it) })

    @Test
    fun aKitMadeOfKicksOnlyIsNotNamedKick() = notNamedAfterAHit(made(0 to "Kick", 1 to "Kick"))

    @Test
    fun control_aKitMadeOfTwoKindsIsNotNamedAfterOne() = notNamedAfterAHit(made(0 to "Kick", 2 to "Caisse"))
}
