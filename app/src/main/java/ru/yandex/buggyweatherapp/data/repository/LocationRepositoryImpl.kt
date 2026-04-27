package ru.yandex.buggyweatherapp.data.repository

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import android.os.Looper
import android.util.Log
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import ru.yandex.buggyweatherapp.data.model.Location
import ru.yandex.buggyweatherapp.domain.repository.LocationRepository
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : LocationRepository {

    private val fusedLocationClient: FusedLocationProviderClient = LocationServices
        .getFusedLocationProviderClient(context)

    private var currentLocation: Location? = null
    private var locationCallback: LocationCallback? = null

    override suspend fun getCurrentLocation(): Result<Location> =
        suspendCancellableCoroutine { continuation ->
            try {
                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        if (location != null) {
                            val userLocation = Location(
                                latitude = location.latitude,
                                longitude = location.longitude
                            )
                            currentLocation = userLocation
                            continuation.resume(Result.success(userLocation))
                        } else {
                            requestLocationUpdates(continuation)
                        }
                    }
                    .addOnFailureListener { e ->
                        Log.e(TAG, "Error getting location", e)

                        continuation.resume(Result.failure(e))
                    }
            } catch (e: SecurityException) {
                Log.e(TAG, "Location permission not granted", e)

                continuation.resume(Result.failure(e))
            }
        }

    override suspend fun getCityNameFromLocation(location: Location): Result<String?> {
        var result: Result<String?> = Result.success(null)

        withContext(Dispatchers.IO) {
            try {
                val geocoder = Geocoder(context, Locale.getDefault())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    ) { addresses ->
                        val cityName = getCityNameFromFirstAddress(addresses)
                        result = Result.success(cityName)
                    }
                } else {
                    @Suppress("DEPRECATION")
                    val addresses = geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )
                    val cityName = getCityNameFromFirstAddress(addresses ?: emptyList())
                    result = Result.success(cityName)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error getting city name", e)

                result = Result.failure(e)
            }
        }

        return result
    }

    override fun stopLocationUpdates() {
        locationCallback?.let { callback ->
            fusedLocationClient.removeLocationUpdates(callback)
            locationCallback = null
        }
    }

    private fun requestLocationUpdates(continuation: CancellableContinuation<Result<Location>>) {
        try {
            val locationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                LOCATION_UPDATE_INTERVAL
            )
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(LOCATION_UPDATE_INTERVAL_MIN)
                .build()

            locationCallback = object : LocationCallback() {
                override fun onLocationResult(locationResult: LocationResult) {
                    locationResult.lastLocation?.let { location ->
                        val userLocation = Location(
                            latitude = location.latitude,
                            longitude = location.longitude
                        )
                        currentLocation = userLocation
                        stopLocationUpdates()
                        continuation.resume(Result.success(userLocation))
                    }
                }
            }

            locationCallback?.let {
                fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    it,
                    Looper.getMainLooper()
                )
            }
        } catch (e: SecurityException) {
            Log.e(TAG, "Location permission not granted", e)

            continuation.resume(Result.failure(e))
        }
    }

    private fun getCityNameFromFirstAddress(addresses: List<Address>): String? {
        if (addresses.isEmpty()) return null

        val address = addresses.first()

        return address.locality ?: address.subAdminArea ?: address.adminArea
    }

    companion object {
        private const val TAG = "LocationRepository"
        private const val LOCATION_UPDATE_INTERVAL = 10_000L
        private const val LOCATION_UPDATE_INTERVAL_MIN = 5_000L
    }

}