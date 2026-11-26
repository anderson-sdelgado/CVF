package br.com.usinasantafe.cvf.domain.usecases.config

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Location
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
    private val configRepository: ConfigRepository,
    private val token: Token,
    private val location: Location
): SendResponse {
    override suspend fun invoke(): EmptyResult =
        call(getClassAndMethod()) {
            val entity = configRepository.get().getOrThrow()
            if (entity.idServ == null) return@call
            val token = token().getOrThrow()
            val location = location().getOrThrow()
            entity.latitude = location?.latitude
            entity.longitude = location?.longitude
            configRepository.sendResponse(token, entity).getOrThrow()
        }

}