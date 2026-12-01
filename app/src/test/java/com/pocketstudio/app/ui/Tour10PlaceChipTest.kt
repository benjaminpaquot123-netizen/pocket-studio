package com.pocketstudio.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.pocketstudio.ui.ChipRow
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Tour 10, lot T10-PLACE, mo6/mo7: « Une rangée de puces coupée montre qu'il en reste d'autres. » */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class Tour10PlaceChipTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun aCutRowShowsMoreToTheSide() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(300.dp)) {
                    ChipRow(count = 12, selected = 0) { Text("Puce numéro $it") }
                }
            }
        }
        compose.onNodeWithTag("chip_row_more", useUnmergedTree = true).assertExists()
    }

    @Test
    fun aRowThatFitsShowsNoHint() {
        compose.setContent {
            PocketStudioTheme {
                Box(Modifier.width(300.dp)) {
                    ChipRow(count = 2, selected = 0) { Text("A$it") }
                }
            }
        }
        compose.onNodeWithTag("chip_row_more", useUnmergedTree = true).assertDoesNotExist()
    }
}
