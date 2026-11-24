package br.com.usinasantafe.cvf.external.retrofit.datasource.variable

import br.com.usinasantafe.cvf.di.provider.DefaultApi
import br.com.usinasantafe.cvf.external.retrofit.api.variable.ConfigApi
import br.com.usinasantafe.cvf.infra.datasource.retrofit.variable.ConfigRetrofitDatasource
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModel
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInitialInput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInitialOutput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelOutput
import br.com.usinasantafe.cvf.lib.SUCCESS
import br.com.usinasantafe.cvf.utils.EmptyResult
import br.com.usinasantafe.cvf.utils.UNKNOWN_ERROR
import br.com.usinasantafe.cvf.utils.getClassAndMethod
import br.com.usinasantafe.cvf.utils.required
import br.com.usinasantafe.cvf.utils.result
import javax.inject.Inject

class IConfigRetrofitDatasource @Inject constructor(
    @DefaultApi private val configApi: ConfigApi
): ConfigRetrofitDatasource {

    override suspend fun recoverInitial(modelInitialOutput: ConfigRetrofitModelInitialOutput): Result<ConfigRetrofitModel> =
        result(getClassAndMethod()) {
            val result = configApi.initial(modelInitialOutput).body()!!
            if (result.status != SUCCESS) throw Exception(result.failure ?: UNKNOWN_ERROR)
            result::data.required()
        }

    override suspend fun recoverToken(modelOutput: ConfigRetrofitModelOutput): Result<ConfigRetrofitModelInput> =
        result(getClassAndMethod()) {
            val result = configApi.send(modelOutput).body()!!
            if (result.status != SUCCESS) throw Exception(result.failure ?: UNKNOWN_ERROR)
            result
        }

    override suspend fun sendResponse(token: String, modelOutput: ConfigRetrofitModelOutput): EmptyResult =
        result(getClassAndMethod()) {
            configApi.check(token, modelOutput)
        }
}