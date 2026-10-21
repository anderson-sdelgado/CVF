package br.com.usinasantafe.cvf.domain.usecases.config

import br.com.usinasantafe.cvf.domain.repositories.variable.ConfigRepository
import br.com.usinasantafe.cvf.domain.usecases.common.Token
import br.com.usinasantafe.cvf.utils.EmptyResult
import br.com.usinasantafe.cvf.utils.call
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import javax.inject.Inject

interface SendResponse {
    suspend operator fun invoke(): Result<Unit>
}

class ISendResponse @Inject constructor(
    private val configRepository: ConfigRepository,
    private val token: Token
): SendResponse {

    override suspend fun invoke(): EmptyResult =
        call(getClassAndMethod()) {
            val token = token().getOrThrow()
            configRepository.sendResponse(token).getOrThrow()
        }

}