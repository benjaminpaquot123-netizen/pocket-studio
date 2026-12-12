package com.pocketstudio.app.export

import com.pocketstudio.app.rhythm.ExportFormat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Lot F09 (EXPORT 1): the defects' acceptance sentences, seen from the user. */
class F09ExportTest {

    /** DIALOG-65: « Quand je partage mon morceau, mon projet garde son nom » (the suggested name is not typed). */
    @Test
    fun sharingWithTheSuggestedNameKeepsTheProjectsName() {
        assertFalse(shareRenameOn(choice = null, typed = false))
        // A name typed renames a project the app named, unless the switch was turned off.
        assertTrue(shareRenameOn(choice = null, typed = true))
        assertFalse(shareRenameOn(choice = false, typed = true))
        assertTrue(shareRenameOn(choice = true, typed = false))
    }

    /** SEA-61: « Quand je partage depuis le haut, le fichier a le format réglé dans Mix » (FLAC included). */
    @Test
    fun sharingFromTheTopKeepsTheFormatSetInMix() {
        assertEquals(ExportFormat.Flac, shareFormat(picked = null, mixChosen = true, mixFormat = ExportFormat.Flac, saved = ExportFormat.Wav))
        assertEquals(ExportFormat.Wav, shareFormat(picked = null, mixChosen = true, mixFormat = ExportFormat.Wav, saved = ExportFormat.M4a))
        // Nothing picked in Mix: the sheet's last choice; a chip touched here wins.
        assertEquals(ExportFormat.M4a, shareFormat(picked = null, mixChosen = false, mixFormat = ExportFormat.Flac, saved = ExportFormat.M4a))
        assertEquals(ExportFormat.M4a, shareFormat(picked = ExportFormat.M4a, mixChosen = true, mixFormat = ExportFormat.Flac, saved = ExportFormat.Wav))
    }
}
