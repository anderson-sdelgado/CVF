package br.com.usinasantafe.cvf.infra.datasource.retrofit.variable

import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModel
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInitialInput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInitialOutput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelOutput
import br.com.usinasantafe.cvf.utils.EmptyResult

interface ConfigRetrofitDatasource {
    suspend fun recoverInitial(modelInitialOutput: ConfigRetrofitModelInitialOutput): Result<ConfigRetrofitModel>
    suspend fun recoverToken(modelOutput: ConfigRetrofitModelOutput): Result<ConfigRetrofitModelInput>
    suspend fun sendResponse(token: String, modelOutput: ConfigRetrofitModelOutput): EmptyResult
}