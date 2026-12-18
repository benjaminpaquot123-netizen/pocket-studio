package com.pocketstudio.app.export

import com.pocketstudio.engine.OfflineExport
import com.pocketstudio.model.PadSample
import com.pocketstudio.model.StarterWizard
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * REV-85: « La durée annoncée est celle de l'export. » The assistant's « environ 2 min 40 » is
 * [StarterWizard.songSeconds]; the export renders [ExportSpan.songFrames] of the song it builds.
 */
class L20AnnouncedLengthTest {
    @Test
    fun theAnnouncedLengthIsTheExportedSongsLength() {
        for (base in StarterWizard.STYLES) for ((short, medium) in listOf(false to false, false to true, true to false)) {
            val style = base.copy(short = short, medium = medium)
            val lines = style.lines.associate { it.role to null as PadSample? }
            val p = StarterWizard.build(style, lines, null, emptyMap())
            val plan = StarterWizard.planFor(style, lines.keys, emptySet(), acid = false)
            val exported = ExportSpan.songFrames(p).toDouble() / OfflineExport.SAMPLE_RATE
            assertEquals("${style.name} short=$short medium=$medium", StarterWizard.songSeconds(style, plan), exported, 0.01)
        }
    }
}
