package com.pocketstudio.app.update

import android.app.Application
import android.content.Intent
import android.content.pm.PackageInstaller
import androidx.test.core.app.ApplicationProvider
import com.pocketstudio.model.i18n.I18n
import com.pocketstudio.model.i18n.Lang
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/** Lot C18T-34, C18-fichiers-07 and 08: what the update says once Android answered. */
@RunWith(RobolectricTestRunner::class)
class C18t34MiseAJourTest {
    private val app: Application = ApplicationProvider.getApplicationContext()
    private val foreground = InstallResultReceiver.foreground
    private val lang = I18n.lang

    @Before fun fresh() { I18n.lang = Lang.FR; ShadowToast.reset() }
    @After fun back() { I18n.lang = lang; InstallResultReceiver.foreground = foreground }

    /** « Annuler » on Android's own confirmation screen is a choice, not a failure. */
    @Test
    fun cancellingTheInstallIsNotSaidAsAFailure() {
        InstallResultReceiver().onReceive(
            app,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_ABORTED)
                .putExtra(PackageInstaller.EXTRA_STATUS_MESSAGE, "INSTALL_FAILED_ABORTED: User rejected permissions"),
        )
        // Nothing, or a plain « annulée »: never an impossibility in Android's words.
        val said = ShadowToast.getTextOfLatestToast().orEmpty()
        assertFalse(said, "impossible" in said || "INSTALL_" in said)
    }

    /** A refusal of Android with no words of its own: never « null » on the screen. */
    @Test
    fun aFailureWithoutWordsNeverSaysNull() {
        InstallResultReceiver().onReceive(app, Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_STORAGE))
        val said = ShadowToast.getTextOfLatestToast()
        assertNotNull(said)
        assertFalse(said, said.contains("null"))
    }

    /** The usual failure: Android's own words for developers are not the user's. */
    @Test
    fun aFailureIsSaidInPlainWords() {
        InstallResultReceiver().onReceive(
            app,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_STORAGE)
                .putExtra(PackageInstaller.EXTRA_STATUS_MESSAGE, "INSTALL_FAILED_INSUFFICIENT_STORAGE: Failed to override installation location"),
        )
        val said = ShadowToast.getTextOfLatestToast()
        assertNotNull(said)
        assertFalse(said, "INSTALL_" in said || "override" in said)
    }

    /** Every failure Android knows (one it does not name yet too): no code, no « null », and what to do. */
    @Test
    fun everyFailureSaysWhatToDo() {
        val whatToDo = mapOf(
            PackageInstaller.STATUS_FAILURE to "réessaie",
            PackageInstaller.STATUS_FAILURE_BLOCKED to "autorise BenStudio",
            PackageInstaller.STATUS_FAILURE_INVALID to "réessaie",
            PackageInstaller.STATUS_FAILURE_CONFLICT to "garde ta version",
            PackageInstaller.STATUS_FAILURE_STORAGE to "libère de la place",
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE to "garde ta version",
            8 to "réessaie",  // STATUS_FAILURE_TIMEOUT (Android 14)
            99 to "réessaie",
        )
        for ((status, advice) in whatToDo) for (words in listOf(null, "INSTALL_FAILED_X: Failed")) {
            ShadowToast.reset()
            InstallResultReceiver().onReceive(
                app,
                Intent().putExtra(PackageInstaller.EXTRA_STATUS, status).putExtra(PackageInstaller.EXTRA_STATUS_MESSAGE, words),
            )
            val said = ShadowToast.getTextOfLatestToast().orEmpty()
            assertTrue("$status: « $said »", advice in said)
            assertFalse("$status: « $said »", "null" in said || "INSTALL_" in said || "Failed" in said)
        }
    }
}
