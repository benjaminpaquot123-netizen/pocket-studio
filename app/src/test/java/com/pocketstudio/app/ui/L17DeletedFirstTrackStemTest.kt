package com.pocketstudio.app.ui

import com.pocketstudio.model.InstrumentTrack
import com.pocketstudio.model.Project
import com.pocketstudio.model.removeFirstTrack
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * REV-261: « Une première piste supprimée : comportement des pistes séparées confirmé. » Deleted and still blank, the first
 * track is no strip (Mix, Sons) and no separate track in the export, not even a « Synthé (vide) » line: nothing of the
 * user's is lost, it holds no note. Written on again, it is a strip again.
 */
@RunWith(RobolectricTestRunner::class)
class L17DeletedFirstTrackStemTest {
    private val ch0 = InstrumentTrack.mixerChannel(0)

    @Test
    fun aDeletedFirstTrackIsNoSeparateTrack() {
        val p = Project().removeFirstTrack()
        val strips = mixerStrips(p)
        assertFalse("the deleted first track is still a strip", strips.any { it.ch == ch0 })
        val skips = com.pocketstudio.app.rhythm.stemSkips(p, false, strips.associate { it.ch to it.name })
        assertTrue("the export lists the deleted first track: $skips", skips.none { it.startsWith("Synthé") })
    }

    @Test
    fun aFirstTrackStillThereIsAStrip() {
        assertTrue("the first track is a strip", mixerStrips(Project()).any { it.ch == ch0 })
    }
}
