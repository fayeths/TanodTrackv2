package com.example.tanodtrack_v2

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.BluetoothLeScanner
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.util.Log

class BleScanner(context: Context) {

    private val adapter =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private var scanner: BluetoothLeScanner? = null
    private var scanCallback: ScanCallback? = null

    // checkpointId -> time of last ACCEPTED check-in (for the cooldown)
    private val lastAccepted = mutableMapOf<String, Long>()

    /**
     * Returns true if scanning started, false if it could not (e.g. Bluetooth is off).
     *
     * onResult is called for every beacon packet seen:
     * (checkpointId, rssi, accepted)
     * accepted = true only if the signal is strong enough AND not in cooldown
     */
    @SuppressLint("MissingPermission")
    fun start(
        rssiThreshold: Int = -85,
        cooldownMs: Long = 60_000,
        onResult: (checkpointId: String, rssi: Int, accepted: Boolean) -> Unit
    ): Boolean {
        if (adapter == null || !adapter.isEnabled) {
            Log.e("Scanner", "Bluetooth is OFF or unavailable")
            return false
        }
        val bleScanner = adapter.bluetoothLeScanner
        if (bleScanner == null) {
            Log.e("Scanner", "BLE scanner unavailable")
            return false
        }
        if (scanCallback != null) return true // already scanning

        val filters = listOf(
            ScanFilter.Builder().setServiceUuid(BleBeacon.SERVICE_UUID).build()
        )
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        scanCallback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                val bytes = result.scanRecord?.getServiceData(BleBeacon.SERVICE_UUID) ?: return
                val checkpointId = String(bytes, Charsets.UTF_8)
                val rssi = result.rssi

                val now = System.currentTimeMillis()
                val last = lastAccepted[checkpointId] ?: 0L
                val strongEnough = rssi >= rssiThreshold
                val offCooldown = now - last >= cooldownMs
                val accepted = strongEnough && offCooldown

                if (accepted) lastAccepted[checkpointId] = now
                Log.d("Scanner", "$checkpointId rssi=$rssi accepted=$accepted")
                onResult(checkpointId, rssi, accepted)
            }

            override fun onScanFailed(errorCode: Int) {
                Log.e("Scanner", "Scan failed: $errorCode")
            }
        }

        scanner = bleScanner
        bleScanner.startScan(filters, settings, scanCallback)
        Log.d("Scanner", "Scanning started")
        return true
    }

    @SuppressLint("MissingPermission")
    fun stop() {
        scanCallback?.let { scanner?.stopScan(it) }
        scanCallback = null
        lastAccepted.clear() // stopping the scan resets the cooldown
        Log.d("Scanner", "Scanning stopped")
    }
}