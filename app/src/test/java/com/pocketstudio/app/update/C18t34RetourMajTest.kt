package com.pocketstudio.app.update

import android.app.Application
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.app.MainActivity
import com.pocketstudio.app.report.AppLog
import com.pocketstudio.app.settings.SettingsStore
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.File

/**
 * Lot C18T-34, C18-fichiers-09: the app left during the update's download, notifications refused. Android asks for the
 * confirmation while nobody looks; back in the app, it is said (a sentence or a toast) and Android's screen opens again.
 */
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h890dp", sdk = [34])
class C18t34RetourMajTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val foreground = InstallResultReceiver.foreground
    private var scenario: ActivityScenario<MainActivity>? = null

    @Before
    fun fresh() {
        for (dir in listOf("projects", "projects-trash", "stems")) File(app.filesDir, dir).deleteRecursively()
        app.getSharedPreferences("settings", 0).edit().putString("language", "fr").commit()
        SettingsStore.forgetForTests()
        AppLog.clear()
        ShadowToast.reset()
    }

    @After
    fun end() {
        InstallResultReceiver.foreground = foreground
        runCatching { scenario?.close() }
        com.pocketstudio.app.rhythm.ClosingSaves.awaitIdleBlocking(15_000)
        SettingsStore.forgetForTests()
    }

    @Test
    fun anUpdateReadyWhileAwayIsSaidOnTheWayBack() {
        val s = ActivityScenario.launch(MainActivity::class.java).also { scenario = it }
        assertTrue("the app never opened:\n${AppLog.dump(40)}", runCatching { compose.waitUntil(60_000) { AppLog.dump(200).contains("Premier plan") } }.isSuccess)
        s.moveToState(Lifecycle.State.CREATED)
        while (shadowOf(app).nextStartedActivity != null) Unit
        InstallResultReceiver.foreground = { false }
        InstallResultReceiver().onReceive(
            app,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_PENDING_USER_ACTION)
                .putExtra(Intent.EXTRA_INTENT, Intent(CONFIRM)),
        )
        assertTrue("the test's own hypothesis: no notification", shadowOf(app.getSystemService(NotificationManager::class.java)).allNotifications.isEmpty())
        ShadowToast.reset()  // Android shows no toast of an app in the background whose notifications are refused
        InstallResultReceiver.foreground = foreground
        s.moveToState(Lifecycle.State.RESUMED)
        var asked = false
        fun said(): Boolean {
            generateSequence { shadowOf(app).nextStartedActivity }.forEach { if (it.action == CONFIRM) asked = true }
            return ShadowToast.getTextOfLatestToast().orEmpty().contains("mise à jour", ignoreCase = true) ||
                compose.onAllNodes(hasText("mise à jour", substring = true, ignoreCase = true)).fetchSemanticsNodes(false).isNotEmpty()
        }
        val ok = runCatching { compose.waitUntil(8_000) { said() } }.isSuccess
        assertTrue("the test's own hypothesis: the screen can be read", compose.onAllNodes(hasText("", substring = true)).fetchSemanticsNodes(false).isNotEmpty())
        assertTrue("back in the app: no word of the update that waits", ok)
        assertTrue("back in the app: the confirmation is not opened again", asked)
    }

    /** The control: the app in front, Android's screen does open. */
    @Test
    fun controlAnUpdateReadyInFrontOpensTheConfirmation() {
        InstallResultReceiver.foreground = { true }
        InstallResultReceiver().onReceive(
            app,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_PENDING_USER_ACTION)
                .putExtra(Intent.EXTRA_INTENT, Intent(CONFIRM)),
        )
        assertTrue(generateSequence { shadowOf(app).nextStartedActivity }.any { it.action == CONFIRM })
    }

    private companion object {
        const val CONFIRM = "android.content.pm.action.CONFIRM_INSTALL"
    }
}
