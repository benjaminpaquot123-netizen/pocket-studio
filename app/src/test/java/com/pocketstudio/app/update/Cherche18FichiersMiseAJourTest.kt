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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowToast

/** CHERCHE-18, zone « fichiers »: what the update says once Android answered, red on the frozen code. */
@RunWith(RobolectricTestRunner::class)
class Cherche18FichiersMiseAJourTest {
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
}
