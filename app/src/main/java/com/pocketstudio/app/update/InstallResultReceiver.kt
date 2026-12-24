package com.pocketstudio.app.update

import com.pocketstudio.model.i18n.tr
import android.Manifest
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.annotation.VisibleForTesting
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.pocketstudio.app.R

/**
 * Receives the installer status; shows the system confirmation screen when needed. The app no
 * longer on screen (the download went on while it was elsewhere), Android does not let it open
 * that screen: a notification « Mise à jour prête » opens it with a touch instead, and the app says it and opens it
 * itself when the user is back in it (C18-fichiers-09: notifications refused, nothing said it).
 */
class InstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)
        // The answer given (from the notification): nothing waits any more.
        if (status != PackageInstaller.STATUS_PENDING_USER_ACTION) waiting = null
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = intent.getParcelableExtra<Intent>(Intent.EXTRA_INTENT) ?: return
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                val opened = foreground(context) && runCatching { context.startActivity(confirm) }.isSuccess
                if (!opened) {
                    openOnTheWayBack(context, confirm)
                    notifyReady(context, confirm)
                }
            }
            PackageInstaller.STATUS_SUCCESS -> Log.i("PocketStudio", "update installed")
            else -> {
                val message = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE)
                Log.w("PocketStudio", "update failed: $status $message")
                Toast.makeText(context, saidOf(status), Toast.LENGTH_LONG).show()
            }
        }
    }

    /** [confirm] opened, and said, as soon as a screen of the app is in front again; once. */
    private fun openOnTheWayBack(context: Context, confirm: Intent) {
        val app = context.applicationContext as? Application ?: return
        val watching = waiting != null
        waiting = confirm
        if (watching) return
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) {
                app.unregisterActivityLifecycleCallbacks(this)
                val ready = waiting ?: return
                waiting = null
                Toast.makeText(app, tr("Une mise à jour téléchargée attend ta confirmation"), Toast.LENGTH_LONG).show()
                if (runCatching { activity.startActivity(ready) }.isSuccess) app.getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        })
    }

    private fun notifyReady(context: Context, confirm: Intent) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w("PocketStudio", "update ready, no notification allowed")
            return
        }
        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, tr("Mises à jour"), NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = tr("Une mise à jour téléchargée attend ta confirmation")
            },
        )
        val open = PendingIntent.getActivity(
            context, 0, confirm, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        manager.notify(
            NOTIFICATION_ID,
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("BenStudio")
                .setContentText(tr("Mise à jour prête : touche pour l'installer."))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build(),
        )
    }

    companion object {
        private const val CHANNEL_ID = "updates"
        private const val NOTIFICATION_ID = 13

        /** Android's confirmation screen it did not let the app open, until the user is back. Main thread. */
        private var waiting: Intent? = null

        /** C18-fichiers-07, 08: what the installer's [status] means and what to do; Android's own words stay in the log. */
        internal fun saidOf(status: Int): String = when (status) {
            PackageInstaller.STATUS_FAILURE_ABORTED -> tr("Mise à jour annulée.")
            PackageInstaller.STATUS_FAILURE_STORAGE -> tr("Pas assez de place pour la mise à jour : libère de la place sur ton téléphone, puis réessaie.")
            PackageInstaller.STATUS_FAILURE_BLOCKED -> tr("Ton téléphone a bloqué la mise à jour : autorise BenStudio à installer des applis dans ses réglages, puis réessaie.")
            PackageInstaller.STATUS_FAILURE_CONFLICT, PackageInstaller.STATUS_FAILURE_INCOMPATIBLE ->
                tr("Cette mise à jour ne va pas avec ton téléphone ou avec ta version de BenStudio : garde ta version, elle marche toujours.")
            else -> tr("La mise à jour ne s'est pas installée : vérifie ta connexion, puis réessaie.")
        }

        /** Whether the app is on screen (it may then open the confirmation itself). Tests replace it. */
        @VisibleForTesting
        internal var foreground: (Context) -> Boolean = {
            val info = ActivityManager.RunningAppProcessInfo()
            ActivityManager.getMyMemoryState(info)
            info.importance <= ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND
        }
    }
}
