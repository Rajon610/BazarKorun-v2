package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.activity.result.IntentSenderRequest
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.LocationSettingsRequest
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class CapturedLocation(
    val latitude: Double,
    val longitude: Double,
    val addressText: String
)

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    fun isLocationServiceEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return false
        return LocationManagerCompat.isLocationEnabled(manager)
    }

    /**
     * Checks Play Services location settings and returns an [IntentSenderRequest] when
     * system GPS needs to be enabled via Android's native turn-on confirmation prompt.
     */
    suspend fun resolveGpsSettings(context: Context): IntentSenderRequest? {
        return try {
            val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000L).build()
            val settingsRequest = LocationSettingsRequest.Builder()
                .addLocationRequest(request)
                .setAlwaysShow(true)
                .build()
            LocationServices.getSettingsClient(context.applicationContext)
                .checkLocationSettings(settingsRequest)
                .await()
            null
        } catch (e: CancellationException) {
            throw e
        } catch (e: ResolvableApiException) {
            IntentSenderRequest.Builder(e.resolution.intentSender).build()
        } catch (_: Exception) {
            null
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentLocation(context: Context): Result<CapturedLocation> {
        if (!hasLocationPermission(context)) {
            return Result.failure(IllegalStateException("বর্তমান লোকেশন নিতে লোকেশন পারমিশন দিন"))
        }
        if (!isLocationServiceEnabled(context)) {
            return Result.failure(IllegalStateException("দয়া করে ফোনের লোকেশন (GPS) চালু করে আবার চেষ্টা করুন"))
        }

        return try {
            val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)
            val cts = CancellationTokenSource()
            val location: Location? = try {
                client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token).await()
            } catch (e: CancellationException) {
                cts.cancel()
                throw e
            } catch (_: Exception) {
                null
            } ?: try {
                val balancedCts = CancellationTokenSource()
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, balancedCts.token).await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            } ?: try {
                client.lastLocation.await()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }

            if (location == null) {
                return Result.failure(IllegalStateException("বর্তমান GPS লোকেশন পাওয়া যায়নি, কিছুক্ষণ পর আবার চেষ্টা করুন"))
            }

            val resolvedAddress = reverseGeocodeAddress(context, location.latitude, location.longitude)
                .ifBlank {
                    String.format(Locale.US, "GPS: %.5f, %.5f", location.latitude, location.longitude)
                }

            Result.success(
                CapturedLocation(
                    latitude = location.latitude,
                    longitude = location.longitude,
                    addressText = resolvedAddress.take(300)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.failure(IllegalStateException("লোকেশন পারমিশন পাওয়া যায়নি"))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(e.localizedMessage ?: "লোকেশন নিতে সমস্যা হয়েছে"))
        }
    }

    private suspend fun reverseGeocodeAddress(
        context: Context,
        latitude: Double,
        longitude: Double
    ): String {
        if (!Geocoder.isPresent()) return ""
        return withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context.applicationContext, Locale("bn", "BD"))
                val addresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(latitude, longitude, 1) { list ->
                            if (cont.isActive) cont.resume(list)
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1).orEmpty()
                }
                val first = addresses.firstOrNull() ?: return@withContext ""
                val parts = listOfNotNull(
                    first.featureName?.takeIf { it.isNotBlank() && !it.all(Char::isDigit) },
                    first.thoroughfare?.takeIf { it.isNotBlank() },
                    first.subLocality?.takeIf { it.isNotBlank() },
                    first.locality?.takeIf { it.isNotBlank() },
                    first.subAdminArea?.takeIf { it.isNotBlank() }
                ).distinct()
                if (parts.isNotEmpty()) {
                    parts.joinToString(", ")
                } else {
                    first.getAddressLine(0).orEmpty()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ""
            }
        }
    }
}
