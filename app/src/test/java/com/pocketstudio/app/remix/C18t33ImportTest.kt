package com.pocketstudio.app.remix

import android.net.ConnectivityManager
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.ui.PocketStudioTheme
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

/** Remix (search round 18, lot C18T-33): the model's question without any network. */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp-xxhdpi")
class C18t33ImportTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun withoutAnyNetworkTheModelsQuestionNeverSaysWifi() {
        val cm = ApplicationProvider.getApplicationContext<android.app.Application>().getSystemService(ConnectivityManager::class.java)
        shadowOf(cm).setActiveNetworkInfo(null)
        assertNull("the phone has no network at all", cm.activeNetwork)
        compose.setContent {
            PocketStudioTheme { RemixScreen(RemixUi(false, SeparationState.Idle, emptyList(), home = true), RemixActions()) }
        }
        compose.onNodeWithTag("remix_pick").performClick()
        compose.onNodeWithTag("remix_model_ask").assertExists()
        compose.onNode(hasAnyAncestor(hasTestTag("remix_model_ask")) and hasText("Tu es en Wi-Fi.")).assertDoesNotExist()
    }
}
