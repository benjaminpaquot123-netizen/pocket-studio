package com.pocketstudio.app.export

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
}
