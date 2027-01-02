package com.pocketstudio.app.rhythm

import com.pocketstudio.model.Project
import com.pocketstudio.model.TrackLayer
import com.pocketstudio.model.addTrack
import com.pocketstudio.model.i18n.tr
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** V2-247: « Je touche Annuler : je lis ce qui a été défait (volume, couche, rythme). » */
@RunWith(RobolectricTestRunner::class)
class P25AnnulerDitTest {
    private val p = Project()

    private fun volume(q: Project, ch: Int, v: Float) =
        q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c -> if (i == ch) c.copy(volume = v) else c }))

    private val layered = p.addTrack("Basse")!!.let { q -> q.copy(tracks = q.tracks.map { it.copy(layers = listOf(TrackLayer(label = "Sub"))) }) }
    private val bare = layered.copy(tracks = layered.tracks.map { it.copy(layers = emptyList()) })

    /** A volume, a layer, a hit: each one by its own word. */
    @Test
    fun undoNamesTheVolumeTheLayersTheRhythm() = assertEquals(
        listOf(tr("le volume"), tr("les couches"), tr("le rythme")),
        listOf(undoneWhat(volume(p, 1, 0.3f), p), undoneWhat(layered, bare), undoneWhat(p.copy(drums = p.drums.toggle(0, 0)), p)),
    )

    /** More than a volume on the strips: still the mix. */
    @Test
    fun control_aPanWithAVolumeIsTheMix() {
        val both = volume(p, 1, 0.3f).let { q -> q.copy(mixer = q.mixer.copy(channels = q.mixer.channels.mapIndexed { i, c -> if (i == 1) c.copy(pan = 0.4f) else c })) }
        assertEquals(tr("le mixage"), undoneWhat(both, p))
    }

    /** A pad's volume or its sound is not its rhythm. */
    @Test
    fun control_aPadsOwnSettingIsTheDrums() {
        val d = p.drums.copy(lanes = p.drums.lanes.mapIndexed { i, l -> if (i == 0) l.copy(pan = 0.5f) else l })
        assertEquals(tr("la batterie"), undoneWhat(p.copy(drums = d), p))
    }
}
