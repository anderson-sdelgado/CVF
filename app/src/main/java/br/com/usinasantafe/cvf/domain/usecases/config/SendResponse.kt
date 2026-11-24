package br.com.usinasantafe.cvf.domain.usecases.config

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Token
import br.com.usinasantafe.cvf.utils.EmptyResult
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

interface SendResponse {
    suspend operator fun invoke(): Result<Unit>
}

class ISendResponse @Inject constructor(
    @ApplicationContext private val context: Context,
    private val configRepository: ConfigRepository,
    private val token: Token
): SendResponse {

    override suspend fun invoke(): EmptyResult =
        call(getClassAndMethod()) {
            val token = token().getOrThrow()
            val entity = configRepository.get().getOrThrow()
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
            entity.latitude = location?.latitude
            entity.longitude = location?.longitude
            configRepository.sendResponse(token, entity).getOrThrow()
        }

}