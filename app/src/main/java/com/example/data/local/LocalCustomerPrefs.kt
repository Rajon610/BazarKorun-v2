package com.example.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.data.model.DeliveryArea

data class SavedCustomerInfo(
    val name: String = "",
    val phone: String = "",
    val deliveryArea: DeliveryArea = DeliveryArea.POLLI_BIDYUT,
    val addressNote: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAddress: String = ""
) {
    val hasSavedDetails: Boolean
        get() = name.isNotBlank() || phone.isNotBlank() || addressNote.isNotBlank() ||
            (latitude != null && longitude != null)
}

object LocalCustomerPrefs {
    private const val PREFS_NAME = "bazar_korun_customer_info"
    private const val KEY_NAME = "customer_name"
    private const val KEY_PHONE = "customer_phone"
    private const val KEY_AREA = "delivery_area"
    private const val KEY_ADDRESS = "address_note"
    private const val KEY_LAT = "gps_lat"
    private const val KEY_LNG = "gps_lng"
    private const val KEY_LOC_ADDR = "gps_address"
    private const val KEY_PENDING_ADMIN = "pending_admin_login"

    fun isPendingAdminLogin(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PENDING_ADMIN, false)
    }

    fun setPendingAdminLogin(context: Context, pending: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(KEY_PENDING_ADMIN, pending) }
    }

    fun load(context: Context): SavedCustomerInfo {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawArea = prefs.getString(KEY_AREA, "").orEmpty()
        val area = if (rawArea.isBlank()) DeliveryArea.POLLI_BIDYUT else DeliveryArea.fromTitle(rawArea)
        val latRaw = prefs.getString(KEY_LAT, null)?.toDoubleOrNull()
        val lngRaw = prefs.getString(KEY_LNG, null)?.toDoubleOrNull()
        return SavedCustomerInfo(
            name = prefs.getString(KEY_NAME, "").orEmpty(),
            phone = prefs.getString(KEY_PHONE, "").orEmpty(),
            deliveryArea = area,
            addressNote = prefs.getString(KEY_ADDRESS, "").orEmpty(),
            latitude = latRaw,
            longitude = lngRaw,
            locationAddress = prefs.getString(KEY_LOC_ADDR, "").orEmpty()
        )
    }

    fun save(context: Context, info: SavedCustomerInfo) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            putString(KEY_NAME, info.name.trim().take(60))
            putString(KEY_PHONE, info.phone.trim().take(20))
            putString(KEY_AREA, info.deliveryArea.title)
            putString(KEY_ADDRESS, info.addressNote.trim().take(200))
            if (info.latitude != null && info.longitude != null) {
                putString(KEY_LAT, info.latitude.toString())
                putString(KEY_LNG, info.longitude.toString())
                putString(KEY_LOC_ADDR, info.locationAddress.trim().take(300))
            } else {
                remove(KEY_LAT)
                remove(KEY_LNG)
                remove(KEY_LOC_ADDR)
            }
        }
    }

    fun clear(context: Context) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit {
            remove(KEY_NAME)
            remove(KEY_PHONE)
            remove(KEY_AREA)
            remove(KEY_ADDRESS)
            remove(KEY_LAT)
            remove(KEY_LNG)
            remove(KEY_LOC_ADDR)
        }
    }
}
