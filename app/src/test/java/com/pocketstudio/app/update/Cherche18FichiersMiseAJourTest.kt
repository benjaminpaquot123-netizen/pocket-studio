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
import org.junit.Assert.assertNull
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
        assertNull(ShadowToast.getTextOfLatestToast())
    }

    /** A refusal of Android with no words of its own: never « null » on the screen. */
    @Test
    fun aFailureWithoutWordsNeverSaysNull() {
        InstallResultReceiver().onReceive(app, Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE_STORAGE))
        val said = ShadowToast.getTextOfLatestToast()
        assertNotNull(said)
        assertFalse(said, said.contains("null"))
    }

    /** The app left during the download, notifications refused: the update is ready and nothing ever says it. */
    @Test
    fun anUpdateReadyWithNotificationsRefusedIsStillSaid() {
        InstallResultReceiver.foreground = { false }
        InstallResultReceiver().onReceive(
            app,
            Intent().putExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_PENDING_USER_ACTION)
                .putExtra(Intent.EXTRA_INTENT, Intent("android.content.pm.action.CONFIRM_INSTALL")),
        )
        assertNotNull(ShadowToast.getTextOfLatestToast())
    }
}
