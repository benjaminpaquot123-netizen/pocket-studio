package com.pocketstudio.app.ui

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.only
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import com.pocketstudio.model.i18n.tr
import com.pocketstudio.ui.ScaledAlertDialog
import kotlinx.coroutines.flow.first

// What the shell asks of the phone: the microphone, a link, the keyboard. Out of AppRoot.kt (lot decoupe-approot).

/** F01, SEA-83: the studio's fields; Retour while one has the focus (the keyboard up) only lets it go. */
@Composable
internal fun typingBack(): Modifier {
    var typing by remember { mutableStateOf(false) }
    val parking = remember { androidx.compose.ui.focus.FocusRequester() }
    val keyboard = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    // Registered after the studio's own Retour (home, the tutorial's panel, the Guide): it goes first. The focus is parked
    // on the studio itself (cleared, the window would hand it back to the first field out of touch mode).
    androidx.activity.compose.BackHandler(enabled = typing) { keyboard?.hide(); runCatching { parking.requestFocus() } }
    return Modifier.onFocusChanged { typing = it.hasFocus && !it.isFocused }.focusRequester(parking).focusTarget()
}

internal tailrec fun android.content.Context.findActivity(): androidx.activity.ComponentActivity? = when (this) {
    is androidx.activity.ComponentActivity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal val MIC_REFUSED: String get() = tr("Le micro est refusé : autorise-le dans les réglages de l'appareil (Autorisations › Micro), puis réessaie.")

/** The microphone refused on the Live page: why nothing records, and the way to allow it (Android may ask no more). */
@Composable
internal fun MicRefusedDialog(close: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    ScaledAlertDialog(
        onDismissRequest = close,
        text = { Text(MIC_REFUSED) },
        confirmButton = {
            TextButton(onClick = {
                close()
                runCatching {
                    context.startActivity(
                        Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                    )
                }
            }, modifier = Modifier.testTag("permission_settings")) { Text(tr("Ouvrir les réglages")) }
        },
        dismissButton = { TextButton(onClick = close) { Text(tr("Plus tard")) } },
    )
}

internal fun hasMic(context: Context) =
    ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

internal fun openUri(context: Context, uri: Uri) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, tr("Aucun navigateur pour ouvrir GitHub"), Toast.LENGTH_LONG).show()
    }
}
