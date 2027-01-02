package com.pocketstudio.app.tuto

import com.pocketstudio.model.Project
import com.pocketstudio.model.WizardAcid
import com.pocketstudio.model.tuto.TutoLevel
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

/** S-n11-1: « Le chapitre de la 303 est fini : un second appui sur « Écris-moi une ligne » ne casse pas ma réussite. » */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w360dp-h640dp")
internal class P11SecondTouchTest : P11Tuto() {
    private var seed = 0
    private var density: Float? = null

    override fun generated(p: Project): Project {
        val asked = density?.let { p.copy(acid = p.acid.copy(density = it)) } ?: p
        return p.copy(acid = WizardAcid.generateFor(asked, Random(seed++)))
    }

    private fun pressed(style: String, level: TutoLevel, d: Float?, times: Int) {
        seed = 0
        density = d
        val c = at303(style, level)
        c.acidHints(flow.value)
        TutoAcidLine.write!!.invoke()
        await("ticked") { c.ticked }
        repeat(times) {
            flow.value = generated(flow.value)
            settleQuiet()
            assertTrue("$style $level, density $d, touch ${it + 2}: taken back, ${flow.value.acid.steps.take(flow.value.acid.length).count { s -> s.gate }} notes", c.ticked)
        }
    }

    @Test fun acidHouseFacile() = pressed("acid_house", TutoLevel.Facile, null, 20)
    @Test fun acidHousePro() = pressed("acid_house", TutoLevel.Pro, null, 20)
    @Test fun acidcoreFacile() = pressed("acidcore", TutoLevel.Facile, null, 20)

    /** « Densité » at its lowest: the line invented has few notes, or none. */
    @Test fun withTheLowestDensity() = pressed("acid_house", TutoLevel.Facile, 0f, 20)
    @Test fun withALowDensity() = pressed("acid_house", TutoLevel.Facile, 0.1f, 20)
}
