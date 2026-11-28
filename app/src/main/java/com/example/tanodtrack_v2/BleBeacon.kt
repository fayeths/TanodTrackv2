package com.example.tanodtrack_v2

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.content.Context
import android.os.ParcelUuid
import android.util.Log

class BleBeacon(private val context: Context) {

    private val adapter =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private var callback: AdvertiseCallback? = null

    companion object {
        // One UUID shared by every TanodTrack beacon; the scanner filters on this
        val SERVICE_UUID: ParcelUuid =
            ParcelUuid.fromString("0000A11C-0000-1000-8000-00805F9B34FB")
    }

    @SuppressLint("MissingPermission")
    fun start(checkpointId: String) {
        if (adapter == null || !adapter.isEnabled) {
            Log.e("Beacon", "Bluetooth is OFF or unavailable")
            return
        }
        val advertiser = adapter.bluetoothLeAdvertiser
        if (advertiser == null) {
            Log.e("Beacon", "This phone cannot advertise BLE")
            return
        }

        val settings = AdvertiseSettings.Builder()
            .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_BALANCED)
            .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_MEDIUM)
            .setConnectable(false)
            .build()

        val data = AdvertiseData.Builder()
            .setIncludeDeviceName(false)
            .addServiceUuid(SERVICE_UUID)
            .addServiceData(SERVICE_UUID, checkpointId.toByteArray(Charsets.UTF_8))
            .build()

        callback = object : AdvertiseCallback() {
            override fun onStartSuccess(settingsInEffect: AdvertiseSettings) {
                Log.d("Beacon", "Advertising started: $checkpointId")
            }

            override fun onStartFailure(errorCode: Int) {
                Log.e("Beacon", "Failed: $errorCode")
            }
        }

        Log.d("Beacon", "start() called for $checkpointId")
        advertiser.startAdvertising(settings, data, callback)
    }

    @SuppressLint("MissingPermission")
    fun stop() {
        callback?.let { adapter?.bluetoothLeAdvertiser?.stopAdvertising(it) }
        Log.d("Beacon", "Advertising stopped")
    }
}