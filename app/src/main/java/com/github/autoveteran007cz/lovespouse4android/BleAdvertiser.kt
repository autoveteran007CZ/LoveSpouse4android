package com.github.autoveteran007cz.lovespouse4android

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.bluetooth.le.AdvertiseCallback
import android.bluetooth.le.AdvertiseData
import android.bluetooth.le.AdvertiseSettings
import android.bluetooth.le.BluetoothLeAdvertiser
import android.content.Context
import android.os.ParcelUuid
import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder

class BleAdvertiser(private val context: Context) {
    
    companion object {
        private const val TAG = "BleAdvertiser"
        private const val COMPANY_ID = 0xFFF0
        private val MANUFACTURER_DATA_PREFIX = byteArrayOf(
            0x6D.toByte(), 0xB6.toByte(), 0x43.toByte(), 0xCE.toByte(),
            0x97.toByte(), 0xFE.toByte(), 0x42.toByte(), 0x7C.toByte()
        )
    }
    
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothLeAdvertiser: BluetoothLeAdvertiser? = null
    private var isAdvertising = false
    
    private val advertiseCallback = object : AdvertiseCallback() {
        override fun onStartSuccess(settingsInEffect: AdvertiseSettings?) {
            Log.d(TAG, "Advertising started successfully")
        }

        override fun onStartFailure(errorCode: Int) {
            Log.e(TAG, "Advertising failed with error code: $errorCode")
        }
    }
    
    init {
        val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
        bluetoothAdapter = bluetoothManager.adapter
        bluetoothLeAdvertiser = bluetoothAdapter?.bluetoothLeAdvertiser
    }
    
    fun startAdvertising(): Boolean {
        if (bluetoothAdapter == null || bluetoothLeAdvertiser == null) {
            Log.e(TAG, "Bluetooth not supported or not enabled")
            return false
        }
        
        isAdvertising = true
        return true
    }
    
    fun stopAdvertising() {
        bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback)
        isAdvertising = false
        Log.d(TAG, "Advertising stopped")
    }
    
    fun advertiseCommand(modeData: ByteArray, burstCount: Int = 10) {
        if (!isAdvertising) {
            Log.w(TAG, "Not advertising, command ignored")
            return
        }
        
        val manufacturerData = createManufacturerData(modeData)
        
        repeat(burstCount) {
            val settings = AdvertiseSettings.Builder()
                .setAdvertiseMode(AdvertiseSettings.ADVERTISE_MODE_LOW_LATENCY)
                .setConnectable(false)
                .setTimeout(0)
                .setTxPowerLevel(AdvertiseSettings.ADVERTISE_TX_POWER_HIGH)
                .build()
            
            val data = AdvertiseData.Builder()
                .setIncludeDeviceName(false)
                .addManufacturerData(COMPANY_ID, manufacturerData)
                .build()
            
            bluetoothLeAdvertiser?.stopAdvertising(advertiseCallback)
            bluetoothLeAdvertiser?.startAdvertising(settings, data, advertiseCallback)
            
            // Small delay between bursts
            Thread.sleep(10)
        }
        
        Log.d(TAG, "Advertised command with ${burstCount} bursts")
    }
    
    private fun createManufacturerData(modeData: ByteArray): ByteArray {
        val data = ByteArray(MANUFACTURER_DATA_PREFIX.size + modeData.size)
        System.arraycopy(MANUFACTURER_DATA_PREFIX, 0, data, 0, MANUFACTURER_DATA_PREFIX.size)
        System.arraycopy(modeData, 0, data, MANUFACTURER_DATA_PREFIX.size, modeData.size)
        return data
    }
    
    fun isAdvertising(): Boolean = isAdvertising
}
