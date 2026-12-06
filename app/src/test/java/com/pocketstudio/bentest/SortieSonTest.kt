package com.pocketstudio.bentest

import android.media.AudioDeviceInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** FABLE-PADS-V20, 4: when the car or a headset plays, the speaker-to-microphone measures say so instead of failing. */
class SortieSonTest {
    private val speaker = AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
    private val earpiece = AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
    private val a2dp = AudioDeviceInfo.TYPE_BLUETOOTH_A2DP

    @Test
    fun thePhonesOwnSpeakerIsMeasured() {
        assertNull(SortieSon.raison(listOf(speaker), listOf(earpiece, speaker)))
        assertNull("Bluetooth is paired, but the music still goes to the speaker", SortieSon.raison(listOf(speaker), listOf(earpiece, speaker, a2dp)))
        assertNull("nothing known: measure as before", SortieSon.raison(emptyList(), emptyList()))
        assertNull(SortieSon.raison(emptyList(), listOf(earpiece, speaker)))
    }

    @Test
    fun theCarIsNamedWhateverTheWayItIsPlugged() {
        val car = listOf(
            a2dp, AudioDeviceInfo.TYPE_BLUETOOTH_SCO, AudioDeviceInfo.TYPE_BLE_HEADSET, AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_BLE_BROADCAST, AudioDeviceInfo.TYPE_BUS, AudioDeviceInfo.TYPE_REMOTE_SUBMIX,
            AudioDeviceInfo.TYPE_USB_DEVICE, AudioDeviceInfo.TYPE_USB_ACCESSORY, AudioDeviceInfo.TYPE_HDMI,
        )
        for (type in car) assertEquals("type $type", SortieSon.VOITURE, SortieSon.raison(listOf(type), listOf(earpiece, speaker, type)))
    }

    @Test
    fun anOlderAndroidThatDoesNotSayWhereMusicGoesStillSeesTheCar() {
        // Before Android 13 only the plugged outputs are known: a connected Bluetooth output takes the music.
        assertEquals(SortieSon.VOITURE, SortieSon.raison(emptyList(), listOf(earpiece, speaker, a2dp)))
        assertEquals(SortieSon.CASQUE, SortieSon.raison(emptyList(), listOf(earpiece, speaker, AudioDeviceInfo.TYPE_WIRED_HEADSET)))
    }

    @Test
    fun aHeadsetIsNamedToo() {
        for (type in listOf(AudioDeviceInfo.TYPE_WIRED_HEADPHONES, AudioDeviceInfo.TYPE_WIRED_HEADSET, AudioDeviceInfo.TYPE_USB_HEADSET)) {
            assertEquals("type $type", SortieSon.CASQUE, SortieSon.raison(listOf(type), listOf(earpiece, speaker, type)))
        }
    }

    /** Review: before Android 13, a Bluetooth device that is paired but does not carry the music leaves the speaker measured. */
    @Test
    fun anOlderAndroidWithBluetoothPairedButSilentStillMeasuresTheSpeaker() {
        assertNull(SortieSon.raison(emptyList(), listOf(earpiece, speaker, a2dp), bluetoothPlays = false))
        assertNull(SortieSon.raison(emptyList(), listOf(earpiece, speaker, AudioDeviceInfo.TYPE_BLUETOOTH_SCO), bluetoothPlays = false))
        assertEquals("a car on a wire is no Bluetooth", SortieSon.VOITURE, SortieSon.raison(emptyList(), listOf(speaker, AudioDeviceInfo.TYPE_BUS), bluetoothPlays = false))
        assertEquals("Android 13 says where music goes: that wins", SortieSon.VOITURE, SortieSon.raison(listOf(a2dp), listOf(speaker, a2dp), bluetoothPlays = false))
    }
}
