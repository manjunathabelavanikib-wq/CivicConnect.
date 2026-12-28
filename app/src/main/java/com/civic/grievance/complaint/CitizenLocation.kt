package com.civic.grievance.complaint

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.core.content.ContextCompat
import com.civic.grievance.i18n.LanguagePreferences
import com.civic.grievance.i18n.stringsFor
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class DetectedPlace(
    val latitude: Double,
    val longitude: Double,
    val address: String?
)

class CitizenLocation(
    private val context: Context
) {
    @SuppressLint("MissingPermission")
    suspend fun detect(): DetectedPlace {
        val strings = stringsFor(LanguagePreferences.getLanguage(context))
        val location = fetchCurrentLocation(
            permissionMessage = strings.locationPermissionRequired,
            unavailableMessage = strings.locationUnavailableTryAgain
        )
        val address = geocode(location.latitude, location.longitude)?.getAddressLine(0)
        return DetectedPlace(location.latitude, location.longitude, address)
    }

    @SuppressLint("MissingPermission")
    suspend fun currentAreaLabel(): String {
        val strings = stringsFor(LanguagePreferences.getLanguage(context))
        val location = fetchCurrentLocation(
            permissionMessage = strings.locationPermissionCityError,
            unavailableMessage = strings.locationUnavailableTryAgain
        )
        val label = geocode(location.latitude, location.longitude)?.areaLabel()
        if (label.isNullOrBlank()) {
            throw IllegalStateException(strings.cityDetermineFailed)
        }
        return label
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchCurrentLocation(
        permissionMessage: String,
        unavailableMessage: String
    ): Location {
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            throw IllegalStateException(permissionMessage)
        }

        val cancellation = CancellationTokenSource()
        val priority = if (fineGranted) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        val location = try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.getCurrentLocation(priority, cancellation.token).await()
                ?: client.lastLocation.await()
        } catch (_: SecurityException) {
            throw IllegalStateException(permissionMessage)
        } finally {
            cancellation.cancel()
        }

        return location ?: throw IllegalStateException(unavailableMessage)
    }

    private suspend fun geocode(latitude: Double, longitude: Double): Address? {
        return runCatching {
            withContext(Dispatchers.IO) {
                if (!Geocoder.isPresent()) {
                    return@withContext null
                }
                val geocoder = Geocoder(context, Locale.getDefault())
                val results = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { continuation ->
                        geocoder.getFromLocation(
                            latitude,
                            longitude,
                            1,
                            object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (continuation.isActive) {
                                        continuation.resume(addresses)
                                    }
                                }

                                override fun onError(errorMessage: String?) {
                                    if (continuation.isActive) {
                                        continuation.resume(emptyList())
                                    }
                                }
                            }
                        )
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(latitude, longitude, 1).orEmpty()
                }
                results.firstOrNull()
            }
        }.getOrNull()
    }

    private fun Address.areaLabel(): String? {
        val city = locality.blankToNull() ?: subAdminArea.blankToNull()
        val neighborhood = subLocality.blankToNull()
        return when {
            neighborhood != null && city != null &&
                !neighborhood.equals(city, ignoreCase = true) -> "$neighborhood, $city"
            city != null -> city
            neighborhood != null -> neighborhood
            else -> adminArea.blankToNull() ?: getAddressLine(0).blankToNull()
        }
    }

    private fun String?.blankToNull(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}
