package com.example.data.local

import android.content.Context
import androidx.core.content.edit
import com.example.data.model.DeliveryArea

data class SavedCustomerInfo(
    val name: String = "",
    val phone: String = "",
    val deliveryArea: DeliveryArea? = null,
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
    private const val KEY_ADMIN_ALERTS_ENABLED = "admin_bg_alerts_enabled"
    private const val KEY_LAST_SEEN_ORDER_MS = "admin_last_seen_order_ms"
    private const val KEY_LAST_SEEN_THREAD_MS = "admin_last_seen_thread_ms"
    private const val KEY_LAST_SEEN_STORE_NOTICE_ID = "last_seen_store_notice_id"
    private const val KEY_DISMISSED_UPDATE_VERSION = "dismissed_update_version_code"

    /**
     * Version code of the app update the customer dismissed with the cross
     * button. The update dialog is not shown again for this version (a newer
     * version still prompts). -1 when nothing was dismissed.
     */
    fun getDismissedUpdateVersionCode(context: Context): Long {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_DISMISSED_UPDATE_VERSION, -1L)
    }

    fun setDismissedUpdateVersionCode(context: Context, versionCode: Long) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putLong(KEY_DISMISSED_UPDATE_VERSION, versionCode) }
    }

    fun isPendingAdminLogin(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_PENDING_ADMIN, false)
    }

    fun setPendingAdminLogin(context: Context, pending: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(KEY_PENDING_ADMIN, pending) }
    }

    fun setAdminAlertsEnabled(context: Context, enabled: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putBoolean(KEY_ADMIN_ALERTS_ENABLED, enabled) }
    }

    fun isAdminAlertsEnabled(context: Context): Boolean {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ADMIN_ALERTS_ENABLED, false)
    }

    fun getLastSeenOrderMs(context: Context): Long {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_LAST_SEEN_ORDER_MS, 0L)
    }

    fun setLastSeenOrderMs(context: Context, tsMs: Long) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putLong(KEY_LAST_SEEN_ORDER_MS, tsMs) }
    }

    fun getLastSeenThreadMs(context: Context): Long {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_LAST_SEEN_THREAD_MS, 0L)
    }

    fun setLastSeenThreadMs(context: Context, tsMs: Long) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putLong(KEY_LAST_SEEN_THREAD_MS, tsMs) }
    }

    fun getLastSeenStoreNoticeId(context: Context): String {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_SEEN_STORE_NOTICE_ID, "").orEmpty()
    }

    fun setLastSeenStoreNoticeId(context: Context, noticeId: String) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit { putString(KEY_LAST_SEEN_STORE_NOTICE_ID, noticeId) }
    }

    fun load(context: Context): SavedCustomerInfo {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawArea = prefs.getString(KEY_AREA, "").orEmpty()
        val area = if (rawArea.isBlank()) null else DeliveryArea.fromTitle(rawArea)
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
            if (info.deliveryArea != null) {
                putString(KEY_AREA, info.deliveryArea.title)
            } else {
                remove(KEY_AREA)
            }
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
