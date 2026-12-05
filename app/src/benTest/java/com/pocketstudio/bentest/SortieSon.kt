package com.pocketstudio.bentest

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import com.pocketstudio.app.report.AudioRoute

/**
 * Where the music goes while the robot measures through the phone's speaker and microphone (the round trip, the
 * microphone listening). In a car (Bluetooth, Android Auto) or on a headset the speaker is silent: nothing can be
 * measured there, and that is never a fault of the app.
 */
object SortieSon {
    /** What every such reason starts with (the report counts them apart). */
    const val AILLEURS = "pas mesurable ici"
    const val VOITURE = "$AILLEURS : le son passe par la voiture"
    const val CASQUE = "$AILLEURS : le son passe par un casque"

    private val SPEAKER = setOf(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER, AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE)
    private val PHONE = SPEAKER + setOf(AudioDeviceInfo.TYPE_BUILTIN_EARPIECE, AudioDeviceInfo.TYPE_TELEPHONY)
    private val HEADSET = setOf(
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_HEARING_AID,
    )
    private val WIRELESS = setOf(
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP, AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER, AudioDeviceInfo.TYPE_BLE_BROADCAST, AudioDeviceInfo.TYPE_BUS,
    )

    private val BLUETOOTH = WIRELESS - AudioDeviceInfo.TYPE_BUS

    /**
     * Why nothing can be measured, or null when the phone's own speaker plays. [routed]: the outputs
     * (AudioDeviceInfo.TYPE_*) music goes to, empty when Android would not say; [connected]: every output plugged in.
     */
    fun raison(routed: List<Int>, connected: List<Int>, bluetoothPlays: Boolean = true): String? = ailleurs(routed, connected, bluetoothPlays)?.first

    /** [raison] with the output (AudioDeviceInfo.TYPE_*) that takes the music, to name it. [bluetoothPlays]: read only when [routed] is empty. */
    fun ailleurs(routed: List<Int>, connected: List<Int>, bluetoothPlays: Boolean = true): Pair<String, Int>? {
        if (routed.isNotEmpty()) {
            // Android says where music goes: the speaker among them is measured, whatever else is paired.
            if (routed.any { it in SPEAKER }) return null
            routed.firstOrNull { it in HEADSET }?.let { return CASQUE to it }
            return routed.firstOrNull { it !in PHONE }?.let { VOITURE to it }
        }
        // Android would not say (before Android 13): a plugged wireless output or a headset takes the music.
        // A Bluetooth output that is paired but does not carry the music leaves the speaker playing.
        connected.firstOrNull { it in WIRELESS && (bluetoothPlays || it !in BLUETOOTH) }?.let { return VOITURE to it }
        return connected.firstOrNull { it in HEADSET }?.let { CASQUE to it }
    }

    /** [raison] on this phone now, with the output's name; null when the speaker plays or nothing can be read. */
    fun lire(context: Context): String? = runCatching {
        val audio = context.getSystemService(AudioManager::class.java) ?: return@runCatching null
        val music = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
        val routed = if (Build.VERSION.SDK_INT >= 33) audio.getAudioDevicesForAttributes(music).map { it.type } else emptyList()
        val connected = audio.getDevices(AudioManager.GET_DEVICES_OUTPUTS).map { it.type }
        @Suppress("DEPRECATION")
        val plays = Build.VERSION.SDK_INT >= 33 || audio.isBluetoothA2dpOn || audio.isBluetoothScoOn
        ailleurs(routed, connected, plays)?.let { (why, type) -> "$why (sortie : ${AudioRoute.typeName(type)})" }
    }.getOrNull()
}
