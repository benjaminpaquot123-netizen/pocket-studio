package com.pocketstudio.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import org.junit.Assert.assertEquals
import org.junit.Test

/** Tour 11, MISC-21: « Le bouton Plus a le même signe partout (⋮). » The space's tab wears the top bar's ⋮. */
class Tour11PlusSignTest {
    @Test
    fun thePlusSpaceWearsTheTopBarsMoreSign() {
        assertEquals(Icons.Filled.MoreVert, Space.Plus.icon)
    }
}
