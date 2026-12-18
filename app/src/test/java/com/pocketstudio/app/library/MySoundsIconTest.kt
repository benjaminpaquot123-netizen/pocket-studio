package com.pocketstudio.app.library

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Remix audit 1215, X8: « « Mes sons » porte une icône de dossier, pas une silhouette de personne. » The user's own
 * sounds are a folder like the others, not a contact card.
 */
@RunWith(RobolectricTestRunner::class)
class MySoundsIconTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun mySoundsIsAFolderNotAPerson() {
        var icon: ImageVector? = null
        compose.setContent { icon = shelfLook(MINE).first }
        compose.waitForIdle()
        assertNotEquals("not a person's silhouette", Icons.Filled.Person, icon)
        assertEquals("a folder", Icons.Filled.Folder, icon)
    }
}
