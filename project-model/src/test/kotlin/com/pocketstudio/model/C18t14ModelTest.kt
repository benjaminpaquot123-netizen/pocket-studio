package com.pocketstudio.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Lot C18T-14 (C18-remix-25): the shelf's file says why it wrote nothing, and stays sound meanwhile. */
class C18t14ModelTest {
    @get:Rule val tmp = TemporaryFolder()

    @Test
    fun aRefusedSaveSaysWhyAndTheNextGoodOneForgetsIt() {
        val dir = tmp.newFolder("shelf")
        val file = CutShelfFile(dir)
        assertNull(file.refusal)
        // The temporary file is a folder that is not empty: nothing can be written.
        val inTheWay = File(dir, "index.json.tmp/x").apply { mkdirs() }
        assertFalse(file.save(CutShelf()))
        assertEquals(SaveRefusal.Refused, file.refusal)
        assertEquals("what is on the phone is sound", ShelfHealth.Sound, file.health)
        inTheWay.parentFile!!.deleteRecursively()
        assertTrue(file.save(CutShelf()))
        assertNull(file.refusal)
    }
}
