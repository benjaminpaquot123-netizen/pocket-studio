package com.pocketstudio.bentest

import android.media.AudioDeviceInfo

/**
 * Where the music goes while the robot measures through the phone's speaker and microphone (the round trip, the
 * microphone listening). In a car (Bluetooth, Android Auto) or on a headset the speaker is silent: nothing can be
 * measured there, and that is never a fault of the app.
 */
object SortieSon {
    const val VOITURE = "pas mesurable ici : le son passe par la voiture"
    const val CASQUE = "pas mesurable ici : le son passe par un casque"

    /**
     * Why nothing can be measured, or null when the phone's own speaker plays. [routed]: the outputs
     * (AudioDeviceInfo.TYPE_*) music goes to, empty when Android would not say; [connected]: every output plugged in.
     */
    fun raison(routed: List<Int>, connected: List<Int>): String? = null
}
