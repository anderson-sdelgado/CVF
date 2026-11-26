package br.com.usinasantafe.cvf.domain.repositories.variable

import br.com.usinasantafe.cvf.domain.entities.variable.Config
import br.com.usinasantafe.cvf.lib.StatusSend
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.utils.EmptyResult
import kotlinx.coroutines.flow.Flow

interface ConfigRepository {
    suspend fun get(): Result<Config>
    suspend fun send(entity: Config): Result<Config>
    suspend fun initialSend(entity: Config): Result<Config>
    suspend fun save(entity: Config): EmptyResult
    suspend fun has(): Result<Boolean>
    suspend fun setFlagUpdate(): EmptyResult
    suspend fun setStatusSend(statusSend: StatusSend): EmptyResult
    suspend fun getPassword(): Result<String>
    suspend fun getFlagUpdate(): Result<Boolean>
    suspend fun setTokenFCM(token: String): EmptyResult
    fun observe(): Flow<Config>
    suspend fun sendResponse(token: String, entity: Config): EmptyResult
    suspend fun setDateHourPush(): EmptyResult
    suspend fun setTypeInput(typeInput: TypeInput): EmptyResult
}