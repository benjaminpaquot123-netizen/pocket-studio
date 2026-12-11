package com.pocketstudio.app.guide

import com.pocketstudio.model.DrumPattern
import com.pocketstudio.model.Project
import com.pocketstudio.model.SongPart
import com.pocketstudio.model.copySceneTo
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * SEA-12 (GUIDE-1): « Quand je compte les parties, le même nombre s'affiche sur tous les écrans. » The guide's
 * « Ton morceau est prêt » line counts like the share sheet: 19 passages over 9 parts is not « 19 parties ».
 */
@RunWith(RobolectricTestRunner::class)
class Guide1PartCountTest {
    @Test
    fun theReadyLineCountsPassagesAndDifferentParts() {
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized()
        for (i in 1 until 9) p = p.copySceneTo(i)
        p = p.copy(song = (0 until 19).map { SongPart(it % 9, 1) }).sanitized()
        assertTrue("setup", p.song.size == 19 && p.song.map { it.scene }.distinct().size == 9)
        val line = GuideViewModel.readyLine(p)
        assertTrue("guide says « $line »", "19 passages · 9 parties différentes" in line)
    }

    @Test
    fun aSongWithoutRepeatsStillSaysParties() {
        var p = Project(drums = DrumPattern().toggle(0, 0)).sanitized().copySceneTo(1).copySceneTo(2)
        p = p.copy(song = listOf(SongPart(0, 1), SongPart(1, 1), SongPart(2, 1))).sanitized()
        val line = GuideViewModel.readyLine(p)
        assertTrue("guide says « $line »", "3 parties" in line && "passages" !in line)
    }
}
