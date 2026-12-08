package br.com.usinasantafe.cvf.infra.models.retrofit.variable

import br.com.usinasantafe.cvf.domain.entities.variable.Config
import br.com.usinasantafe.cvf.lib.TypeInput
import br.com.usinasantafe.cvf.utils.dateToString
import br.com.usinasantafe.cvf.utils.required
import kotlin.String

data class ConfigRetrofitModelInitialOutput(
    val tokenInitial: String,
    val password: String,
    val version: String,
    val tokenFCM: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

data class ConfigRetrofitModelInitialInput(
    val status: String,
    val failure: String?,
    val data: ConfigRetrofitModel?
)

data class ConfigRetrofitModel(
    val idServ: Int,
    val number: Long,
    val typeInput: Int,
    val manager: ManagerRetrofitModel
)

fun ConfigRetrofitModel.retrofitModelToEntity(
    password: String,
    tokenFCM: String
): Config {
    return Config(
        idServ = ::idServ.required(),
        number = ::number.required(),
        password = password,
        tokenFCM = tokenFCM,
        typeInput = if(typeInput == 1) TypeInput.TYPING else TypeInput.READER,
        manager = ::manager.required().retrofitModelToEntity()
    )
}

data class ConfigRetrofitModelOutput(
    val number: Long,
    val version: String,
    val tokenFCM: String,
    val dateHourPush: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val typeInput: Int = 1
)

data class ConfigRetrofitModelInput(
    val status: String,
    val idServ: Int?,
    val failure: String?
)

fun Config.entityToRetrofitModel(): ConfigRetrofitModelOutput {
    return ConfigRetrofitModelOutput(
        number = ::number.required(),
        version = ::version.required(),
        tokenFCM = ::tokenFCM.required(),
        dateHourPush = dateHourPush.dateToString(),
        latitude = latitude,
        longitude = longitude,
        typeInput = if(typeInput == TypeInput.TYPING) 1 else 2
    )
}

fun Config.entityToRetrofitModelInitial(): ConfigRetrofitModelInitialOutput {
    return ConfigRetrofitModelInitialOutput(
        tokenInitial = ::token.required(),
        password = ::password.required(),
        version = ::version.required(),
        tokenFCM = ::tokenFCM.required(),
        latitude = latitude,
        longitude = longitude
   )
}
