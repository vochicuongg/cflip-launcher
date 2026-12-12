package com.cuong.cflip.cover

import android.bluetooth.BluetoothManager
import android.content.Context
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.nfc.NfcAdapter
import android.provider.Settings

/**
 * Read-only snapshot of radio / connectivity toggles shown on the cover panel.
 * Moved verbatim from CoverControlCenterManager.buildPanel; behaviour unchanged.
 * Every read fails closed (false) so a tile simply stays dark on error.
 */
object RadioStates {
    /** Value of the hidden WifiManager.getWifiApState() meaning "AP enabled". */
    private const val WIFI_AP_STATE_ENABLED = 13

    fun wifiOn(ctx: Context): Boolean = runCatching {
        ctx.getSystemService(WifiManager::class.java)?.isWifiEnabled == true
    }.getOrDefault(false)

    fun bluetoothOn(ctx: Context): Boolean = runCatching {
        ctx.getSystemService(BluetoothManager::class.java)?.adapter?.isEnabled == true
    }.getOrDefault(false)

    fun nfcOn(ctx: Context): Boolean = runCatching {
        NfcAdapter.getDefaultAdapter(ctx)?.isEnabled == true
    }.getOrDefault(false)

    fun mobileDataOn(ctx: Context): Boolean = globalFlagOn(ctx, "mobile_data")

    fun airplaneOn(ctx: Context): Boolean = globalFlagOn(ctx, "airplane_mode_on")

    fun locationOn(ctx: Context): Boolean = runCatching {
        ctx.getSystemService(LocationManager::class.java)?.isLocationEnabled == true
    }.getOrDefault(false)

    /** Hidden API via reflection; if the platform blocks it the tile stays dark. */
    fun hotspotOn(ctx: Context): Boolean = runCatching {
        val wm = ctx.getSystemService(WifiManager::class.java)
        wm != null &&
            (wm.javaClass.getMethod("getWifiApState").invoke(wm) as? Int) == WIFI_AP_STATE_ENABLED
    }.getOrDefault(false)

    private fun globalFlagOn(ctx: Context, key: String): Boolean = runCatching {
        Settings.Global.getInt(ctx.contentResolver, key, 0) == 1
    }.getOrDefault(false)
}
