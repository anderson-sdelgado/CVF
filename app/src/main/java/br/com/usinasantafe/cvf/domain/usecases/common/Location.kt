package br.com.usinasantafe.cvf.domain.usecases.common

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import android.location.Location as AndroidLocation
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

interface Location {
    suspend operator fun invoke(): Result<AndroidLocation?>
}

class ILocation @Inject constructor(
    @ApplicationContext private val context: Context,
): Location {

    override suspend fun invoke(): Result<AndroidLocation?> =
        call(getClassAndMethod()) {
            val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val gpsLocation = if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                @SuppressLint("MissingPermission")
                locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            } else {
                null
            }
            val netLocation = if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                @SuppressLint("MissingPermission")
                locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            } else {
                null
            }
            val location = when {
                gpsLocation != null && netLocation != null -> {
                    if (gpsLocation.time > netLocation.time) gpsLocation else netLocation
                }
                gpsLocation != null -> gpsLocation
                else -> netLocation
            }
            location
        }

}
