package br.com.usinasantafe.cvf.external.retrofit.api.variable

import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInitialInput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInitialOutput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelInput
import br.com.usinasantafe.cvf.infra.models.retrofit.variable.ConfigRetrofitModelOutput
import br.com.usinasantafe.cvf.lib.WEB_CHECK_CONNECTION
import br.com.usinasantafe.cvf.lib.WEB_SAVE_INITIAL
import br.com.usinasantafe.cvf.lib.WEB_SAVE_TOKEN
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ConfigApi {

    @POST(WEB_SAVE_INITIAL)
    suspend fun initial(@Body data: ConfigRetrofitModelInitialOutput): Response<ConfigRetrofitModelInitialInput>

    @POST(WEB_SAVE_TOKEN)
    suspend fun send(@Body data: ConfigRetrofitModelOutput): Response<ConfigRetrofitModelInput>

    @POST(WEB_CHECK_CONNECTION)
    suspend fun check(@Header("Authorization") auth: String, @Body data: ConfigRetrofitModelOutput)

}
